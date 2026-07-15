# DeepSeek Diet Recommendation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Generate personalized diet recommendations through DeepSeek while keeping deterministic health summaries and reliable local-rule fallback.

**Architecture:** `DietRecommendationService` remains responsible for persistence and local health-risk calculation. A focused `DeepSeekDietRecommendationClient` converts the request into a constrained prompt, calls DeepSeek, parses strict JSON, and returns a valid result or empty. The service chooses DeepSeek when available and otherwise reuses the existing rule engine.

**Tech Stack:** Spring Boot 3.5, Spring `RestClient`, Jackson, Thymeleaf, JUnit 5, AssertJ.

---

## File Structure

- Create `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/DietRecommendationGenerator.java`: small interface that exposes one AI-generation operation to the recommendation service.
- Create `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/DeepSeekDietRecommendationClient.java`: `DietRecommendationGenerator` implementation with DeepSeek HTTP request, prompt construction, JSON extraction, and result validation.
- Modify `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/DietRecommendationService.java`: AI-first orchestration, deterministic health summary, and local fallback.
- Modify `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/model/DietRecommendationResult.java`: generation-source field for the view.
- Modify `src/main/resources/application.properties`: environment-variable-based DeepSeek settings with no embedded key.
- Modify `src/main/resources/templates/recommendations/form.html`: render the generation source above recommendation content.
- Modify `src/test/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/DietRecommendationServiceTests.java`: AI-success and fallback regression tests.
- Create `src/test/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/DeepSeekDietRecommendationClientTests.java`: JSON contract validation tests without network access.

### Task 1: Add the AI Result Contract

**Files:**
- Modify: `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/model/DietRecommendationResult.java`
- Test: `src/test/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/DeepSeekDietRecommendationClientTests.java`

- [ ] **Step 1: Write the failing JSON-contract test**

```java
@Test
void parsesACompleteSevenDayAiRecommendation() {
    String json = """
            {"indicatorWarnings":["血糖偏高"],"restrictions":["避免含糖饮料"],
             "recommendedFoods":["燕麦"],"principles":["少盐少油"],"weeklyPlan":[
             {"day":"周一","breakfast":"燕麦","lunch":"杂粮饭","dinner":"豆腐","snack":"无糖酸奶"},
             {"day":"周二","breakfast":"鸡蛋","lunch":"蔬菜","dinner":"全麦面","snack":"苹果"},
             {"day":"周三","breakfast":"小米粥","lunch":"鱼肉","dinner":"青菜","snack":"坚果"},
             {"day":"周四","breakfast":"豆浆","lunch":"糙米","dinner":"菌菇","snack":"牛奶"},
             {"day":"周五","breakfast":"燕麦","lunch":"鸡胸肉","dinner":"蔬菜","snack":"梨"},
             {"day":"周六","breakfast":"全麦面包","lunch":"豆腐","dinner":"山药","snack":"黄瓜"},
             {"day":"周日","breakfast":"小米粥","lunch":"杂粮饭","dinner":"青菜","snack":"酸奶"}]}
            """;

    DietRecommendationResult result = client.parseRecommendation(json).orElseThrow();

    assertThat(result.getWeeklyPlan()).hasSize(7);
    assertThat(result.getRestrictions()).contains("避免含糖饮料");
}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `$env:JAVA_HOME='C:\Users\lenovo\.jdks\ms-17.0.19'; $env:Path="$env:JAVA_HOME\bin;$env:Path"; .\mvnw.cmd -Dtest=DeepSeekDietRecommendationClientTests test`

Expected: compilation failure because `DeepSeekDietRecommendationClient` and `parseRecommendation` do not exist.

- [ ] **Step 3: Add a generation-source property**

```java
private String generationSource;

public String getGenerationSource() {
    return generationSource;
}

