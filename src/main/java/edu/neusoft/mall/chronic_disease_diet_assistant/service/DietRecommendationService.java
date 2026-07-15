package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.MealPlanDayMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.RecommendationRecordMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.DietRecommendationRequest;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.DietRecommendationResult;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.DiseaseOption;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthRiskSummary;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.MealDay;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.MealPlanDayRecord;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.RecommendationRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;

@Service
public class DietRecommendationService {

    private static final String DIABETES = "diabetes";
    private static final String HYPERTENSION = "hypertension";
    private static final String HYPERLIPIDEMIA = "hyperlipidemia";
    private static final String GOUT = "gout";

    private final RecommendationRecordMapper recordMapper;
    private final MealPlanDayMapper mealPlanDayMapper;
    private final DietRecommendationGenerator deepSeekGenerator;

    public DietRecommendationService(RecommendationRecordMapper recordMapper, MealPlanDayMapper mealPlanDayMapper) {
        this(recordMapper, mealPlanDayMapper, request -> java.util.Optional.empty());
    }

    @Autowired
    public DietRecommendationService(RecommendationRecordMapper recordMapper, MealPlanDayMapper mealPlanDayMapper,
                                     DietRecommendationGenerator deepSeekGenerator) {
        this.recordMapper = recordMapper;
        this.mealPlanDayMapper = mealPlanDayMapper;
        this.deepSeekGenerator = deepSeekGenerator;
    }

    public List<DiseaseOption> getSupportedDiseases() {
        return List.of(
                new DiseaseOption(DIABETES, "糖尿病"),
                new DiseaseOption(HYPERTENSION, "高血压"),
                new DiseaseOption(HYPERLIPIDEMIA, "高血脂"),
                new DiseaseOption(GOUT, "高尿酸/痛风")
        );
    }

    public DietRecommendationResult generate(DietRecommendationRequest request) {
        DietRecommendationResult result = buildResult(request);
        saveRecord(request, result, null);
        return result;
    }

    public DietRecommendationResult generateForUser(DietRecommendationRequest request, Long userId) {
        DietRecommendationResult result = buildResult(request);
        saveRecord(request, result, userId);
        return result;
    }

    DietRecommendationResult buildResult(DietRecommendationRequest request) {
        return deepSeekGenerator.generate(request)
                .map(result -> completeAiResult(request, result))
                .orElseGet(() -> buildRuleResult(request));
    }

    private DietRecommendationResult completeAiResult(DietRecommendationRequest request, DietRecommendationResult result) {
        result.setHealthSummary(buildHealthSummary(request));
        result.setGenerationSource("DEEPSEEK");
        return result;
    }

