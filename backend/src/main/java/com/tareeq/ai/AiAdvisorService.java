package com.tareeq.ai;

import com.tareeq.career.CareerField;
import com.tareeq.profile.LearnerProfile;

/**
 * Generates personalized bilingual mentor insights using hybrid rules + optional LLM enrichment.
 */
public interface AiAdvisorService {

    record BilingualAdvice(String en, String ar) {}

    BilingualAdvice explainFieldRecommendation(LearnerProfile profile, CareerField field, int fitScore, int estimatedMonths);

    BilingualAdvice summarizePersonalizedRoadmap(LearnerProfile profile, CareerField field, int totalWeeks, int fastTrackedCount);
}
