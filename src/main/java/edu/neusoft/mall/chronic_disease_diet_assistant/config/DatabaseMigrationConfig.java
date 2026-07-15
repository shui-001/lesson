package edu.neusoft.mall.chronic_disease_diet_assistant.config;

import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseMigrationConfig {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseMigrationConfig(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void migrate() {
        createMembershipRequestsTable();
        createAiProviderConfigsTable();
        createHealthAiChatMessagesTable();
        addMemberColumn();
    }

    private void createAiProviderConfigsTable() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS ai_provider_configs (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    provider_name VARCHAR(40) NOT NULL,
                    api_key_encrypted TEXT NOT NULL,
                    base_url VARCHAR(255) NOT NULL,
                    model_name VARCHAR(100) NOT NULL,
                    timeout_seconds INT NOT NULL,
                    updated_by BIGINT NOT NULL,
                    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    CONSTRAINT fk_ai_provider_config_admin FOREIGN KEY (updated_by) REFERENCES user_accounts(id)
                )
                """);
    }

    private void createHealthAiChatMessagesTable() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS health_ai_chat_messages (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    user_id BIGINT NOT NULL,
                    role VARCHAR(20) NOT NULL,
                    content TEXT NOT NULL,
                    source VARCHAR(20) NOT NULL,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    INDEX idx_health_ai_chat_user_created (user_id, id),
                    CONSTRAINT fk_health_ai_chat_user FOREIGN KEY (user_id) REFERENCES user_accounts(id)
                )
                """);
    }

    private void createMembershipRequestsTable() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS membership_requests (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    user_id BIGINT NOT NULL,
                    status VARCHAR(20) NOT NULL,
                    paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    approved_by BIGINT,
                    approved_at TIMESTAMP NULL,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    INDEX idx_membership_requests_status (status),
                    CONSTRAINT fk_membership_request_user FOREIGN KEY (user_id) REFERENCES user_accounts(id),
                    CONSTRAINT fk_membership_request_admin FOREIGN KEY (approved_by) REFERENCES user_accounts(id)
                )
                """);
    }

    private void addMemberColumn() {
        try {
            jdbcTemplate.execute("ALTER TABLE user_accounts ADD COLUMN is_member BOOLEAN NOT NULL DEFAULT FALSE");
        } catch (RuntimeException ignored) {
            // Column already exists on initialized databases.
        }
    }
}