public void setGenerationSource(String generationSource) {
    this.generationSource = generationSource;
}
```

- [ ] **Step 4: Run the test again**

Run the command from Step 2.

Expected: it still fails only because the client has not been implemented.

### Task 2: Implement and Validate the DeepSeek Client

**Files:**
- Create: `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/DietRecommendationGenerator.java`
- Create: `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/DeepSeekDietRecommendationClient.java`
- Create: `src/test/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/DeepSeekDietRecommendationClientTests.java`

- [ ] **Step 1: Write failing invalid-output tests**

```java
@Test
void rejectsAiOutputWithFewerThanSevenDays() {
    String invalidJson = """
            {"indicatorWarnings":["x"],"restrictions":["x"],"recommendedFoods":["x"],
             "principles":["x"],"weeklyPlan":[]}
            """;

    assertThat(client.parseRecommendation(invalidJson)).isEmpty();
}

@Test
void rejectsAiOutputWithBlankMealFields() {
    String invalidJson = completeJson.replace("\"燕麦\"", "\" \"");

    assertThat(client.parseRecommendation(invalidJson)).isEmpty();
}
```

- [ ] **Step 2: Run the client tests to verify they fail**

Run: `.\mvnw.cmd -Dtest=DeepSeekDietRecommendationClientTests test`

Expected: compilation failure because `parseRecommendation` is unavailable.

- [ ] **Step 3: Implement the isolated client**

```java
public interface DietRecommendationGenerator {
    Optional<DietRecommendationResult> generate(DietRecommendationRequest request);
}

@Component
public class DeepSeekDietRecommendationClient implements DietRecommendationGenerator {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;

