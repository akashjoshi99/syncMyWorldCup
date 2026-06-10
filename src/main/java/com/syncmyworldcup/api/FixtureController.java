package com.syncmyworldcup.api;

import com.syncmyworldcup.fixture.FixtureService;
import com.syncmyworldcup.model.MatchFixture;
import java.util.Arrays;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class FixtureController {

    private final FixtureService fixtureService;

    public FixtureController(FixtureService fixtureService) {
        this.fixtureService = fixtureService;
    }

    @GetMapping("/fixtures")
    public List<MatchFixture> fixtures(
            @RequestParam(required = false) String teams,
            @RequestParam(defaultValue = "false") boolean selectAll) {
        List<String> teamIds = teams == null || teams.isBlank()
                ? List.of()
                : Arrays.stream(teams.split(",")).map(String::trim).filter(s -> !s.isBlank()).toList();
        return fixtureService.getMatchesForTeams(teamIds, selectAll);
    }
}
