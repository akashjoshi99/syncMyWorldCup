package com.syncmyworldcup.calendar;

import com.syncmyworldcup.fixture.FixtureService;
import com.syncmyworldcup.model.MatchFixture;
import com.syncmyworldcup.model.SyncResult;
import com.syncmyworldcup.model.UserAccount;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class CalendarSyncOrchestrator {

    private final FixtureService fixtureService;
    private final Map<String, CalendarProvider> providers;

    public CalendarSyncOrchestrator(FixtureService fixtureService, List<CalendarProvider> providerList) {
        this.fixtureService = fixtureService;
        this.providers = providerList.stream()
                .collect(Collectors.toMap(CalendarProvider::providerId, Function.identity()));
    }

    public SyncResult sync(UserAccount user, List<String> teamIds, boolean selectAll, String timezone) {
        List<MatchFixture> matches = fixtureService.getMatchesForTeams(teamIds, selectAll);
        if (matches.isEmpty()) {
            throw new IllegalArgumentException("No matches found for the selected teams.");
        }

        String providerId = user.getCalendarProvider() != null ? user.getCalendarProvider() : "google";
        CalendarProvider provider = providers.get(providerId);
        if (provider == null) {
            throw new IllegalStateException("Unsupported calendar provider: " + providerId);
        }
        return provider.syncEvents(user, matches, timezone);
    }

    public SyncResult remove(UserAccount user, List<String> teamIds, boolean selectAll) {
        List<MatchFixture> matches = fixtureService.getMatchesForTeams(teamIds, selectAll);
        if (matches.isEmpty()) {
            throw new IllegalArgumentException("No matches found for the selected teams.");
        }

        String providerId = user.getCalendarProvider() != null ? user.getCalendarProvider() : "google";
        CalendarProvider provider = providers.get(providerId);
        if (provider == null) {
            throw new IllegalStateException("Unsupported calendar provider: " + providerId);
        }
        return provider.removeEvents(user, matches);
    }
}
