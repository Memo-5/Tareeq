package com.tareeq.roadmap;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RoadmapStepRepository extends JpaRepository<RoadmapStep, Long> {

    @Query("""
            SELECT s FROM RoadmapStep s
            JOIN s.roadmapPhase p
            JOIN p.roadmap r
            WHERE s.id = :stepId AND r.user.id = :userId
            """)
    Optional<RoadmapStep> findOwnedStep(Long stepId, Long userId);
}
