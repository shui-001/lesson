package edu.neusoft.mall.chronic_disease_diet_assistant.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthIndicatorRecord;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.RecommendationRecord;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.DietRecommendationService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.FoodItemService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.HealthIndicatorService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.HealthProfileService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private static final Map<String, Double> THRESHOLDS = new LinkedHashMap<>();

    static {
        THRESHOLDS.put("空腹血糖", 6.1);
        THRESHOLDS.put("糖化血红蛋白", 6.0);
        THRESHOLDS.put("总胆固醇", 5.2);
        THRESHOLDS.put("甘油三酯", 1.7);
        THRESHOLDS.put("尿酸", 420.0);
    }

    private final HealthProfileService profileService;
    private final DietRecommendationService recommendationService;
    private final FoodItemService foodItemService;
    private final HealthIndicatorService indicatorService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DashboardController(HealthProfileService profileService,
                               DietRecommendationService recommendationService,
                               FoodItemService foodItemService,
                               HealthIndicatorService indicatorService) {
        this.profileService = profileService;
        this.recommendationService = recommendationService;
        this.foodItemService = foodItemService;
        this.indicatorService = indicatorService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(HttpSession session, Model model) throws JsonProcessingException {
        Long userId = (Long) session.getAttribute("loginUserId");
        int profileCount = profileService.list(userId).size();
        int recordCount = recommendationService.findRecords(userId).size();
        long foodCount = foodItemService.search("", 1, 1).total();
        List<HealthIndicatorRecord> indicatorRecords = indicatorService.list(userId);
        HealthIndicatorRecord latestIndicator = indicatorRecords.isEmpty() ? null : indicatorRecords.get(0);
        model.addAttribute("profileCount", profileCount);
        model.addAttribute("recordCount", recordCount);
        model.addAttribute("foodCount", foodCount);
        model.addAttribute("indicatorCount", indicatorRecords.size());
        model.addAttribute("latestIndicator", latestIndicator);
        model.addAttribute("latestIndicatorAbnormalCount", indicatorService.abnormalCount(latestIndicator));
        model.addAttribute("indicatorWarnings", indicatorService.warnings(latestIndicator));
        model.addAttribute("reminders", buildReminders(profileCount, recordCount));

        RecommendationRecord latest = recommendationService.findLatestRecord(userId);
        model.addAttribute("latestRecord", latest);
        if (latest != null && latest.getIndicators() != null && !latest.getIndicators().isBlank()) {
            List<String> labels = new ArrayList<>();
            List<Double> values = new ArrayList<>();
            List<String> colors = new ArrayList<>();
            for (var entry : parseIndicatorsForChart(latest.getIndicators()).entrySet()) {
                labels.add(entry.getKey());
                values.add(entry.getValue());
                boolean abnormal = THRESHOLDS.containsKey(entry.getKey()) && entry.getValue() > THRESHOLDS.get(entry.getKey());
                colors.add(abnormal ? "rgba(255, 99, 132, 0.7)" : "rgba(75, 192, 192, 0.7)");
            }
            model.addAttribute("chartLabels", objectMapper.writeValueAsString(labels));
            model.addAttribute("chartValues", objectMapper.writeValueAsString(values));
            model.addAttribute("chartColors", objectMapper.writeValueAsString(colors));
            model.addAttribute("hasChart", !labels.isEmpty());
        }
        return "dashboard";
    }

    private List<String> buildReminders(int profileCount, int recordCount) {
        List<String> reminders = new ArrayList<>();
        if (profileCount == 0) {
            reminders.add("先建立健康档案，生成推荐时可自动带入身高、体重和慢性病信息。");
        } else {
            reminders.add("健康档案已建立，建议在体重或检查指标变化后及时更新。");
        }
        if (recordCount == 0) {
            reminders.add("还没有饮食推荐记录，可以从一次完整的检查指标开始生成。");
        } else {
            reminders.add("查看最近推荐记录，按食谱执行一周后可再次记录指标进行对比。");
        }
        reminders.add("本系统建议仅用于日常饮食管理，不能替代医生诊疗意见。");
        return reminders;
    }

    private Map<String, Double> parseIndicatorsForChart(String indicators) {
        Map<String, Double> data = new LinkedHashMap<>();
        for (String part : indicators.split(";")) {
            part = part.strip();
            if (part.isEmpty()) {
                continue;
            }
            int eqIdx = part.indexOf('=');
            if (eqIdx < 0) {
                continue;
            }
            String key = part.substring(0, eqIdx).strip();
            if (key.equals("血压")) {
                continue;
            }
            String num = part.substring(eqIdx + 1).strip().replaceAll("[^0-9.]", "");
            if (!num.isEmpty()) {
                try {
                    data.put(key, Double.parseDouble(num));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return data;
    }
}