    private DietRecommendationResult buildRuleResult(DietRecommendationRequest request) {
        DietRecommendationResult result = new DietRecommendationResult();
        Set<String> warnings = new LinkedHashSet<>();
        Set<String> restrictions = new LinkedHashSet<>();
        Set<String> foods = new LinkedHashSet<>();
        Set<String> principles = new LinkedHashSet<>();
        List<String> diseases = request.getDiseases() == null ? List.of() : request.getDiseases();

        if (diseases.isEmpty()) {
            warnings.add("请至少选择一种慢性病类型；当前结果按通用控糖、控盐、低脂原则生成。");
        }

        applyIndicatorWarnings(request, warnings);

        if (diseases.contains(DIABETES)) {
            restrictions.add("避免含糖饮料、甜点、蜂蜜、糖果和大量精制主食。");
            restrictions.add("减少白粥、白面包、糯米饭等升糖较快的食物。");
            foods.add("非淀粉类蔬菜、全谷物、豆制品、鱼虾、去皮禽肉、低脂奶。");
            principles.add("采用糖尿病餐盘法：半盘非淀粉类蔬菜，四分之一优质蛋白，四分之一优质碳水。");
            principles.add("主食分配到三餐，避免一餐集中摄入大量碳水。");
        }

        if (diseases.contains(HYPERTENSION)) {
            restrictions.add("少吃咸菜、腊肉、香肠、方便面、火锅蘸料和高盐外卖。");
            restrictions.add("限制重口味调味品，如酱油、豆瓣酱、味精和鸡精。");
            foods.add("深色蔬菜、水果、低脂奶、杂粮、坚果少量、鱼类。");
            principles.add("参考 DASH 饮食：多蔬果、低脂奶、全谷物，减少盐和饱和脂肪。");
            principles.add("每日钠摄入尽量低于 2300 mg，高血压人群可向 1500 mg 目标靠近。");
        }

        if (diseases.contains(HYPERLIPIDEMIA)) {
            restrictions.add("减少肥肉、动物油、油炸食品、奶油糕点、反式脂肪和加工肉。");
            restrictions.add("少吃动物内脏、蟹黄、鱼籽等高胆固醇食物。");
            foods.add("燕麦、荞麦、豆类、深海鱼、橄榄油、绿叶菜、菌菇。");
            principles.add("优先选择蒸、煮、炖、凉拌，烹调用油定量。");
            principles.add("增加可溶性膳食纤维，帮助改善血脂管理。");
        }

        if (diseases.contains(GOUT)) {
            restrictions.add("避免动物内脏、浓肉汤、啤酒、烈酒和大量海鲜。");
            restrictions.add("少喝含果糖饮料，痛风发作期避免饮酒。");
            foods.add("鸡蛋、低脂奶、浅色蔬菜、全谷物、樱桃、足量白水。");
            principles.add("控制高嘌呤食物，保持足量饮水，避免快速减重。");
            principles.add("肉类每日少量，优先选择水煮后弃汤的瘦肉或禽肉。");
        }

        if (StringUtils.hasText(request.getPreference())) {
            principles.add("已记录口味偏好：" + request.getPreference() + "。建议在控盐、控糖、低脂基础上调整风味。");
        }

        if (foods.isEmpty()) {
            foods.add("蔬菜、全谷物、优质蛋白、低脂奶、适量水果和足量饮水。");
            principles.add("三餐规律，少油少盐，避免暴饮暴食。");
        }

        result.setIndicatorWarnings(new ArrayList<>(warnings));
        result.setRestrictions(new ArrayList<>(restrictions));
        result.setRecommendedFoods(new ArrayList<>(foods));
        result.setPrinciples(new ArrayList<>(principles));
        result.setWeeklyPlan(buildWeeklyPlan(diseases));
        result.setHealthSummary(buildHealthSummary(request));
        result.setGenerationSource("LOCAL_RULES");
        return result;
    }

    HealthRiskSummary buildHealthSummary(DietRecommendationRequest request) {
        HealthRiskSummary summary = new HealthRiskSummary();
        Double bmi = calculateBmi(request);
        if (bmi != null) {
            summary.setBmi(Math.round(bmi * 10.0) / 10.0);
            summary.setBmiLabel(labelBmi(bmi));
        }

        int abnormalCount = countAbnormalIndicators(request);
        summary.setAbnormalCount(abnormalCount);
        if (abnormalCount >= 4) {
            summary.setRiskLevel("high");
            summary.setRiskLabel("高风险");
            summary.setAdvice("多项指标超出建议范围，建议尽快结合医生或营养师意见调整饮食方案。");
        } else if (abnormalCount >= 2) {
            summary.setRiskLevel("medium");
            summary.setRiskLabel("中风险");
            summary.setAdvice("存在多项需要关注的指标，建议坚持控糖、控盐、低脂并定期复查。");
        } else {
            summary.setRiskLevel("low");
            summary.setRiskLabel("低风险");
            summary.setAdvice("当前异常指标较少，建议继续保持规律饮食和稳定监测。");
        }
        return summary;
    }

    private int countAbnormalIndicators(DietRecommendationRequest request) {
        int count = 0;
        if (request.getFastingGlucose() != null && request.getFastingGlucose() >= 7.0) {
            count++;
        }
        if (request.getHba1c() != null && request.getHba1c() >= 6.5) {
            count++;
        }
        if ((request.getSystolicPressure() != null && request.getSystolicPressure() >= 140)
                || (request.getDiastolicPressure() != null && request.getDiastolicPressure() >= 90)) {
            count++;
        }
        if (request.getTotalCholesterol() != null && request.getTotalCholesterol() >= 5.2) {
            count++;
        }
        if (request.getTriglyceride() != null && request.getTriglyceride() >= 1.7) {
            count++;
        }
        if (request.getUricAcid() != null && request.getUricAcid() >= 420) {
            count++;
        }
        return count;
    }

