package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.HealthIndicatorRecordMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthIndicatorRecord;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class HealthIndicatorService {

    private final HealthIndicatorRecordMapper recordMapper;

    public HealthIndicatorService(HealthIndicatorRecordMapper recordMapper) {
        this.recordMapper = recordMapper;
    }

    public List<HealthIndicatorRecord> list(Long userId) {
        return recordMapper.findByUserId(userId);
    }

    public List<HealthIndicatorRecord> listAll() {
        return recordMapper.findAll();
    }

    public int countAll() {
        return recordMapper.countAll();
    }

    public HealthIndicatorRecord latest(Long userId) {
        return recordMapper.findLatestByUserId(userId);
    }

    public void save(HealthIndicatorRecord record, Long userId) {
        record.setUserId(userId);
        if (record.getRecordDate() == null) {
            record.setRecordDate(LocalDate.now());
        }
        validate(record);
        recordMapper.insert(record);
    }

    private void validate(HealthIndicatorRecord record) {
        validateRange(record.getFastingGlucose(), "空腹血糖", 0.0, 50.0);
        validateRange(record.getHba1c(), "糖化血红蛋白", 0.0, 20.0);
        validateRange(record.getSystolicPressure(), "收缩压", 40, 260);
        validateRange(record.getDiastolicPressure(), "舒张压", 30, 180);
        validateRange(record.getTotalCholesterol(), "总胆固醇", 0.0, 30.0);
        validateRange(record.getTriglyceride(), "甘油三酯", 0.0, 50.0);
        validateRange(record.getUricAcid(), "尿酸", 0.0, 1500.0);
        validateRange(record.getHeightCm(), "身高", 50.0, 250.0);
        validateRange(record.getWeightKg(), "体重", 20.0, 300.0);
    }

    private void validateRange(Double value, String label, double min, double max) {
        if (value != null && (value < min || value > max)) {
            throw new IllegalArgumentException(label + "应在 " + formatNumber(min) + " 到 " + formatNumber(max) + " 之间");
        }
    }

    private void validateRange(Integer value, String label, int min, int max) {
        if (value != null && (value < min || value > max)) {
            throw new IllegalArgumentException(label + "应在 " + min + " 到 " + max + " 之间");
        }
    }

    private String formatNumber(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((int) value);
        }
        return String.valueOf(value);
    }

    public void delete(Long id, Long userId) {
        if (recordMapper.delete(id, userId) == 0) {
            throw new IllegalArgumentException("指标记录不存在");
        }
    }

    public int abnormalCount(HealthIndicatorRecord record) {
        if (record == null) {
            return 0;
        }
        int count = 0;
        if (record.getFastingGlucose() != null && record.getFastingGlucose() >= 7.0) {
            count++;
        }
        if (record.getHba1c() != null && record.getHba1c() >= 6.5) {
            count++;
        }
        if ((record.getSystolicPressure() != null && record.getSystolicPressure() >= 140)
                || (record.getDiastolicPressure() != null && record.getDiastolicPressure() >= 90)) {
            count++;
        }
        if (record.getTotalCholesterol() != null && record.getTotalCholesterol() >= 5.2) {
            count++;
        }
        if (record.getTriglyceride() != null && record.getTriglyceride() >= 1.7) {
            count++;
        }
        if (record.getUricAcid() != null && record.getUricAcid() >= 420) {
            count++;
        }
        return count;
    }

    public List<String> warnings(HealthIndicatorRecord record) {
        List<String> warnings = new ArrayList<>();
        if (record == null) {
            warnings.add("还没有指标记录，建议先录入最近一次检查数据。");
            return warnings;
        }
        if (record.getFastingGlucose() != null && record.getFastingGlucose() >= 7.0) {
            warnings.add("空腹血糖偏高，建议减少精制碳水和含糖饮品。");
        }
        if ((record.getSystolicPressure() != null && record.getSystolicPressure() >= 140)
                || (record.getDiastolicPressure() != null && record.getDiastolicPressure() >= 90)) {
            warnings.add("血压偏高，建议严格控盐并减少加工食品。");
        }
        if (record.getTriglyceride() != null && record.getTriglyceride() >= 1.7) {
            warnings.add("甘油三酯偏高，建议减少甜食、酒精和油炸食品。");
        }
        if (record.getUricAcid() != null && record.getUricAcid() >= 420) {
            warnings.add("尿酸偏高，建议控制高嘌呤食物并增加饮水。");
        }
        if (warnings.isEmpty()) {
            warnings.add("最近一次指标未发现明显异常，请继续保持规律监测。");
        }
        return warnings;
    }
}
