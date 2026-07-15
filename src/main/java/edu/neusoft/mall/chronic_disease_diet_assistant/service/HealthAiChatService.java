package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.HealthAiChatMessageMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthAiChatMessage;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthIndicatorRecord;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthProfile;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.RecommendationRecord;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class HealthAiChatService {

    private static final String DISCLAIMER = "提示：以上内容仅供健康管理参考，不替代医生诊断或治疗；如有不适或指标明显异常，请及时就医。";
    private final HealthAiChatMessageMapper mapper;
    private final DeepSeekHealthChatClient client;
    private final HealthProfileService profileService;
    private final HealthIndicatorService indicatorService;
    private final DietRecommendationService recommendationService;

    public HealthAiChatService(HealthAiChatMessageMapper mapper, DeepSeekHealthChatClient client,
                               HealthProfileService profileService, HealthIndicatorService indicatorService,
                               DietRecommendationService recommendationService) {
        this.mapper = mapper;
        this.client = client;
        this.profileService = profileService;
        this.indicatorService = indicatorService;
        this.recommendationService = recommendationService;
    }

    public List<HealthAiChatMessage> history(Long userId) {
        return mapper.findRecentByUserId(userId);
    }

    public HealthAiChatMessage ask(Long userId, String question) {
        String normalizedQuestion = question == null ? "" : question.trim();
        if (!StringUtils.hasText(normalizedQuestion) || normalizedQuestion.length() > 500) {
            throw new IllegalArgumentException("请输入 1-500 个字符的问题");
        }
        List<HealthAiChatMessage> previousHistory = history(userId);
        HealthAiChatMessage userMessage = newMessage(userId, "USER", normalizedQuestion, "USER");
        mapper.insert(userMessage);
        String answer = client.ask(normalizedQuestion, buildUserContext(userId), previousHistory).orElse(
                "DeepSeek 暂时不可用，当前无法生成健康问答。请稍后重试，或查看已有的饮食推荐和指标趋势。");
        HealthAiChatMessage assistantMessage = newMessage(userId, "ASSISTANT", answer + "\n\n" + DISCLAIMER,
                answer.startsWith("DeepSeek 暂时不可用") ? "FALLBACK" : "DEEPSEEK");
        mapper.insert(assistantMessage);
        return assistantMessage;
    }

    public int clearHistory(Long userId) {
        return mapper.deleteByUserId(userId);
    }

    private String buildUserContext(Long userId) {
        List<HealthProfile> profiles = profileService.list(userId);
        HealthProfile profile = profiles.isEmpty() ? null : profiles.get(0);
        HealthIndicatorRecord indicator = indicatorService.latest(userId);
        RecommendationRecord recommendation = recommendationService.findLatestRecord(userId);
        return """
                Health profile: %s
                Latest indicators: %s
                Latest recommendation summary: %s
                """.formatted(profile == null ? "not provided" : profileSummary(profile),
                indicator == null ? "not provided" : indicatorSummary(indicator),
                recommendation == null ? "not provided" : recommendationSummary(recommendation));
    }

    private String profileSummary(HealthProfile profile) {
        return "name=%s, age=%s, diseases=%s, height=%s cm, weight=%s kg, note=%s".formatted(profile.getProfileName(),
                profile.getAge(), profile.getDiseases(), profile.getHeightCm(), profile.getWeightKg(), profile.getNote());
    }

    private String indicatorSummary(HealthIndicatorRecord item) {
        return "date=%s, fasting glucose=%s, HbA1c=%s, blood pressure=%s/%s, cholesterol=%s, triglyceride=%s, uric acid=%s, BMI=%s".formatted(
                item.getRecordDate(), item.getFastingGlucose(), item.getHba1c(), item.getSystolicPressure(), item.getDiastolicPressure(),
                item.getTotalCholesterol(), item.getTriglyceride(), item.getUricAcid(), item.bmi());
    }

    private String recommendationSummary(RecommendationRecord item) {
        return "diseases=%s, restrictions=%s, principles=%s".formatted(item.getDiseases(), item.getRestrictions(), item.getPrinciples());
    }

    private HealthAiChatMessage newMessage(Long userId, String role, String content, String source) {
        HealthAiChatMessage message = new HealthAiChatMessage();
        message.setUserId(userId);
        message.setRole(role);
        message.setContent(content);
        message.setSource(source);
        return message;
    }
}
