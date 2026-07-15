package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.DietRecommendationRequest;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.DietRecommendationResult;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.MealDay;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.AiProviderSettings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class DeepSeekDietRecommendationClient implements DietRecommendationGenerator {

    private static final String SYSTEM_PROMPT = """
            You are a chronic-disease diet education assistant. Provide only general dietary education.
            Do not diagnose, prescribe medicine, recommend medicine, or replace a doctor or dietitian.
            Return JSON only, with indicatorWarnings, restrictions, recommendedFoods, principles, and weeklyPlan.
            Every list must be non-empty. weeklyPlan must contain exactly seven entries. Each entry must contain
            day, breakfast, lunch, dinner, and snack, and every meal value must be a non-empty string.
            Use Chinese text for all recommendation content.
            """;

    private final ObjectMapper objectMapper;
    private final AiProviderConfigService configService;

    @Autowired
    public DeepSeekDietRecommendationClient(ObjectMapper objectMapper,
                                            AiProviderConfigService configService) {
        this.objectMapper = objectMapper;
        this.configService = configService;
    }

    @Override
    public Optional<DietRecommendationResult> generate(DietRecommendationRequest request) {
        AiProviderSettings settings = configService.getEffectiveSettings();
        if (!StringUtils.hasText(settings.apiKey())) {
            return Optional.empty();
        }
        try {
            String response = createRestClient(settings.baseUrl(), settings.timeoutSeconds()).post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + settings.apiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "model", settings.modelName(),
                            "temperature", 0.4,
                            "messages", List.of(
                                    Map.of("role", "system", "content", SYSTEM_PROMPT),
                                    Map.of("role", "user", "content", buildUserPrompt(request)))))
                    .retrieve()
                    .body(String.class);
            return extractContent(response).flatMap(this::parseRecommendation);
        } catch (RestClientException exception) {
            return Optional.empty();
        }
    }

    Optional<DietRecommendationResult> parseRecommendation(String content) {
        try {
            DietRecommendationResult result = objectMapper.readValue(stripMarkdownFence(content), DietRecommendationResult.class);
            return isComplete(result) ? Optional.of(result) : Optional.empty();
        } catch (JsonProcessingException exception) {
            return Optional.empty();
        }
    }

    public boolean testConnection() {
        AiProviderSettings settings = configService.getEffectiveSettings();
        if (!StringUtils.hasText(settings.apiKey())) return false;
        try {
            return createRestClient(settings.baseUrl(), settings.timeoutSeconds()).get()
                    .uri("/models")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + settings.apiKey())
                    .retrieve().toBodilessEntity().getStatusCode().is2xxSuccessful();
        } catch (RestClientException exception) {
            return false;
        }
    }

    private Optional<String> extractContent(String response) {
        if (!StringUtils.hasText(response)) {
            return Optional.empty();
        }
        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            return content.isTextual() ? Optional.of(content.asText()) : Optional.empty();
        } catch (JsonProcessingException exception) {
            return Optional.empty();
        }
    }

    private String buildUserPrompt(DietRecommendationRequest request) {
        return """
                Generate a personalized diet plan using the following user data.
                Diseases: %s
                Fasting glucose: %s mmol/L
                HbA1c: %s %%
                Blood pressure: %s/%s mmHg
                Total cholesterol: %s mmol/L
                Triglyceride: %s mmol/L
                Uric acid: %s umol/L
                Height: %s cm
                Weight: %s kg
                Preference: %s
                """.formatted(value(request.getDiseases()), value(request.getFastingGlucose()), value(request.getHba1c()),
                value(request.getSystolicPressure()), value(request.getDiastolicPressure()),
                value(request.getTotalCholesterol()), value(request.getTriglyceride()), value(request.getUricAcid()),
                value(request.getHeightCm()), value(request.getWeightKg()), value(request.getPreference()));
    }

    private boolean isComplete(DietRecommendationResult result) {
        return result != null
                && hasItems(result.getIndicatorWarnings())
                && hasItems(result.getRestrictions())
                && hasItems(result.getRecommendedFoods())
                && hasItems(result.getPrinciples())
                && result.getWeeklyPlan() != null
                && result.getWeeklyPlan().size() == 7
                && result.getWeeklyPlan().stream().allMatch(this::hasCompleteMeals);
    }

    private boolean hasItems(List<String> values) {
        return values != null && !values.isEmpty() && values.stream().allMatch(StringUtils::hasText);
    }

    private boolean hasCompleteMeals(MealDay day) {
        return day != null && StringUtils.hasText(day.day()) && StringUtils.hasText(day.breakfast())
                && StringUtils.hasText(day.lunch()) && StringUtils.hasText(day.dinner())
                && StringUtils.hasText(day.snack());
    }

    private String stripMarkdownFence(String content) {
        String trimmed = content == null ? "" : content.trim();
        if (trimmed.startsWith("```")) {
            int firstLineEnd = trimmed.indexOf('\n');
            int lastFence = trimmed.lastIndexOf("```");
            if (firstLineEnd >= 0 && lastFence > firstLineEnd) {
                return trimmed.substring(firstLineEnd + 1, lastFence).trim();
            }
        }
        return trimmed;
    }

    private String value(Object value) {
        return value == null ? "not provided" : value.toString();
    }

    private static RestClient createRestClient(String baseUrl, int timeoutSeconds) {
        Duration timeout = Duration.ofSeconds(Math.max(1, timeoutSeconds));
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(timeout).build());
        requestFactory.setReadTimeout(timeout);
        return RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build();
    }
}
