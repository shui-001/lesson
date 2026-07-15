package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.DietRecommendationRequest;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.DietRecommendationResult;

import java.util.Optional;

@FunctionalInterface
public interface DietRecommendationGenerator {

    Optional<DietRecommendationResult> generate(DietRecommendationRequest request);
}
