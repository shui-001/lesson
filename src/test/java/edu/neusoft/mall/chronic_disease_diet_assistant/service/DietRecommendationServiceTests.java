package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.RecommendationRecordMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.MealPlanDayMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.DietRecommendationRequest;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.DietRecommendationResult;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.MealPlanDayRecord;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.RecommendationRecord;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class DietRecommendationServiceTests {

    private final DietRecommendationService service = new DietRecommendationService(dummyMapper(), dummyMealMapper());

    @Test
    void generatesMergedRecommendationsForMultipleDiseases() {
        DietRecommendationRequest request = new DietRecommendationRequest();
        request.setDiseases(List.of("diabetes", "hypertension"));
        request.setFastingGlucose(8.1);
        request.setSystolicPressure(145);
        request.setDiastolicPressure(92);

        DietRecommendationResult result = service.buildResult(request);

        assertThat(result.getIndicatorWarnings()).anyMatch(item -> item.contains("空腹血糖偏高"));
        assertThat(result.getIndicatorWarnings()).anyMatch(item -> item.contains("血压偏高"));
        assertThat(result.getRestrictions()).anyMatch(item -> item.contains("含糖饮料"));
        assertThat(result.getRestrictions()).anyMatch(item -> item.contains("咸菜"));
        assertThat(result.getWeeklyPlan()).hasSize(7);
    }

    @Test
    void addsGoutAndLipidSpecificAdvice() {
        DietRecommendationRequest request = new DietRecommendationRequest();
        request.setDiseases(List.of("gout", "hyperlipidemia"));
        request.setUricAcid(480.0);
        request.setTotalCholesterol(6.0);

        DietRecommendationResult result = service.buildResult(request);

        assertThat(result.getRestrictions()).anyMatch(item -> item.contains("动物内脏"));
        assertThat(result.getRestrictions()).anyMatch(item -> item.contains("油炸食品"));
        assertThat(result.getPrinciples()).anyMatch(item -> item.contains("嘌呤"));
    }

    @Test
    void calculatesBmiAndRiskSummary() {
        DietRecommendationRequest request = new DietRecommendationRequest();
        request.setHeightCm(170.0);
        request.setWeightKg(78.0);
        request.setFastingGlucose(8.0);
        request.setHba1c(7.0);
        request.setSystolicPressure(150);
        request.setUricAcid(450.0);

        DietRecommendationResult result = service.buildResult(request);

        assertThat(result.getHealthSummary().getBmi()).isEqualTo(27.0);
        assertThat(result.getHealthSummary().getBmiLabel()).isEqualTo("超重");
        assertThat(result.getHealthSummary().getAbnormalCount()).isEqualTo(4);
        assertThat(result.getHealthSummary().getRiskLevel()).isEqualTo("high");
    }

    @Test
    void usesAiRecommendationAndKeepsTheLocalHealthSummary() {
        DietRecommendationGenerator generator = request -> Optional.of(aiResult());
        DietRecommendationService service = new DietRecommendationService(dummyMapper(), dummyMealMapper(), generator);
        DietRecommendationRequest request = highRiskRequest();

        DietRecommendationResult result = service.buildResult(request);

        assertThat(result.getGenerationSource()).isEqualTo("DEEPSEEK");
        assertThat(result.getRestrictions()).containsExactly("ai restriction");
        assertThat(result.getHealthSummary().getRiskLevel()).isEqualTo("high");
    }

    @Test
    void fallsBackToLocalRulesWhenAiReturnsNoResult() {
        DietRecommendationGenerator generator = request -> Optional.empty();
        DietRecommendationService service = new DietRecommendationService(dummyMapper(), dummyMealMapper(), generator);

        DietRecommendationResult result = service.buildResult(highRiskRequest());

        assertThat(result.getGenerationSource()).isEqualTo("LOCAL_RULES");
        assertThat(result.getRestrictions()).isNotEmpty();
        assertThat(result.getWeeklyPlan()).hasSize(7);
        assertThat(result.getHealthSummary().getRiskLevel()).isEqualTo("high");
    }

    @Test
    void initialPasswordHashMatchesDefaultPassword() {
        String hash = "$2a$10$JWEn4Q1If88vdtCftYwwh..3g5is7s8q4Oeqlpxes7LziRJnZzfsS";

        assertThat(new BCryptPasswordEncoder().matches("123456", hash)).isTrue();
    }

    private RecommendationRecordMapper dummyMapper() {
        return new RecommendationRecordMapper() {
            @Override
            public void insert(RecommendationRecord record) {
            }

            @Override
            public List<RecommendationRecord> findByUserId(Long userId) {
                return List.of();
            }

            @Override
            public List<RecommendationRecord> findAll() {
                return List.of();
            }

            @Override
            public int countAll() {
                return 0;
            }

            @Override
            public RecommendationRecord findByIdAndUserId(Long id, Long userId) {
                return null;
            }

            @Override
            public int delete(Long id, Long userId) {
                return 0;
            }

            @Override
            public RecommendationRecord findLatestByUserId(Long userId) {
                return null;
            }
        };
    }

    private MealPlanDayMapper dummyMealMapper() {
        return new MealPlanDayMapper() {
            @Override
            public void insert(MealPlanDayRecord record) {
            }

            @Override
            public List<MealPlanDayRecord> findByRecommendationId(Long recommendationId) {
                return List.of();
            }

            @Override
            public void deleteByRecommendationId(Long recommendationId) {
            }
        };
    }

    private DietRecommendationRequest highRiskRequest() {
        DietRecommendationRequest request = new DietRecommendationRequest();
        request.setDiseases(List.of("diabetes"));
        request.setFastingGlucose(8.0);
        request.setHba1c(7.0);
        request.setSystolicPressure(150);
        request.setUricAcid(450.0);
        request.setHeightCm(170.0);
        request.setWeightKg(78.0);
        return request;
    }

    private DietRecommendationResult aiResult() {
        DietRecommendationResult result = new DietRecommendationResult();
        result.setIndicatorWarnings(List.of("ai warning"));
        result.setRestrictions(List.of("ai restriction"));
        result.setRecommendedFoods(List.of("ai food"));
        result.setPrinciples(List.of("ai principle"));
        result.setWeeklyPlan(List.of(
                new edu.neusoft.mall.chronic_disease_diet_assistant.model.MealDay("Day 1", "a", "b", "c", "d"),
                new edu.neusoft.mall.chronic_disease_diet_assistant.model.MealDay("Day 2", "a", "b", "c", "d"),
                new edu.neusoft.mall.chronic_disease_diet_assistant.model.MealDay("Day 3", "a", "b", "c", "d"),
                new edu.neusoft.mall.chronic_disease_diet_assistant.model.MealDay("Day 4", "a", "b", "c", "d"),
                new edu.neusoft.mall.chronic_disease_diet_assistant.model.MealDay("Day 5", "a", "b", "c", "d"),
                new edu.neusoft.mall.chronic_disease_diet_assistant.model.MealDay("Day 6", "a", "b", "c", "d"),
                new edu.neusoft.mall.chronic_disease_diet_assistant.model.MealDay("Day 7", "a", "b", "c", "d")
        ));
        return result;
    }
}
