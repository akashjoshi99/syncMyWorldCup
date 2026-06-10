package com.syncmyworldcup.fixture;

import com.syncmyworldcup.model.MatchFixture;
import com.syncmyworldcup.model.TeamDto;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class FixtureServiceTest {

    @Autowired
    private FixtureService fixtureService;

    @Test
    void loadsTeamsFromBundledFixtures() {
        List<TeamDto> teams = fixtureService.getTeams();
        assertFalse(teams.isEmpty());
        assertTrue(teams.stream().anyMatch(t -> t.name().equals("Brazil")));
    }

    @Test
    void filtersGroupStageMatchesByTeam() {
        String brazilId = fixtureService.toTeamId("Brazil");
        var matches = fixtureService.getMatchesForTeams(List.of(brazilId), false);
        assertFalse(matches.isEmpty());
        assertTrue(matches.stream().allMatch(match -> match.involvesTeam("Brazil")));
    }
}
