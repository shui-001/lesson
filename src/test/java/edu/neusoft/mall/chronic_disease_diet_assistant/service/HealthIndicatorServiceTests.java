package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.HealthIndicatorRecordMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthIndicatorRecord;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HealthIndicatorServiceTests {

    private final HealthIndicatorService service = new HealthIndicatorService(dummyMapper());

    @Test
    void countsAbnormalIndicatorsAndBuildsWarnings() {
        HealthIndicatorRecord record = new HealthIndicatorRecord();
        record.setFastingGlucose(8.0);
        record.setSystolicPressure(150);
        record.setDiastolicPressure(95);
        record.setTriglyceride(2.0);
        record.setUricAcid(460.0);

        assertThat(service.abnormalCount(record)).isEqualTo(4);
        assertThat(service.warnings(record)).anyMatch(item -> item.contains("空腹血糖偏高"));
        assertThat(service.warnings(record)).anyMatch(item -> item.contains("尿酸偏高"));
    }

    @Test
    void rejectsUnrealisticValuesBeforeDatabaseInsert() {
        HealthIndicatorRecord record = new HealthIndicatorRecord();
        record.setTotalCholesterol(11111.0);

        assertThatThrownBy(() -> service.save(record, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("总胆固醇");
    }

    private HealthIndicatorRecordMapper dummyMapper() {
        return new HealthIndicatorRecordMapper() {
            @Override
            public void insert(HealthIndicatorRecord record) {
            }

            @Override
            public List<HealthIndicatorRecord> findByUserId(Long userId) {
                return List.of();
            }

            @Override
            public List<HealthIndicatorRecord> findAll() {
                return List.of();
            }

            @Override
            public int countAll() {
                return 0;
            }

            @Override
            public HealthIndicatorRecord findLatestByUserId(Long userId) {
                return null;
            }

            @Override
            public int delete(Long id, Long userId) {
                return 0;
            }
        };
    }
}
