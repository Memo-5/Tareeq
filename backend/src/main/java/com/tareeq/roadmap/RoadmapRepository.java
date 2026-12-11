package com.tareeq.roadmap;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoadmapRepository extends JpaRepository<Roadmap, Long> {
    Optional<Roadmap> findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(Long userId);
    List<Roadmap> findByUserIdOrderByCreatedAtDesc(Long userId);
}
