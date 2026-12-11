package com.tareeq.roadmap;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyCheckInRepository extends JpaRepository<DailyCheckIn, Long> {
    List<DailyCheckIn> findByUserIdAndRoadmapIdOrderByCheckInDateDesc(Long userId, Long roadmapId);
    Optional<DailyCheckIn> findByUserIdAndRoadmapIdAndCheckInDate(Long userId, Long roadmapId, LocalDate checkInDate);
}
