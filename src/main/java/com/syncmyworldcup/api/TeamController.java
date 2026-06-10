package com.syncmyworldcup.api;

import com.syncmyworldcup.auth.CurrentUserService;
import com.syncmyworldcup.fixture.FixtureService;
import com.syncmyworldcup.model.TeamDto;
import com.syncmyworldcup.repository.UserAccountRepository;
import com.syncmyworldcup.subscription.TeamSubscriptionService;
import java.util.List;
import java.util.Set;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TeamController {

    private final FixtureService fixtureService;
    private final CurrentUserService currentUserService;
    private final UserAccountRepository userAccountRepository;
    private final TeamSubscriptionService subscriptionService;

    public TeamController(
            FixtureService fixtureService,
            CurrentUserService currentUserService,
            UserAccountRepository userAccountRepository,
            TeamSubscriptionService subscriptionService) {
        this.fixtureService = fixtureService;
        this.currentUserService = currentUserService;
        this.userAccountRepository = userAccountRepository;
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/teams")
    public List<TeamDto> teams() {
        var account = userAccountRepository.findById(currentUserService.requireUser().getId())
                .orElseThrow();
        Set<String> subscribed = subscriptionService.getSubscribedTeamIds(account);

        return fixtureService.getTeams().stream()
                .map(team -> new TeamDto(team.id(), team.name(), team.group(), subscribed.contains(team.id())))
                .toList();
    }
}
