package edu.neusoft.mall.chronic_disease_diet_assistant.mapper;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthIndicatorRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HealthIndicatorRecordMapper {

    @Insert("""
            INSERT INTO health_indicator_records
            (user_id, record_date, fasting_glucose, hba1c, systolic_pressure, diastolic_pressure,
             total_cholesterol, triglyceride, uric_acid, height_cm, weight_kg, note)
            VALUES
            (#{userId}, #{recordDate}, #{fastingGlucose}, #{hba1c}, #{systolicPressure}, #{diastolicPressure},
             #{totalCholesterol}, #{triglyceride}, #{uricAcid}, #{heightCm}, #{weightKg}, #{note})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(HealthIndicatorRecord record);

    @Select("""
            SELECT id, user_id, record_date, fasting_glucose, hba1c, systolic_pressure, diastolic_pressure,
                   total_cholesterol, triglyceride, uric_acid, height_cm, weight_kg, note, created_at
            FROM health_indicator_records
            WHERE user_id = #{userId}
            ORDER BY record_date DESC, id DESC
            """)
    List<HealthIndicatorRecord> findByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT r.id, r.user_id, r.record_date, r.fasting_glucose, r.hba1c, r.systolic_pressure, r.diastolic_pressure,
                   r.total_cholesterol, r.triglyceride, r.uric_acid, r.height_cm, r.weight_kg, r.note, r.created_at,
                   u.username AS owner_username
            FROM health_indicator_records r
            JOIN user_accounts u ON u.id = r.user_id
            ORDER BY r.record_date DESC, r.id DESC
            """)
    List<HealthIndicatorRecord> findAll();

    @Select("SELECT COUNT(*) FROM health_indicator_records")
    int countAll();

    @Select("""
            SELECT id, user_id, record_date, fasting_glucose, hba1c, systolic_pressure, diastolic_pressure,
                   total_cholesterol, triglyceride, uric_acid, height_cm, weight_kg, note, created_at
            FROM health_indicator_records
            WHERE user_id = #{userId}
            ORDER BY record_date DESC, id DESC
            LIMIT 1
            """)
    HealthIndicatorRecord findLatestByUserId(@Param("userId") Long userId);

    @Delete("DELETE FROM health_indicator_records WHERE id = #{id} AND user_id = #{userId}")
    int delete(@Param("id") Long id, @Param("userId") Long userId);
}
