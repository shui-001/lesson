package edu.neusoft.mall.chronic_disease_diet_assistant.model;

public class FoodItem {

    private Long id;
    private String name;
    private String category;
    private String suitableDiseases;
    private String forbiddenDiseases;
    private String nutritionTags;
    private String suggestion;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSuitableDiseases() {
        return suitableDiseases;
    }

    public void setSuitableDiseases(String suitableDiseases) {
        this.suitableDiseases = suitableDiseases;
    }

    public String getForbiddenDiseases() {
        return forbiddenDiseases;
    }

    public void setForbiddenDiseases(String forbiddenDiseases) {
        this.forbiddenDiseases = forbiddenDiseases;
    }

    public String getNutritionTags() {
        return nutritionTags;
    }

    public void setNutritionTags(String nutritionTags) {
        this.nutritionTags = nutritionTags;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }
}