    public Optional<DietRecommendationResult> generate(DietRecommendationRequest request) {
        if (!StringUtils.hasText(apiKey)) {
            return Optional.empty();
        }
        try {
            DeepSeekChatResponse response = restClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(buildChatRequest(request))
                    .retrieve()
                    .body(DeepSeekChatResponse.class);
            return response == null ? Optional.empty()
                    : response.choices().stream().findFirst()
                    .flatMap(choice -> parseRecommendation(choice.message().content()));
        } catch (RestClientException | JsonProcessingException exception) {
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
}
```

Add nested records `DeepSeekChatRequest`, `ChatMessage`, `DeepSeekChatResponse`, `Choice`, and `AssistantMessage` so Jackson maps the response without untyped maps. `buildChatRequest` must create a Chinese system prompt that forbids diagnosis and medication instructions, requires JSON only, and requires exactly seven complete meal-plan rows. `isComplete` must require non-empty arrays and seven rows whose `day`, `breakfast`, `lunch`, `dinner`, and `snack` values are nonblank.

- [ ] **Step 4: Run the focused client tests**

Run: `.\mvnw.cmd -Dtest=DeepSeekDietRecommendationClientTests test`

Expected: PASS with three tests, no outbound network request.

### Task 3: Orchestrate AI-First Generation and Fallback

**Files:**
- Modify: `src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/DietRecommendationService.java:29-56,58-120`
- Modify: `src/test/java/edu/neusoft/mall/chronic_disease_diet_assistant/service/DietRecommendationServiceTests.java`

- [ ] **Step 1: Write the AI-success test**

```java
@Test
void usesAiRecommendationAndKeepsTheLocalHealthSummary() {
    DietRecommendationResult aiResult = completeResult();
    DietRecommendationGenerator client = request -> Optional.of(aiResult);
    DietRecommendationService service = new DietRecommendationService(dummyMapper(), dummyMealMapper(), client);

    DietRecommendationResult result = service.buildResult(requestWithHighGlucose());

    assertThat(result.getGenerationSource()).isEqualTo("DEEPSEEK");
    assertThat(result.getHealthSummary().getRiskLevel()).isEqualTo("medium");
}
```

- [ ] **Step 2: Write the fallback test**

```java
@Test
void fallsBackToLocalRulesWhenAiReturnsEmpty() {
    DietRecommendationGenerator client = request -> Optional.empty();
    DietRecommendationService service = new DietRecommendationService(dummyMapper(), dummyMealMapper(), client);

    DietRecommendationResult result = service.buildResult(requestWithHighGlucose());

    assertThat(result.getGenerationSource()).isEqualTo("LOCAL_RULES");
    assertThat(result.getRestrictions()).isNotEmpty();
    assertThat(result.getWeeklyPlan()).hasSize(7);
}
```

- [ ] **Step 3: Run the service tests to verify the new tests fail**

Run: `.\mvnw.cmd -Dtest=DietRecommendationServiceTests test`

Expected: compilation failure because the three-argument constructor and source behavior do not exist.

- [ ] **Step 4: Implement orchestration without changing persistence**

```java
DietRecommendationResult buildResult(DietRecommendationRequest request) {
    HealthRiskSummary healthSummary = buildHealthSummary(request);
    Optional<DietRecommendationResult> aiResult = deepSeekClient.generate(request);
    if (aiResult.isPresent()) {
        DietRecommendationResult result = aiResult.get();
        result.setHealthSummary(healthSummary);
        result.setGenerationSource("DEEPSEEK");
        return result;
    }
    DietRecommendationResult result = buildRuleResult(request);
    result.setHealthSummary(healthSummary);
    result.setGenerationSource("LOCAL_RULES");
    return result;
}
```

Rename the current `buildResult` body to `buildRuleResult`, remove its final health-summary assignment, and add a constructor parameter for `DietRecommendationGenerator`. Keep `saveRecord` unchanged so existing database records retain the same format.

- [ ] **Step 5: Run service tests after implementation**

Run: `.\mvnw.cmd -Dtest=DietRecommendationServiceTests test`

Expected: PASS, including the existing disease, BMI, and risk tests.

### Task 4: Add Safe Configuration and Source Notice

**Files:**
- Modify: `src/main/resources/application.properties:12-23`
- Modify: `src/main/resources/templates/recommendations/form.html:78-103`

- [ ] **Step 1: Add non-secret configuration defaults**

```properties
deepseek.api-key=${DEEPSEEK_API_KEY:}
deepseek.base-url=${DEEPSEEK_BASE_URL:https://api.deepseek.com}
deepseek.model=${DEEPSEEK_MODEL:deepseek-chat}
deepseek.timeout-seconds=${DEEPSEEK_TIMEOUT_SECONDS:20}
```

- [ ] **Step 2: Add the result-source notice above the health summary**

```html
<div class="alert alert-info app-alert mb-3" th:if="${result != null}">
    <span th:if="${result.generationSource == 'DEEPSEEK'}">本次方案由 DeepSeek 智能生成。</span>
    <span th:if="${result.generationSource == 'LOCAL_RULES'}">DeepSeek 暂不可用，本次使用本地规则生成方案。</span>
</div>
```

- [ ] **Step 3: Verify no secret is present in project configuration**

Run: `rg -n "sk-[A-Za-z0-9]+|DEEPSEEK_API_KEY" src/main/resources docs`

Expected: only the environment-variable placeholder appears; no literal API key is printed.

### Task 5: Run the Full Verification Suite

**Files:**
- Modify only if a test exposes a contract mismatch in the files listed above.

- [ ] **Step 1: Run all Maven tests**

Run: `$env:JAVA_HOME='C:\Users\lenovo\.jdks\ms-17.0.19'; $env:Path="$env:JAVA_HOME\bin;$env:Path"; .\mvnw.cmd test`

Expected: exit code 0 and no test failures.

- [ ] **Step 2: Validate fallback without a key**

Run: `Remove-Item Env:DEEPSEEK_API_KEY -ErrorAction SilentlyContinue; .\mvnw.cmd spring-boot:run`

Expected: the app starts on port 8084 and a submitted recommendation displays the local-rule source notice.

- [ ] **Step 3: Validate a configured-key request without exposing the key**

Run: `$env:DEEPSEEK_API_KEY='<set in current shell>'; .\mvnw.cmd spring-boot:run`

Expected: a valid DeepSeek response renders the existing cards and seven-day table; an API failure still renders the local-rule notice.

- [ ] **Step 4: Inspect the final diff**

Run: `git diff -- src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/service src/main/java/edu/neusoft/mall/chronic_disease_diet_assistant/model/DietRecommendationResult.java src/main/resources/application.properties src/main/resources/templates/recommendations/form.html src/test/java/edu/neusoft/mall/chronic_disease_diet_assistant/service`

Expected: only the planned DeepSeek integration, fallback, source notice, and tests are present.
