package edu.neusoft.mall.chronic_disease_diet_assistant.model;

public record AiProviderSettings(String apiKey, String baseUrl, String modelName, int timeoutSeconds) {
}
