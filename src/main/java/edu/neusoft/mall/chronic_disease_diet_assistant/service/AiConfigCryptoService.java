package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public class AiConfigCryptoService {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int KEY_LENGTH = 32;
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    private final String encodedKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public AiConfigCryptoService(String encodedKey) {
        this.encodedKey = encodedKey;
    }

    public String encrypt(String value) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey(), new GCMParameterSpec(TAG_LENGTH, iv));
            byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(ByteBuffer.allocate(iv.length + encrypted.length)
                    .put(iv).put(encrypted).array());
        } catch (Exception exception) {
            throw new IllegalStateException("AI configuration encryption failed", exception);
        }
    }

    public String decrypt(String value) {
        try {
            byte[] combined = Base64.getDecoder().decode(value);
            if (combined.length <= IV_LENGTH) {
                throw new IllegalArgumentException("Encrypted AI configuration is invalid");
            }
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), new GCMParameterSpec(TAG_LENGTH, combined, 0, IV_LENGTH));
            return new String(cipher.doFinal(Arrays.copyOfRange(combined, IV_LENGTH, combined.length)), StandardCharsets.UTF_8);
        } catch (Exception exception) {
            throw new IllegalStateException("AI configuration decryption failed", exception);
        }
    }

    public boolean isAvailable() {
        try {
            secretKey();
            return true;
        } catch (IllegalStateException exception) {
            return false;
        }
    }

    private SecretKey secretKey() {
        try {
            byte[] key = Base64.getDecoder().decode(encodedKey == null ? "" : encodedKey);
            if (key.length != KEY_LENGTH) {
                throw new IllegalArgumentException("Key must contain 32 bytes");
            }
            return new SecretKeySpec(key, "AES");
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("AI_CONFIG_ENCRYPTION_KEY must be Base64-encoded 256-bit AES key", exception);
        }
    }
}
