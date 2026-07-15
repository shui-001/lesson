package edu.neusoft.mall.chronic_disease_diet_assistant.model;

import java.util.ArrayList;
import java.util.List;

public class DietRecommendationResult {

    private List<String> indicatorWarnings = new ArrayList<>();
    private List<String> restrictions = new ArrayList<>();
    private List<String> recommendedFoods = new ArrayList<>();
    private List<String> principles = new ArrayList<>();
    private List<MealDay> weeklyPlan = new ArrayList<>();
    private HealthRiskSummary healthSummary;
    private String generationSource;

    public List<String> getIndicatorWarnings() {
        return indicatorWarnings;
    }

    public void setIndicatorWarnings(List<String> indicatorWarnings) {
        this.indicatorWarnings = indicatorWarnings;
    }

    public List<String> getRestrictions() {
        return restrictions;
    }

    public void setRestrictions(List<String> restrictions) {
        this.restrictions = restrictions;
    }

    public List<String> getRecommendedFoods() {
        return recommendedFoods;
    }

    public void setRecommendedFoods(List<String> recommendedFoods) {
        this.recommendedFoods = recommendedFoods;
    }

    public List<String> getPrinciples() {
        return principles;
    }

    public void setPrinciples(List<String> principles) {
        this.principles = principles;
    }

    public List<MealDay> getWeeklyPlan() {
        return weeklyPlan;
    }

    public void setWeeklyPlan(List<MealDay> weeklyPlan) {
        this.weeklyPlan = weeklyPlan;
    }

    public HealthRiskSummary getHealthSummary() {
        return healthSummary;
    }

    public void setHealthSummary(HealthRiskSummary healthSummary) {
        this.healthSummary = healthSummary;
    }

    public String getGenerationSource() {
        return generationSource;
    }

    public void setGenerationSource(String generationSource) {
        this.generationSource = generationSource;
    }
}
