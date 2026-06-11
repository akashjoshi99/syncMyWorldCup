package com.syncmyworldcup.subscription;

import com.syncmyworldcup.fixture.FixtureService;
import com.syncmyworldcup.model.CalendarEvent;
import com.syncmyworldcup.model.MatchFixture;
import com.syncmyworldcup.model.TeamSubscription;
import com.syncmyworldcup.model.UserAccount;
import com.syncmyworldcup.repository.CalendarEventRepository;
import com.syncmyworldcup.repository.TeamSubscriptionRepository;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeamSubscriptionService {

    private final TeamSubscriptionRepository subscriptionRepository;
    private final CalendarEventRepository calendarEventRepository;
    private final FixtureService fixtureService;

    public TeamSubscriptionService(
            TeamSubscriptionRepository subscriptionRepository,
            CalendarEventRepository calendarEventRepository,
            FixtureService fixtureService) {
        this.subscriptionRepository = subscriptionRepository;
        this.calendarEventRepository = calendarEventRepository;
        this.fixtureService = fixtureService;
    }

    public Set<String> getSubscribedTeamIds(UserAccount user) {
        Set<String> fromSubscriptions = subscriptionRepository.findByUserId(user.getId()).stream()
                .map(TeamSubscription::getTeamId)
                .collect(Collectors.toSet());
        if (!fromSubscriptions.isEmpty()) {
            return fromSubscriptions;
        }
        return calendarEventRepository.findByUserId(user.getId()).stream()
                .map(CalendarEvent::getTeamId)
                .filter(teamId -> teamId != null && !teamId.isBlank())
                .collect(Collectors.toSet());
    }

    @Transactional
    public void recordSync(UserAccount user, List<String> teamIds, boolean selectAll) {
        List<String> idsToAdd = resolveTeamIds(teamIds, selectAll);
        Set<String> existing = subscriptionRepository.findByUserId(user.getId()).stream()
                .map(TeamSubscription::getTeamId)
                .collect(Collectors.toSet());
        Instant now = Instant.now();

        for (String teamId : idsToAdd) {
            if (existing.contains(teamId)) {
                continue;
            }
            TeamSubscription subscription = new TeamSubscription();
            subscription.setUser(user);
            subscription.setTeamId(teamId);
            subscription.setSubscribedAt(now);
            subscriptionRepository.save(subscription);
        }
    }

    @Transactional
    public void recordSyncedEvent(UserAccount user, MatchFixture match, String calendarId, String googleEventId) {
        CalendarEvent event = calendarEventRepository.findByUserIdAndMatchId(user.getId(), match.getMatchId())
                .orElseGet(CalendarEvent::new);
        event.setUser(user);
        event.setMatchId(match.getMatchId());
        event.setGoogleEventId(googleEventId);
        event.setCalendarId(calendarId);
        event.setTeamId(resolveTeamIdForMatch(match));
        if (event.getSyncedAt() == null) {
            event.setSyncedAt(Instant.now());
        }
        calendarEventRepository.save(event);
    }

    @Transactional
    public void recordRemove(UserAccount user, List<String> teamIds, boolean selectAll, List<String> removedMatchIds) {
        if (removedMatchIds.isEmpty()) {
            return;
        }
        calendarEventRepository.deleteByUserIdAndMatchIdIn(user.getId(), removedMatchIds);

        if (selectAll) {
            subscriptionRepository.deleteByUserId(user.getId());
            return;
        }

        for (String teamId : new HashSet<>(teamIds)) {
            List<MatchFixture> teamMatches = fixtureService.getMatchesForTeams(List.of(teamId), false);
            boolean removedAny = teamMatches.stream().anyMatch(match -> removedMatchIds.contains(match.getMatchId()));
            if (!removedAny) {
                continue;
            }
            boolean anyRemaining = teamMatches.stream()
                    .anyMatch(match -> calendarEventRepository.findByUserIdAndMatchId(user.getId(), match.getMatchId())
                            .isPresent());
            if (!anyRemaining) {
                subscriptionRepository.deleteByUserIdAndTeamIdIn(user.getId(), List.of(teamId));
            }
        }
    }

    public List<CalendarEvent> getCalendarEvents(UserAccount user) {
        return calendarEventRepository.findByUserId(user.getId());
    }

    private List<String> resolveTeamIds(List<String> teamIds, boolean selectAll) {
        if (selectAll) {
            return fixtureService.getTeams().stream().map(team -> team.id()).toList();
        }
        return List.copyOf(new HashSet<>(teamIds));
    }

    private String resolveTeamIdForMatch(MatchFixture match) {
        return fixtureService.getTeams().stream()
                .filter(team -> match.involvesTeam(team.name()))
                .map(team -> team.id())
                .findFirst()
                .orElse(null);
    }
}
