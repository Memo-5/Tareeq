package com.tareeq.career;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CurriculumPhaseRepository extends JpaRepository<CurriculumPhase, Long> {
    List<CurriculumPhase> findByFieldIdOrderByPhaseOrderAsc(Long fieldId);
}
