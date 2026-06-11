package com.syncmyworldcup.api;

import com.syncmyworldcup.auth.CurrentUserService;
import com.syncmyworldcup.calendar.CalendarSyncOrchestrator;
import com.syncmyworldcup.model.SyncRequest;
import com.syncmyworldcup.model.SyncResult;
import com.syncmyworldcup.repository.UserAccountRepository;
import com.syncmyworldcup.subscription.TeamSubscriptionService;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/calendar")
public class CalendarController {

    private static final int MAX_SYNCS_PER_MINUTE = 5;

    private final CalendarSyncOrchestrator orchestrator;
    private final CurrentUserService currentUserService;
    private final UserAccountRepository userAccountRepository;
    private final TeamSubscriptionService subscriptionService;
    private final Map<String, RateLimitBucket> rateLimits = new ConcurrentHashMap<>();

    public CalendarController(
            CalendarSyncOrchestrator orchestrator,
            CurrentUserService currentUserService,
            UserAccountRepository userAccountRepository,
            TeamSubscriptionService subscriptionService) {
        this.orchestrator = orchestrator;
        this.currentUserService = currentUserService;
        this.userAccountRepository = userAccountRepository;
        this.subscriptionService = subscriptionService;
    }

    @PostMapping("/sync")
    @ResponseStatus(HttpStatus.OK)
    public SyncResult sync(@Valid @RequestBody SyncRequest request) {
        var account = userAccountRepository.findById(currentUserService.requireUser().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        enforceRateLimit(account.getEmail());

        boolean selectAll = request.selectAll()
                || (request.teamIds() != null && request.teamIds().size() == 1 && "ALL".equalsIgnoreCase(request.teamIds().get(0)));
        var teamIds = request.teamIds() != null ? request.teamIds() : java.util.List.<String>of();
        SyncResult result = orchestrator.sync(account, teamIds, selectAll, request.timezone());
        subscriptionService.recordSync(account, teamIds, selectAll);
        return result;
    }

    @PostMapping("/remove")
    @ResponseStatus(HttpStatus.OK)
    public SyncResult remove(@Valid @RequestBody SyncRequest request) {
        var account = userAccountRepository.findById(currentUserService.requireUser().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        enforceRateLimit(account.getEmail());

        boolean requestSelectAll = request.selectAll()
                || (request.teamIds() != null && request.teamIds().size() == 1 && "ALL".equalsIgnoreCase(request.teamIds().get(0)));
        var teamIds = new ArrayList<>(request.teamIds() != null ? request.teamIds() : java.util.List.<String>of());
        boolean selectAll = requestSelectAll;

        if (requestSelectAll) {
            teamIds = new ArrayList<>(subscriptionService.getSubscribedTeamIds(account));
            selectAll = false;
            if (teamIds.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No subscribed teams to remove.");
            }
        }

        SyncResult result = orchestrator.remove(account, teamIds, selectAll);
        subscriptionService.recordRemove(account, teamIds, requestSelectAll, result.getRemovedMatchIds());
        return result;
    }

    private void enforceRateLimit(String email) {
        RateLimitBucket bucket = rateLimits.computeIfAbsent(email, key -> new RateLimitBucket());
        synchronized (bucket) {
            Instant now = Instant.now();
            if (now.isBefore(bucket.windowStart.plusSeconds(60))) {
                bucket.count++;
            } else {
                bucket.windowStart = now;
                bucket.count = 1;
            }
            if (bucket.count > MAX_SYNCS_PER_MINUTE) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many sync requests. Please wait a minute.");
            }
        }
    }

    private static class RateLimitBucket {
        private Instant windowStart = Instant.now();
        private int count;
    }
}
