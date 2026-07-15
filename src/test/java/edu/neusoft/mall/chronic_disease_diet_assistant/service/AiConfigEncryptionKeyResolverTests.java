package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AiConfigEncryptionKeyResolverTests {

    @Test
    void usesWindowsUserEnvironmentValueWhenProcessValueIsMissing() {
        AiConfigEncryptionKeyResolver resolver = new AiConfigEncryptionKeyResolver(name -> {
            if ("AI_CONFIG_ENCRYPTION_KEY".equals(name)) {
                return "persisted-key";
            }
            return null;
        });

        assertThat(resolver.resolve("", "AI_CONFIG_ENCRYPTION_KEY"))
                .isEqualTo("persisted-key");
    }
}