    private String labelBmi(double bmi) {
        if (bmi < 18.5) {
            return "偏瘦";
        }
        if (bmi < 24.0) {
            return "正常";
        }
        if (bmi < 28.0) {
            return "超重";
        }
        return "肥胖";
    }

    private void applyIndicatorWarnings(DietRecommendationRequest request, Set<String> warnings) {
        if (request.getFastingGlucose() != null && request.getFastingGlucose() >= 7.0) {
            warnings.add("空腹血糖偏高：建议减少精制碳水和含糖饮品，餐后适量活动。");
        }
        if (request.getHba1c() != null && request.getHba1c() >= 6.5) {
            warnings.add("糖化血红蛋白偏高：需要关注长期血糖控制，建议规律记录餐后血糖。");
        }
        if ((request.getSystolicPressure() != null && request.getSystolicPressure() >= 140)
                || (request.getDiastolicPressure() != null && request.getDiastolicPressure() >= 90)) {
            warnings.add("血压偏高：建议严格控盐，减少加工食品和高盐调味品。");
        }
        if (request.getTotalCholesterol() != null && request.getTotalCholesterol() >= 5.2) {
            warnings.add("总胆固醇偏高：建议减少饱和脂肪和反式脂肪。");
        }
        if (request.getTriglyceride() != null && request.getTriglyceride() >= 1.7) {
            warnings.add("甘油三酯偏高：建议减少酒精、甜食和精制主食。");
        }
        if (request.getUricAcid() != null && request.getUricAcid() >= 420) {
            warnings.add("尿酸偏高：建议控制高嘌呤食物并增加饮水。");
        }
        Double bmi = calculateBmi(request);
        if (bmi != null && bmi >= 24) {
            warnings.add("BMI 约为 " + String.format("%.1f", bmi) + "：建议控制总能量摄入，配合规律运动。");
        }
    }

    private Double calculateBmi(DietRecommendationRequest request) {
        if (request.getHeightCm() == null || request.getWeightKg() == null || request.getHeightCm() <= 0) {
            return null;
        }
        double heightM = request.getHeightCm() / 100.0;
        return request.getWeightKg() / (heightM * heightM);
    }

    private List<MealDay> buildWeeklyPlan(List<String> diseases) {
        boolean gout = diseases.contains(GOUT);
        boolean diabetes = diseases.contains(DIABETES);
        boolean hypertension = diseases.contains(HYPERTENSION);
        String staple = diabetes ? "杂粮饭半碗" : "杂粮饭一小碗";
        String seasoning = hypertension ? "少盐" : "清淡";
        String protein = gout ? "鸡蛋或低脂奶" : "清蒸鱼或鸡胸肉";

        return List.of(
                new MealDay("周一", "燕麦粥、鸡蛋、凉拌黄瓜", staple + "、" + seasoning + "西兰花、" + protein, "荞麦面、番茄炒蛋、青菜", "无糖酸奶"),
                new MealDay("周二", "全麦面包、低脂奶、苹果半个", staple + "、香菇青菜、豆腐", "南瓜小米粥、清炒菠菜、白灼虾少量", "坚果一小把"),
                new MealDay("周三", "杂粮馒头半个、鸡蛋羹、拌生菜", staple + "、冬瓜海带汤、去皮鸡腿肉", "玉米半根、菌菇豆腐煲、油麦菜", "圣女果"),
                new MealDay("周四", "无糖豆浆、燕麦、黄瓜条", staple + "、芹菜香干、清蒸鱼", "红薯小份、白菜豆腐汤、凉拌木耳", "低脂奶"),
                new MealDay("周五", "荞麦粥、鸡蛋、拌菠菜", staple + "、彩椒鸡丁、蒜蓉生菜", "全麦面、番茄青菜、豆腐丝", "梨半个"),
                new MealDay("周六", "全麦卷饼、低脂奶、番茄", staple + "、清炒莴笋、" + protein, "山药小份、菌菇青菜汤、鸡蛋", "黄瓜或胡萝卜条"),
                new MealDay("周日", "小米粥、鸡蛋、凉拌海带丝", staple + "、清炒苦瓜、豆腐", "杂粮粥、蒸南瓜、清炒上海青", "无糖酸奶")
        );
    }

