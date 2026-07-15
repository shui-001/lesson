package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.AiProviderConfigMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.AiProviderConfig;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.AiProviderSettings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AiProviderConfigService {
    private final AiProviderConfigMapper mapper;
    private final AiConfigCryptoService crypto;
    private final AiProviderSettings environmentSettings;

    public AiProviderConfigService(AiProviderConfigMapper mapper,
                                   @Value("${AI_CONFIG_ENCRYPTION_KEY:${ai.config.encryption-key:}}") String encryptionKey,
                                   @Value("${deepseek.api-key:}") String apiKey,
                                   @Value("${deepseek.base-url:https://api.deepseek.com}") String baseUrl,
                                   @Value("${deepseek.model:deepseek-v4-flash}") String model,
                                   @Value("${deepseek.timeout-seconds:20}") int timeoutSeconds) {
        this.mapper = mapper;
        this.crypto = new AiConfigCryptoService(new AiConfigEncryptionKeyResolver()
                .resolve(encryptionKey, "AI_CONFIG_ENCRYPTION_KEY"));
        this.environmentSettings = new AiProviderSettings(apiKey, baseUrl, model, timeoutSeconds);
    }

    public AiProviderSettings getEffectiveSettings() {
        AiProviderConfig config = mapper.findLatest();
        if (config == null || !crypto.isAvailable()) return environmentSettings;
        try {
            return new AiProviderSettings(crypto.decrypt(config.getApiKeyEncrypted()), config.getBaseUrl(), config.getModelName(), config.getTimeoutSeconds());
        } catch (IllegalStateException ex) {
            return environmentSettings;
        }
    }

    public AiProviderConfig getForAdminDisplay() {
        AiProviderConfig config = mapper.findLatest();
        if (config == null) {
            config = new AiProviderConfig();
            config.setBaseUrl(environmentSettings.baseUrl());
            config.setModelName(environmentSettings.modelName());
            config.setTimeoutSeconds(environmentSettings.timeoutSeconds());
            config.setApiKey(environmentSettings.apiKey());
        } else if (crypto.isAvailable()) {
            config.setApiKey(crypto.decrypt(config.getApiKeyEncrypted()));
        }
        return config;
    }

    public void save(AiProviderConfig config, Long adminId) {
        validate(config);
        if (!crypto.isAvailable()) throw new IllegalStateException("未配置 AI_CONFIG_ENCRYPTION_KEY，无法保存数据库 AI 配置");
        AiProviderConfig existing = mapper.findLatest();
        config.setProviderName("DEEPSEEK");
        config.setApiKeyEncrypted(crypto.encrypt(config.getApiKey()));
        config.setUpdatedBy(adminId);
        if (existing == null) mapper.insert(config); else { config.setId(existing.getId()); mapper.update(config); }
    }

    public boolean canEncrypt() { return crypto.isAvailable(); }

    private void validate(AiProviderConfig config) {
        if (!StringUtils.hasText(config.getApiKey()) || !StringUtils.hasText(config.getModelName()) || !StringUtils.hasText(config.getBaseUrl())
                || !(config.getBaseUrl().startsWith("https://") || config.getBaseUrl().startsWith("http://"))
                || config.getTimeoutSeconds() == null || config.getTimeoutSeconds() < 1 || config.getTimeoutSeconds() > 120) {
            throw new IllegalArgumentException("请填写有效的 API Key、接口地址、模型名称和 1-120 秒超时时间");
        }
    }
}
