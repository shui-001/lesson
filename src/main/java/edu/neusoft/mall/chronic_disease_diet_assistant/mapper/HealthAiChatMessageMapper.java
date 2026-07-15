package edu.neusoft.mall.chronic_disease_diet_assistant.mapper;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthAiChatMessage;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HealthAiChatMessageMapper {

    @Insert("INSERT INTO health_ai_chat_messages (user_id, role, content, source) VALUES (#{userId}, #{role}, #{content}, #{source})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(HealthAiChatMessage message);

    @Select("SELECT id, user_id, role, content, source, created_at FROM (SELECT id, user_id, role, content, source, created_at FROM health_ai_chat_messages WHERE user_id = #{userId} ORDER BY id DESC LIMIT 20) recent_messages ORDER BY id")
    List<HealthAiChatMessage> findRecentByUserId(@Param("userId") Long userId);

    @Delete("DELETE FROM health_ai_chat_messages WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
