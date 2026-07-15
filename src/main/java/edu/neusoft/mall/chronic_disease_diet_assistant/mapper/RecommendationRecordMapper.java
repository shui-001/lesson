package edu.neusoft.mall.chronic_disease_diet_assistant.mapper;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.RecommendationRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RecommendationRecordMapper {

    @Insert("""
            INSERT INTO recommendation_records
            (user_id, profile_id, patient_name, diseases, indicators, restrictions, principles, weekly_plan)
            VALUES
            (#{userId}, #{profileId}, #{patientName}, #{diseases}, #{indicators}, #{restrictions}, #{principles}, #{weeklyPlan})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(RecommendationRecord record);

    @Select("""
            SELECT id, user_id, profile_id, patient_name, diseases, indicators, restrictions, principles, weekly_plan, created_at
            FROM recommendation_records
            WHERE user_id = #{userId}
            ORDER BY created_at DESC
            """)
    List<RecommendationRecord> findByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT r.id, r.user_id, r.profile_id, r.patient_name, r.diseases, r.indicators, r.restrictions,
                   r.principles, r.weekly_plan, r.created_at, u.username AS owner_username
            FROM recommendation_records r
            JOIN user_accounts u ON u.id = r.user_id
            ORDER BY r.created_at DESC
            """)
    List<RecommendationRecord> findAll();

    @Select("SELECT COUNT(*) FROM recommendation_records")
    int countAll();

    @Select("""
            SELECT id, user_id, profile_id, patient_name, diseases, indicators, restrictions, principles, weekly_plan, created_at
            FROM recommendation_records
            WHERE id = #{id} AND user_id = #{userId}
            """)
    RecommendationRecord findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Delete("DELETE FROM recommendation_records WHERE id = #{id} AND user_id = #{userId}")
    int delete(@Param("id") Long id, @Param("userId") Long userId);

    @Select("""
            SELECT id, user_id, profile_id, patient_name, diseases, indicators, restrictions, principles, weekly_plan, created_at
            FROM recommendation_records
            WHERE user_id = #{userId}
            ORDER BY created_at DESC
            LIMIT 1
            """)
    RecommendationRecord findLatestByUserId(@Param("userId") Long userId);
}
