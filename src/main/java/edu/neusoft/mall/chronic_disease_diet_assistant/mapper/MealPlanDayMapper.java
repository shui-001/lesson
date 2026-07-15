package edu.neusoft.mall.chronic_disease_diet_assistant.mapper;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.MealPlanDayRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MealPlanDayMapper {

    @Insert("""
            INSERT INTO meal_plan_days
            (recommendation_id, day_name, breakfast, lunch, dinner, snack)
            VALUES
            (#{recommendationId}, #{dayName}, #{breakfast}, #{lunch}, #{dinner}, #{snack})
            """)
    void insert(MealPlanDayRecord record);

    @Select("""
            SELECT id, recommendation_id, day_name, breakfast, lunch, dinner, snack
            FROM meal_plan_days
            WHERE recommendation_id = #{recommendationId}
            ORDER BY id
            """)
    List<MealPlanDayRecord> findByRecommendationId(@Param("recommendationId") Long recommendationId);

    @Delete("DELETE FROM meal_plan_days WHERE recommendation_id = #{recommendationId}")
    void deleteByRecommendationId(@Param("recommendationId") Long recommendationId);
}
