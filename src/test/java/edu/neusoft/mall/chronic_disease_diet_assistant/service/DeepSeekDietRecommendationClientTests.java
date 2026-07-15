package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.DietRecommendationResult;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DeepSeekDietRecommendationClientTests {

    private final DeepSeekDietRecommendationClient client = new DeepSeekDietRecommendationClient(new ObjectMapper(), null);

    @Test
    void parsesACompleteSevenDayAiRecommendation() {
        DietRecommendationResult result = client.parseRecommendation(completeJson()).orElseThrow();

        assertThat(result.getIndicatorWarnings()).contains("indicator warning");
        assertThat(result.getWeeklyPlan()).hasSize(7);
        assertThat(result.getWeeklyPlan()).allSatisfy(day -> {
            assertThat(day.day()).isNotBlank();
            assertThat(day.breakfast()).isNotBlank();
            assertThat(day.lunch()).isNotBlank();
            assertThat(day.dinner()).isNotBlank();
            assertThat(day.snack()).isNotBlank();
        });
    }

    @Test
    void rejectsAiOutputWithAnIncompleteMealPlan() {
        String invalidJson = completeJson().replaceFirst("\\{\\\"day\\\":\\\"Day 7.*?\\}", "");

        assertThat(client.parseRecommendation(invalidJson)).isEmpty();
    }

    @Test
    void rejectsAiOutputWithBlankMealFields() {
        String invalidJson = completeJson().replace("\"breakfast\":\"breakfast 1\"", "\"breakfast\":\" \"");

        assertThat(client.parseRecommendation(invalidJson)).isEmpty();
    }

    private String completeJson() {
        return """
                {
                  "indicatorWarnings": ["indicator warning"],
                  "restrictions": ["restriction"],
                  "recommendedFoods": ["food"],
                  "principles": ["principle"],
                  "weeklyPlan": [
                    {"day":"Day 1","breakfast":"breakfast 1","lunch":"lunch 1","dinner":"dinner 1","snack":"snack 1"},
                    {"day":"Day 2","breakfast":"breakfast 2","lunch":"lunch 2","dinner":"dinner 2","snack":"snack 2"},
                    {"day":"Day 3","breakfast":"breakfast 3","lunch":"lunch 3","dinner":"dinner 3","snack":"snack 3"},
                    {"day":"Day 4","breakfast":"breakfast 4","lunch":"lunch 4","dinner":"dinner 4","snack":"snack 4"},
                    {"day":"Day 5","breakfast":"breakfast 5","lunch":"lunch 5","dinner":"dinner 5","snack":"snack 5"},
                    {"day":"Day 6","breakfast":"breakfast 6","lunch":"lunch 6","dinner":"dinner 6","snack":"snack 6"},
                    {"day":"Day 7","breakfast":"breakfast 7","lunch":"lunch 7","dinner":"dinner 7","snack":"snack 7"}
                  ]
                }
                """;
    }
}
