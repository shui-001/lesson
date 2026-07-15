package edu.neusoft.mall.chronic_disease_diet_assistant.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AiProviderConfig {
    private Long id;
    private String providerName = "DEEPSEEK";
    private String apiKeyEncrypted;
    private String apiKey;
    private String baseUrl = "https://api.deepseek.com";
    private String modelName = "deepseek-v4-flash";
    private Integer timeoutSeconds = 20;
    private Long updatedBy;
    private LocalDateTime updatedAt;
}
