CREATE DATABASE IF NOT EXISTS chronic_disease_diet_assistant
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE chronic_disease_diet_assistant;

DROP TABLE IF EXISTS meal_plan_days;
DROP TABLE IF EXISTS recommendation_records;
DROP TABLE IF EXISTS membership_requests;
DROP TABLE IF EXISTS food_items;
DROP TABLE IF EXISTS health_profiles;
DROP TABLE IF EXISTS operation_logs;
DROP TABLE IF EXISTS user_accounts;

CREATE TABLE user_accounts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(120) NOT NULL,
    real_name VARCHAR(80),
    phone VARCHAR(30),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    is_member BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE operation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    operator_id BIGINT,
    operator_username VARCHAR(50),
    operator_role VARCHAR(20),
    action VARCHAR(80) NOT NULL,
    target_type VARCHAR(80),
    target_id BIGINT,
    detail TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_operation_logs_user FOREIGN KEY (operator_id) REFERENCES user_accounts(id)
);

CREATE TABLE health_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    profile_name VARCHAR(80) NOT NULL,
    gender VARCHAR(10),
    age INT,
    height_cm DECIMAL(6, 2),
    weight_kg DECIMAL(6, 2),
    diseases VARCHAR(255),
    note TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_health_profiles_user FOREIGN KEY (user_id) REFERENCES user_accounts(id)
);

CREATE TABLE food_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    category VARCHAR(50),
    suitable_diseases VARCHAR(255),
    forbidden_diseases VARCHAR(255),
    nutrition_tags VARCHAR(255),
    suggestion TEXT
);

CREATE TABLE membership_requests (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approved_by BIGINT,
    approved_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_membership_request_user FOREIGN KEY (user_id) REFERENCES user_accounts(id),
    CONSTRAINT fk_membership_request_admin FOREIGN KEY (approved_by) REFERENCES user_accounts(id)
);

CREATE TABLE recommendation_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    profile_id BIGINT,
    patient_name VARCHAR(80) NOT NULL,
    diseases VARCHAR(255) NOT NULL,
    indicators TEXT,
    restrictions TEXT,
    principles TEXT,
    weekly_plan TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_recommendation_user FOREIGN KEY (user_id) REFERENCES user_accounts(id),
    CONSTRAINT fk_recommendation_profile FOREIGN KEY (profile_id) REFERENCES health_profiles(id)
);

CREATE TABLE meal_plan_days (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    recommendation_id BIGINT NOT NULL,
    day_name VARCHAR(20) NOT NULL,
    breakfast VARCHAR(255),
    lunch VARCHAR(255),
    dinner VARCHAR(255),
    snack VARCHAR(255),
    CONSTRAINT fk_meal_day_recommendation FOREIGN KEY (recommendation_id) REFERENCES recommendation_records(id)
);

INSERT INTO user_accounts (username, password_hash, real_name, phone, role) VALUES
('admin', '$2a$10$JWEn4Q1If88vdtCftYwwh..3g5is7s8q4Oeqlpxes7LziRJnZzfsS', '管理员', '', 'ADMIN'),
('王忻水', '$2a$10$JWEn4Q1If88vdtCftYwwh..3g5is7s8q4Oeqlpxes7LziRJnZzfsS', '王熙', '18041182602', 'USER');

INSERT INTO food_items (name, category, suitable_diseases, forbidden_diseases, nutrition_tags, suggestion) VALUES
('燕麦', '主食', '糖尿病,高血脂', '', '高纤维,低脂', '早餐可搭配低脂奶，控制总量。'),
('西兰花', '蔬菜', '糖尿病,高血压,高血脂', '', '高纤维,低能量', '适合清炒或水煮，少油少盐。'),
('低脂牛奶', '奶类', '糖尿病,高血压,高尿酸', '', '优质蛋白,低脂', '每日适量，有助于补充蛋白质和钙。'),
('动物内脏', '肉类', '', '高血脂,高尿酸/痛风', '高胆固醇,高嘌呤', '高尿酸和高血脂人群应避免。'),
('咸菜', '加工食品', '', '高血压', '高盐', '高血压人群应尽量避免。'),
('豆腐', '豆制品', '糖尿病,高血脂', '痛风急性期慎用', '优质蛋白', '痛风稳定期少量食用。'),
('苹果', '水果', '糖尿病,高血压', '', '膳食纤维', '糖尿病人群建议半个到一个，放在两餐之间。'),
('清蒸鱼', '肉蛋奶', '糖尿病,高血压,高血脂', '痛风急性期慎用', '优质蛋白,低脂', '优先清蒸，避免油炸。'),
('白粥', '主食', '', '糖尿病', '高升糖', '糖尿病人群不建议作为主要早餐。'),
('啤酒', '饮品', '', '高尿酸/痛风,高血脂', '酒精,高嘌呤风险', '痛风和甘油三酯偏高人群应避免。');
