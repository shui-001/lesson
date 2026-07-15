package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.AiProviderSettings;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthAiChatMessage;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class DeepSeekHealthChatClient {

    private static final String SYSTEM_PROMPT = """
            You are a chronic-disease health education assistant. Use the supplied personal context only for general health and dietary education.
            Never diagnose disease, prescribe medicine, alter medication, or replace a physician, pharmacist, or dietitian.
            For urgent symptoms, dangerous readings, or medicine questions, advise the user to seek qualified medical care.
            Reply in clear Chinese, keep the answer practical and concise, and explicitly state that the answer is not a medical diagnosis or treatment plan.
            """;

    private final ObjectMapper objectMapper;
    private final AiProviderConfigService configService;

    public DeepSeekHealthChatClient(ObjectMapper objectMapper, AiProviderConfigService configService) {
        this.objectMapper = objectMapper;
        this.configService = configService;
    }

    public Optional<String> ask(String question, String userContext, List<HealthAiChatMessage> history) {
        AiProviderSettings settings = configService.getEffectiveSettings();
        if (!StringUtils.hasText(settings.apiKey())) return Optional.empty();
        try {
            String response = createRestClient(settings.baseUrl(), settings.timeoutSeconds()).post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + settings.apiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("model", settings.modelName(), "temperature", 0.3,
                            "messages", buildMessages(question, userContext, history)))
                    .retrieve().body(String.class);
            return extractContent(response);
        } catch (RestClientException exception) {
            return Optional.empty();
        }
    }

    private List<Map<String, String>> buildMessages(String question, String userContext, List<HealthAiChatMessage> history) {
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", SYSTEM_PROMPT + "\n\nUser context:\n" + userContext));
        for (HealthAiChatMessage item : history) {
            String role = "ASSISTANT".equals(item.getRole()) ? "assistant" : "user";
            messages.add(Map.of("role", role, "content", item.getContent()));
        }
        messages.add(Map.of("role", "user", "content", question));
        return messages;
    }

    private Optional<String> extractContent(String response) {
        if (!StringUtils.hasText(response)) return Optional.empty();
        try {
            JsonNode content = objectMapper.readTree(response).path("choices").path(0).path("message").path("content");
            return content.isTextual() && StringUtils.hasText(content.asText()) ? Optional.of(content.asText().trim()) : Optional.empty();
        } catch (JsonProcessingException exception) {
            return Optional.empty();
        }
    }

    private static RestClient createRestClient(String baseUrl, int timeoutSeconds) {
        Duration timeout = Duration.ofSeconds(Math.max(1, timeoutSeconds));
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(timeout).build());
        factory.setReadTimeout(timeout);
        return RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }
}
