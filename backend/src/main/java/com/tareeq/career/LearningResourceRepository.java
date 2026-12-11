package com.tareeq.career;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningResourceRepository extends JpaRepository<LearningResource, Long> {
    List<LearningResource> findByStepIdInOrderByIdAsc(List<Long> stepIds);
    List<LearningResource> findByStepIdOrderByIdAsc(Long stepId);
}
