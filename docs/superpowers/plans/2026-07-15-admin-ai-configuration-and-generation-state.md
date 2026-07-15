# Admin AI Configuration and Generation State Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Let administrators securely manage the live DeepSeek configuration and show a non-duplicating generation state on the recommendation page.

**Architecture:** Store the active provider configuration in MySQL as AES-GCM ciphertext, decrypt it only within the server-side configuration service, and make the DeepSeek client resolve the effective configuration on each request. The existing `/admin/**` interceptor protects configuration routes; the recommendation form uses a JavaScript overlay only for presentation while the server keeps its current AI and local-rule behavior.

**Tech Stack:** Spring Boot 3.5, MyBatis, MySQL, Java Cryptography Extension, Thymeleaf, Bootstrap, JUnit 5, AssertJ.

---

## File Structure

- Create `model/AiProviderConfig.java`: persisted provider configuration without plaintext storage.
- Create `mapper/AiProviderConfigMapper.java`: find and upsert the single active configuration.
- Create `service/AiConfigCryptoService.java`: AES-GCM encryption and decryption using `AI_CONFIG_ENCRYPTION_KEY`.
- Create `service/AiProviderConfigService.java`: validation, environment fallback, save, and connection test support.
- Modify `service/DeepSeekDietRecommendationClient.java`: resolve effective runtime configuration on every AI call.
- Modify `config/DatabaseMigrationConfig.java`: create `ai_provider_configs` for existing databases.
- Modify `schema-mysql.sql` and `schema-h2.sql`: create the configuration table for fresh installs.
- Modify `controller/AdminController.java`: administrator configuration view, save, and test endpoints.
- Create `templates/admin/ai-config.html`: administrator-only DeepSeek configuration form.
- Modify `templates/fragments/layout.html`: administrator-only AI configuration navigation entry.
- Modify `templates/recommendations/form.html` and `static/css/app.css`: loading overlay and disabled submit state.
- Create focused unit tests for encryption, configuration resolution, client fallback, and controller wiring.

### Task 1: Add the Persisted Configuration Contract

**Files:**
- Create: `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/model/AiProviderConfig.java`
- Create: `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/mapper/AiProviderConfigMapper.java`
- Modify: `src/main/resources/schema-mysql.sql`
- Modify: `src/main/resources/schema-h2.sql`
- Test: `src/test/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/AiProviderConfigServiceTests.java`

- [ ] **Step 1: Write a failing effective-configuration test**

```java
@Test
void usesSavedDatabaseConfigurationBeforeEnvironmentFallback() {
    AiProviderConfig saved = new AiProviderConfig();
    saved.setApiKeyEncrypted("ciphertext");
    saved.setBaseUrl("https://example.test");
    saved.setModelName("deepseek-chat");
    saved.setTimeoutSeconds(15);

    AiProviderConfigService service = new AiProviderConfigService(
            mapperReturning(saved), cryptoReturning("plain-key"), environmentFallback());

    AiProviderSettings settings = service.getEffectiveSettings();

    assertThat(settings.apiKey()).isEqualTo("plain-key");
    assertThat(settings.baseUrl()).isEqualTo("https://example.test");
}
```

- [ ] **Step 2: Run the test and verify it fails**

Run: `.\mvnw.cmd -Dtest=AiProviderConfigServiceTests test`

Expected: compilation failure because the model, mapper, service, and settings record do not exist.

- [ ] **Step 3: Add the model, mapper, and schema**

```sql
CREATE TABLE ai_provider_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    provider_name VARCHAR(40) NOT NULL,
    api_key_encrypted TEXT NOT NULL,
    base_url VARCHAR(255) NOT NULL,
    model_name VARCHAR(100) NOT NULL,
    timeout_seconds INT NOT NULL,
    updated_by BIGINT NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_ai_provider_config_admin FOREIGN KEY (updated_by) REFERENCES user_accounts(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

Implement mapper methods `findLatest()` and `upsert(AiProviderConfig config)`. For H2, use an equivalent `TIMESTAMP DEFAULT CURRENT_TIMESTAMP` schema without MySQL-only `ON UPDATE` syntax.

- [ ] **Step 4: Run the focused test again**

Run: `.\mvnw.cmd -Dtest=AiProviderConfigServiceTests test`

Expected: failure only because encryption and settings resolution are not implemented.

### Task 2: Add AES-GCM Encryption and Runtime Settings Resolution

**Files:**
- Create: `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/AiConfigCryptoService.java`
- Create: `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/AiProviderConfigService.java`
- Create: `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/AiProviderSettings.java`
- Test: `src/test/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/AiConfigCryptoServiceTests.java`
- Test: `src/test/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/AiProviderConfigServiceTests.java`

- [ ] **Step 1: Write the encryption round-trip test**

```java
@Test
void encryptsAndDecryptsApiKeyWithAesGcm() {
    AiConfigCryptoService crypto = new AiConfigCryptoService(base64Key());

    String encrypted = crypto.encrypt("test-api-key");

    assertThat(encrypted).doesNotContain("test-api-key");
    assertThat(crypto.decrypt(encrypted)).isEqualTo("test-api-key");
}
```

- [ ] **Step 2: Write the invalid-master-key test and run both tests**

```java
@Test
void rejectsMissingOrInvalidEncryptionKey() {
    assertThatThrownBy(() -> new AiConfigCryptoService("invalid"))
            .isInstanceOf(IllegalStateException.class);
}
```

Run: `.\mvnw.cmd -Dtest=AiConfigCryptoServiceTests,AiProviderConfigServiceTests test`

Expected: compilation failure because `AiConfigCryptoService` is absent.

- [ ] **Step 3: Implement AES-GCM and effective settings**

```java
private static final String TRANSFORMATION = "AES/GCM/NoPadding";
private static final int IV_LENGTH = 12;
private static final int TAG_LENGTH = 128;