    public List<RecommendationRecord> findRecords(Long userId) {
        return recordMapper.findByUserId(userId);
    }

    public List<RecommendationRecord> findAllRecords() {
        return recordMapper.findAll();
    }

    public int countAllRecords() {
        return recordMapper.countAll();
    }

    public RecommendationRecord findRecord(Long id, Long userId) {
        RecommendationRecord record = recordMapper.findByIdAndUserId(id, userId);
        if (record == null) {
            throw new IllegalArgumentException("推荐记录不存在");
        }
        return record;
    }

    public List<MealPlanDayRecord> findMealDays(Long recommendationId) {
        return mealPlanDayMapper.findByRecommendationId(recommendationId);
    }

    private void saveRecord(DietRecommendationRequest request, DietRecommendationResult result, Long userId) {
        RecommendationRecord record = new RecommendationRecord();
        record.setUserId(userId);
        record.setProfileId(request.getProfileId());
        record.setPatientName(StringUtils.hasText(request.getPatientName()) ? request.getPatientName() : "匿名用户");
        record.setDiseases(String.join(",", request.getDiseases() == null ? List.of() : request.getDiseases()));
        record.setIndicators(buildIndicatorText(request));
        record.setRestrictions(String.join("\n", result.getRestrictions()));
        record.setPrinciples(String.join("\n", result.getPrinciples()));
        record.setWeeklyPlan(buildWeeklyPlanText(result.getWeeklyPlan()));
        recordMapper.insert(record);
        if (record.getId() != null) {
            for (MealDay mealDay : result.getWeeklyPlan()) {
                mealPlanDayMapper.insert(new MealPlanDayRecord(record.getId(), mealDay));
            }
        }
    }

    private String buildIndicatorText(DietRecommendationRequest request) {
        StringJoiner joiner = new StringJoiner("; ");
        addIfPresent(joiner, "空腹血糖", request.getFastingGlucose(), "mmol/L");
        addIfPresent(joiner, "糖化血红蛋白", request.getHba1c(), "%");
        if (request.getSystolicPressure() != null || request.getDiastolicPressure() != null) {
            joiner.add("血压=" + valueOrBlank(request.getSystolicPressure()) + "/" + valueOrBlank(request.getDiastolicPressure()) + "mmHg");
        }
        addIfPresent(joiner, "总胆固醇", request.getTotalCholesterol(), "mmol/L");
        addIfPresent(joiner, "甘油三酯", request.getTriglyceride(), "mmol/L");
        addIfPresent(joiner, "尿酸", request.getUricAcid(), "umol/L");
        addIfPresent(joiner, "身高", request.getHeightCm(), "cm");
        addIfPresent(joiner, "体重", request.getWeightKg(), "kg");
        return joiner.toString();
    }

    private void addIfPresent(StringJoiner joiner, String label, Object value, String unit) {
        if (value != null) {
            joiner.add(label + "=" + value + unit);
        }
    }

    private String valueOrBlank(Object value) {
        return value == null ? "" : value.toString();
    }

    public void deleteRecord(Long id, Long userId) {
        RecommendationRecord record = recordMapper.findByIdAndUserId(id, userId);
        if (record == null) {
            throw new IllegalArgumentException("推荐记录不存在");
        }
        mealPlanDayMapper.deleteByRecommendationId(id);
        recordMapper.delete(id, userId);
    }

    public RecommendationRecord findLatestRecord(Long userId) {
        return recordMapper.findLatestByUserId(userId);
    }

    private String buildWeeklyPlanText(List<MealDay> weeklyPlan) {
        StringJoiner joiner = new StringJoiner("\n");
        for (MealDay day : weeklyPlan) {
            joiner.add(day.day() + " 早餐:" + day.breakfast() + " 午餐:" + day.lunch()
                    + " 晚餐:" + day.dinner() + " 加餐:" + day.snack());
        }
        return joiner.toString();
    }
}
