package edu.neusoft.mall.chronic_disease_diet_assistant.model;

public class MealPlanDayRecord {

    private Long id;
    private Long recommendationId;
    private String dayName;
    private String breakfast;
    private String lunch;
    private String dinner;
    private String snack;

    public MealPlanDayRecord() {
    }

    public MealPlanDayRecord(Long recommendationId, MealDay mealDay) {
        this.recommendationId = recommendationId;
        this.dayName = mealDay.day();
        this.breakfast = mealDay.breakfast();
        this.lunch = mealDay.lunch();
        this.dinner = mealDay.dinner();
        this.snack = mealDay.snack();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRecommendationId() {
        return recommendationId;
    }

    public void setRecommendationId(Long recommendationId) {
        this.recommendationId = recommendationId;
    }

    public String getDayName() {
        return dayName;
    }

    public void setDayName(String dayName) {
        this.dayName = dayName;
    }

    public String getBreakfast() {
        return breakfast;
    }

    public void setBreakfast(String breakfast) {
        this.breakfast = breakfast;
    }

    public String getLunch() {
        return lunch;
    }

    public void setLunch(String lunch) {
        this.lunch = lunch;
    }

    public String getDinner() {
        return dinner;
    }

    public void setDinner(String dinner) {
        this.dinner = dinner;
    }

    public String getSnack() {
        return snack;
    }

    public void setSnack(String snack) {
        this.snack = snack;
    }
}