public String encrypt(String value) {
    byte[] iv = new byte[IV_LENGTH];
    secureRandom.nextBytes(iv);
    Cipher cipher = Cipher.getInstance(TRANSFORMATION);
    cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH, iv));
    byte[] ciphertext = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
    return Base64.getEncoder().encodeToString(ByteBuffer.allocate(iv.length + ciphertext.length)
            .put(iv).put(ciphertext).array());
}
```

`AiProviderConfigService.getEffectiveSettings()` must return the latest decrypted database configuration when available, otherwise return the existing `deepseek.*` environment configuration. Reject save requests with blank values, non-HTTPS/HTTP base URLs, or timeouts outside 1-120. Keep plaintext only in method-local variables.

- [ ] **Step 4: Run encryption and configuration tests**

Run: `.\mvnw.cmd -Dtest=AiConfigCryptoServiceTests,AiProviderConfigServiceTests test`

Expected: PASS.

### Task 3: Wire Runtime AI Configuration and Existing Database Migration

**Files:**
- Modify: `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/DeepSeekDietRecommendationClient.java`
- Modify: `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/config/DatabaseMigrationConfig.java`
- Test: `src/test/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/DeepSeekDietRecommendationClientTests.java`

- [ ] **Step 1: Write the failing runtime-settings client test**

```java
@Test
void returnsEmptyWhenTheCurrentProviderSettingsHaveNoApiKey() {
    AiProviderConfigService configService = settingsService("https://example.test", "", 10);
    DeepSeekDietRecommendationClient client = new DeepSeekDietRecommendationClient(objectMapper, configService);

    assertThat(client.generate(new DietRecommendationRequest())).isEmpty();
}
```

- [ ] **Step 2: Run the focused client test**

Run: `.\mvnw.cmd -Dtest=DeepSeekDietRecommendationClientTests test`

Expected: compilation failure because the client does not accept configuration service injection.

- [ ] **Step 3: Use request-local provider settings and add migration**

```java
public Optional<DietRecommendationResult> generate(DietRecommendationRequest request) {
    AiProviderSettings settings = configService.getEffectiveSettings();
    if (!StringUtils.hasText(settings.apiKey())) {
        return Optional.empty();
    }
    RestClient client = createRestClient(settings.baseUrl(), settings.timeoutSeconds());
    // Send request with settings.model() and settings.apiKey().
}
```

Add `CREATE TABLE IF NOT EXISTS ai_provider_configs (...)` in `DatabaseMigrationConfig` so existing MySQL installations receive the table without schema reset.

- [ ] **Step 4: Run client tests**

Run: `.\mvnw.cmd -Dtest=DeepSeekDietRecommendationClientTests test`

Expected: PASS; malformed AI output and unavailable settings still result in local-rule fallback.

### Task 4: Add the Administrator Configuration Page

**Files:**
- Modify: `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/controller/AdminController.java`
- Create: `src/main/resources/templates/admin/ai-config.html`
- Modify: `src/main/resources/templates/fragments/layout.html`
- Test: `src/test/java/edu/neusoft/mall/chronic_disease_diet_assistant/controller/AdminControllerTests.java`

- [ ] **Step 1: Write failing admin endpoint tests**

```java
@Test
void administratorCanOpenAiConfigurationPage() throws Exception {
    mockMvc.perform(get("/admin/ai-config").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/ai-config"));
}

@Test
void ordinaryUserCannotAccessAiConfigurationPage() throws Exception {
    mockMvc.perform(get("/admin/ai-config").session(userSession()))
            .andExpect(status().is3xxRedirection());
}
```

- [ ] **Step 2: Run the admin endpoint tests**

Run: `.\mvnw.cmd -Dtest=AdminControllerTests test`

Expected: failure because the AI configuration route does not exist.

- [ ] **Step 3: Implement administrator-only routes and form**

```java
@GetMapping("/admin/ai-config")
public String aiConfig(Model model) {
    model.addAttribute("config", aiProviderConfigService.getForAdminDisplay());
    return "admin/ai-config";
}

@PostMapping("/admin/ai-config")
public String saveAiConfig(@ModelAttribute AiProviderConfig config, HttpSession session,
                           RedirectAttributes attributes) {
    aiProviderConfigService.save(config, currentUserId(session));
    operationLogService.log(session, "更新 AI 配置", "AI 配置", null, "DeepSeek 配置已更新");
    attributes.addFlashAttribute("message", "AI 配置已保存并立即生效");
    return "redirect:/admin/ai-config";
}
```

Render API key as a normal text input as requested, but do not add it to flash attributes, HTML comments, JavaScript, or operation logs. Add a Test Connection POST route that uses synthetic content and records only a success/failure status. Add the navigation link with `th:if="${session.loginUserRole == 'ADMIN'}"`.

- [ ] **Step 4: Run administrator tests**

Run: `.\mvnw.cmd -Dtest=AdminControllerTests test`

Expected: PASS; user sessions cannot access `/admin/ai-config`.

### Task 5: Add Recommendation Generation State

**Files:**
- Modify: `src/main/resources/templates/recommendations/form.html`
- Modify: `src/main/resources/static/css/app.css`
- Test: `src/test/java/edu/neusoft/mall/chronic_disease_diet_assistant/controller/RecommendationTemplateTests.java`

- [ ] **Step 1: Write a failing template-content test**

```java
@Test
void recommendationTemplateContainsGeneratingOverlay() throws IOException {
    String html = Files.readString(Path.of("src/main/resources/templates/recommendations/form.html"));

    assertThat(html).contains("recommendationGeneratingOverlay");
    assertThat(html).contains("正在生成个性化饮食方案");
    assertThat(html).contains("submit", "disabled");
}
```

- [ ] **Step 2: Run the template test**

Run: `.\mvnw.cmd -Dtest=RecommendationTemplateTests test`

Expected: failure because the overlay markup and submit handler do not exist.

- [ ] **Step 3: Add overlay markup, submit handler, and CSS**

```html
<div id="recommendationGeneratingOverlay" class="recommendation-generating-overlay d-none" role="status" aria-live="polite">
    <div class="recommendation-generating-dialog">
        <div class="spinner-border text-success" aria-hidden="true"></div>
        <p>正在生成个性化饮食方案</p>
    </div>
</div>
```

```javascript
document.querySelector('form[action$="/recommendations"]')?.addEventListener('submit', function () {
    const button = this.querySelector('button[type="submit"]');
    if (!this.checkValidity() || button.disabled) return;
    button.disabled = true;
    document.getElementById('recommendationGeneratingOverlay').classList.remove('d-none');
});
```

Use a fixed full-viewport overlay with a non-card background layer and a compact centered status panel. Preserve the existing responsive recommendation layout.

- [ ] **Step 4: Run the template test**

Run: `.\mvnw.cmd -Dtest=RecommendationTemplateTests test`

Expected: PASS.

### Task 6: Verify End-to-End Behavior

**Files:**
- Modify only if verification exposes a defect in files above.

- [ ] **Step 1: Run all tests**

Run: `$env:JAVA_HOME='C:\Users\lenovo\.jdks\ms-17.0.19'; $env:Path="$env:JAVA_HOME\bin;$env:Path"; .\mvnw.cmd test`

Expected: exit code 0 with all tests passing.

- [ ] **Step 2: Start with a generated encryption key**

Run: `$key = [Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Maximum 256 })); $env:AI_CONFIG_ENCRYPTION_KEY=$key; .\mvnw.cmd spring-boot:run`

Expected: application starts with MySQL and creates `ai_provider_configs` if it was missing.

- [ ] **Step 3: Verify administrator behavior**

Open `/admin/ai-config` as an administrator. Save a valid configuration, reload the page to verify the complete key display, run Test Connection, and confirm operation logs do not contain the key.

- [ ] **Step 4: Verify ordinary-user isolation and loading UI**

Open `/recommendations` as an ordinary user: no AI configuration navigation appears and `/admin/ai-config` redirects. Submit a recommendation and verify the overlay appears immediately, the button disables, and the result page renders either DeepSeek or local-rule source.
