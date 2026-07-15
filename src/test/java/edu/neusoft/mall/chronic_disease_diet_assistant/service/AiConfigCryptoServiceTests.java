package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AiConfigCryptoServiceTests {

    @Test
    void encryptsAndDecryptsApiKeyWithAesGcm() {
        String key = Base64.getEncoder().encodeToString(new byte[32]);
        AiConfigCryptoService crypto = new AiConfigCryptoService(key);

        String encrypted = crypto.encrypt("test-api-key");

        assertThat(encrypted).doesNotContain("test-api-key");
        assertThat(crypto.decrypt(encrypted)).isEqualTo("test-api-key");
    }

    @Test
    void rejectsInvalidEncryptionKeyWhenEncrypting() {
        AiConfigCryptoService crypto = new AiConfigCryptoService("invalid");

        assertThatThrownBy(() -> crypto.encrypt("test-api-key"))
                .isInstanceOf(IllegalStateException.class);
    }
}
