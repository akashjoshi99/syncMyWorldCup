package com.syncmyworldcup.repository;

import com.syncmyworldcup.model.CalendarEvent;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

public interface CalendarEventRepository extends JpaRepository<CalendarEvent, Long> {

    Optional<CalendarEvent> findByUserIdAndMatchId(Long userId, String matchId);

    List<CalendarEvent> findByUserIdAndMatchIdIn(Long userId, List<String> matchIds);

    List<CalendarEvent> findByUserIdAndTeamIdIn(Long userId, List<String> teamIds);

    List<CalendarEvent> findByUserId(Long userId);

    @Modifying
    @Transactional
    void deleteByUserIdAndMatchIdIn(Long userId, List<String> matchIds);

    @Modifying
    @Transactional
    void deleteByUserIdAndTeamIdIn(Long userId, List<String> teamIds);

    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}
