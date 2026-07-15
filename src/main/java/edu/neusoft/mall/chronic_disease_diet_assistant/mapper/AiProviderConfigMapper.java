package edu.neusoft.mall.chronic_disease_diet_assistant.mapper;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.AiProviderConfig;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface AiProviderConfigMapper {
    @Select("SELECT id, provider_name, api_key_encrypted, base_url, model_name, timeout_seconds, updated_by, updated_at FROM ai_provider_configs ORDER BY id DESC LIMIT 1")
    AiProviderConfig findLatest();

    @Insert("INSERT INTO ai_provider_configs (provider_name, api_key_encrypted, base_url, model_name, timeout_seconds, updated_by) VALUES (#{providerName}, #{apiKeyEncrypted}, #{baseUrl}, #{modelName}, #{timeoutSeconds}, #{updatedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(AiProviderConfig config);

    @Update("UPDATE ai_provider_configs SET provider_name=#{providerName}, api_key_encrypted=#{apiKeyEncrypted}, base_url=#{baseUrl}, model_name=#{modelName}, timeout_seconds=#{timeoutSeconds}, updated_by=#{updatedBy}, updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    void update(AiProviderConfig config);
}
