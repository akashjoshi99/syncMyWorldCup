package com.syncmyworldcup.api;

import com.syncmyworldcup.auth.CurrentUserService;
import com.syncmyworldcup.fixture.FixtureService;
import com.syncmyworldcup.model.CalendarEvent;
import com.syncmyworldcup.model.TeamDto;
import com.syncmyworldcup.model.UserDto;
import com.syncmyworldcup.model.UserSubscriptionsDto;
import com.syncmyworldcup.repository.UserAccountRepository;
import com.syncmyworldcup.subscription.TeamSubscriptionService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {

    private final CurrentUserService currentUserService;
    private final UserAccountRepository userAccountRepository;
    private final TeamSubscriptionService subscriptionService;
    private final FixtureService fixtureService;

    public UserController(
            CurrentUserService currentUserService,
            UserAccountRepository userAccountRepository,
            TeamSubscriptionService subscriptionService,
            FixtureService fixtureService) {
        this.currentUserService = currentUserService;
        this.userAccountRepository = userAccountRepository;
        this.subscriptionService = subscriptionService;
        this.fixtureService = fixtureService;
    }

    @GetMapping("/me")
    public UserDto me() {
        return currentUserService.findCurrentUser()
                .map(account -> new UserDto(true, account.getEmail(), account.getName(), account.getPictureUrl()))
                .orElseGet(() -> new UserDto(false, null, null, null));
    }

    @GetMapping("/me/subscriptions")
    public UserSubscriptionsDto subscriptions() {
        var account = userAccountRepository.findById(currentUserService.requireUser().getId())
                .orElseThrow();
        Map<String, TeamDto> teamsById = new HashMap<>();
        for (TeamDto team : fixtureService.getTeams()) {
            teamsById.put(team.id(), team);
        }

        Map<String, Long> counts = new HashMap<>();
        for (CalendarEvent event : subscriptionService.getCalendarEvents(account)) {
            if (event.getTeamId() != null && !event.getTeamId().isBlank()) {
                counts.merge(event.getTeamId(), 1L, Long::sum);
            }
        }

        List<UserSubscriptionsDto.TeamSubscriptionView> views = new ArrayList<>();
        for (String teamId : subscriptionService.getSubscribedTeamIds(account)) {
            TeamDto team = teamsById.get(teamId);
            views.add(new UserSubscriptionsDto.TeamSubscriptionView(
                    teamId,
                    team != null ? team.name() : teamId,
                    team != null ? team.group() : "",
                    counts.getOrDefault(teamId, 0L)));
        }
        views.sort(Comparator.comparing(UserSubscriptionsDto.TeamSubscriptionView::teamName));

        long totalEvents = subscriptionService.getCalendarEvents(account).size();
        return new UserSubscriptionsDto(views, totalEvents);
    }
}
