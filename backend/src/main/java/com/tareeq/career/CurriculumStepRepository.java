package com.tareeq.career;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CurriculumStepRepository extends JpaRepository<CurriculumStep, Long> {
    List<CurriculumStep> findByPhaseIdOrderByStepOrderAsc(Long phaseId);
}
