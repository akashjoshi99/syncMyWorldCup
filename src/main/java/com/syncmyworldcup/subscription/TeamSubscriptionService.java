package com.syncmyworldcup.subscription;

import com.syncmyworldcup.fixture.FixtureService;
import com.syncmyworldcup.model.TeamSubscription;
import com.syncmyworldcup.model.UserAccount;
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
    private final FixtureService fixtureService;

    public TeamSubscriptionService(
            TeamSubscriptionRepository subscriptionRepository, FixtureService fixtureService) {
        this.subscriptionRepository = subscriptionRepository;
        this.fixtureService = fixtureService;
    }

    public Set<String> getSubscribedTeamIds(UserAccount user) {
        return subscriptionRepository.findByUserId(user.getId()).stream()
                .map(TeamSubscription::getTeamId)
                .collect(Collectors.toSet());
    }

    @Transactional
    public void recordSync(UserAccount user, List<String> teamIds, boolean selectAll) {
        List<String> idsToAdd = resolveTeamIds(teamIds, selectAll);
        Set<String> existing = getSubscribedTeamIds(user);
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
    public void recordRemove(UserAccount user, List<String> teamIds, boolean selectAll) {
        if (selectAll) {
            subscriptionRepository.deleteByUserId(user.getId());
            return;
        }
        subscriptionRepository.deleteByUserIdAndTeamIdIn(user.getId(), teamIds);
    }

    private List<String> resolveTeamIds(List<String> teamIds, boolean selectAll) {
        if (selectAll) {
            return fixtureService.getTeams().stream().map(team -> team.id()).toList();
        }
        return List.copyOf(new HashSet<>(teamIds));
    }
}
