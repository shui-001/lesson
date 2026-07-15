package edu.neusoft.mall.chronic_disease_diet_assistant.mapper;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.FoodItem;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface FoodItemMapper {

    @Insert("""
            INSERT INTO food_items
            (name, category, suitable_diseases, forbidden_diseases, nutrition_tags, suggestion)
            VALUES
            (#{name}, #{category}, #{suitableDiseases}, #{forbiddenDiseases}, #{nutritionTags}, #{suggestion})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(FoodItem foodItem);

    @Update("""
            UPDATE food_items
            SET name = #{name}, category = #{category}, suitable_diseases = #{suitableDiseases},
                forbidden_diseases = #{forbiddenDiseases}, nutrition_tags = #{nutritionTags}, suggestion = #{suggestion}
            WHERE id = #{id}
            """)
    void update(FoodItem foodItem);

    @Delete("DELETE FROM food_items WHERE id = #{id}")
    void delete(@Param("id") Long id);

    @Select("""
            SELECT id, name, category, suitable_diseases, forbidden_diseases, nutrition_tags, suggestion
            FROM food_items
            WHERE id = #{id}
            """)
    FoodItem findById(@Param("id") Long id);

    @Select("""
            <script>
            SELECT id, name, category, suitable_diseases, forbidden_diseases, nutrition_tags, suggestion
            FROM food_items
            <where>
                <if test="keyword != null and keyword != ''">
                    (name LIKE CONCAT('%', #{keyword}, '%')
                     OR category LIKE CONCAT('%', #{keyword}, '%')
                     OR nutrition_tags LIKE CONCAT('%', #{keyword}, '%'))
                </if>
                <if test="category != null and category != ''">
                    AND category = #{category}
                </if>
                <if test="suitableDisease != null and suitableDisease != ''">
                    AND suitable_diseases LIKE CONCAT('%', #{suitableDisease}, '%')
                </if>
            </where>
            ORDER BY id DESC
            LIMIT #{size} OFFSET #{offset}
            </script>
            """)
    List<FoodItem> search(@Param("keyword") String keyword,
                          @Param("category") String category,
                          @Param("suitableDisease") String suitableDisease,
                          @Param("offset") int offset,
                          @Param("size") int size);

    @Select("""
            <script>
            SELECT COUNT(*)
            FROM food_items
            <where>
                <if test="keyword != null and keyword != ''">
                    (name LIKE CONCAT('%', #{keyword}, '%')
                     OR category LIKE CONCAT('%', #{keyword}, '%')
                     OR nutrition_tags LIKE CONCAT('%', #{keyword}, '%'))
                </if>
                <if test="category != null and category != ''">
                    AND category = #{category}
                </if>
                <if test="suitableDisease != null and suitableDisease != ''">
                    AND suitable_diseases LIKE CONCAT('%', #{suitableDisease}, '%')
                </if>
            </where>
            </script>
            """)
    long count(@Param("keyword") String keyword,
               @Param("category") String category,
               @Param("suitableDisease") String suitableDisease);

    @Select("SELECT DISTINCT category FROM food_items WHERE category IS NOT NULL AND category != '' ORDER BY category")
    List<String> findAllCategories();
}
