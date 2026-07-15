package edu.neusoft.mall.chronic_disease_diet_assistant.mapper;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthProfile;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface HealthProfileMapper {

    @Insert("""
            INSERT INTO health_profiles
            (user_id, profile_name, gender, age, height_cm, weight_kg, diseases, note)
            VALUES
            (#{userId}, #{profileName}, #{gender}, #{age}, #{heightCm}, #{weightKg}, #{diseases}, #{note})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(HealthProfile profile);

    @Update("""
            UPDATE health_profiles
            SET profile_name = #{profileName}, gender = #{gender}, age = #{age},
                height_cm = #{heightCm}, weight_kg = #{weightKg}, diseases = #{diseases}, note = #{note}
            WHERE id = #{id} AND user_id = #{userId}
            """)
    void update(HealthProfile profile);

    @Delete("DELETE FROM health_profiles WHERE id = #{id} AND user_id = #{userId}")
    void delete(@Param("id") Long id, @Param("userId") Long userId);

    @Select("""
            SELECT id, user_id, profile_name, gender, age, height_cm, weight_kg, diseases, note, created_at
            FROM health_profiles
            WHERE user_id = #{userId}
            ORDER BY created_at DESC
            """)
    List<HealthProfile> findByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT p.id, p.user_id, p.profile_name, p.gender, p.age, p.height_cm, p.weight_kg,
                   p.diseases, p.note, p.created_at, u.username AS owner_username
            FROM health_profiles p
            JOIN user_accounts u ON u.id = p.user_id
            ORDER BY p.created_at DESC
            """)
    List<HealthProfile> findAll();

    @Select("SELECT COUNT(*) FROM health_profiles")
    int countAll();

    @Select("""
            SELECT id, user_id, profile_name, gender, age, height_cm, weight_kg, diseases, note, created_at
            FROM health_profiles
            WHERE id = #{id} AND user_id = #{userId}
            """)
    HealthProfile findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
