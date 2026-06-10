package com.syncmyworldcup.repository;

import com.syncmyworldcup.model.TeamSubscription;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

public interface TeamSubscriptionRepository extends JpaRepository<TeamSubscription, Long> {

    List<TeamSubscription> findByUserId(Long userId);

    @Modifying
    @Transactional
    void deleteByUserIdAndTeamIdIn(Long userId, List<String> teamIds);

    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}
