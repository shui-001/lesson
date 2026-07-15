package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.HealthAiChatMessageMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthAiChatMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HealthAiChatServiceTests {

    @Test
    void savesQuestionAndDeepSeekAnswerWithMedicalDisclaimer() {
        HealthAiChatMessageMapper mapper = mock(HealthAiChatMessageMapper.class);
        DeepSeekHealthChatClient client = mock(DeepSeekHealthChatClient.class);
        HealthProfileService profileService = mock(HealthProfileService.class);
        HealthIndicatorService indicatorService = mock(HealthIndicatorService.class);
        DietRecommendationService recommendationService = mock(DietRecommendationService.class);
        when(mapper.findRecentByUserId(anyLong())).thenReturn(List.of());
        when(client.ask(any(), any(), any())).thenReturn(Optional.of("晚餐可优先选择低嘌呤食物。"));

        HealthAiChatService service = new HealthAiChatService(mapper, client, profileService, indicatorService, recommendationService);
        HealthAiChatMessage answer = service.ask(7L, "我的尿酸偏高，晚餐能吃什么？");

        ArgumentCaptor<HealthAiChatMessage> captor = ArgumentCaptor.forClass(HealthAiChatMessage.class);
        verify(mapper, org.mockito.Mockito.times(2)).insert(captor.capture());
        List<HealthAiChatMessage> saved = captor.getAllValues();
        assertThat(saved.get(0).getUserId()).isEqualTo(7L);
        assertThat(saved.get(0).getRole()).isEqualTo("USER");
        assertThat(answer.getRole()).isEqualTo("ASSISTANT");
        assertThat(answer.getContent()).contains("不替代医生诊断或治疗");
        assertThat(answer.getSource()).isEqualTo("DEEPSEEK");
    }
}
