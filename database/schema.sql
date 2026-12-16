-- SkillBridge MySQL Reference Schema
-- Note: Spring Boot JPA (hibernate.ddl-auto=update) automatically creates/updates these tables.
-- Run this script manually only if you want to inspect or pre-create the schema in MySQL.

CREATE DATABASE IF NOT EXISTS skillbridge CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE skillbridge;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(180) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'STUDENT',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS career_roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(80) NOT NULL,
    short_description VARCHAR(300) NOT NULL,
    overview VARCHAR(1000),
    demand_tag VARCHAR(60),
    CONSTRAINT uk_career_roles_name UNIQUE (name),
    CONSTRAINT uk_career_roles_slug UNIQUE (slug)
);

CREATE TABLE IF NOT EXISTS skills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(60) NOT NULL,
    description VARCHAR(400),
    CONSTRAINT uk_skills_name UNIQUE (name)
);

CREATE TABLE IF NOT EXISTS role_skill_requirements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    career_role_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    required_level VARCHAR(20) NOT NULL,
    importance_order INT NOT NULL DEFAULT 1,
    rationale VARCHAR(300),
    CONSTRAINT uk_role_skill UNIQUE (career_role_id, skill_id),
    CONSTRAINT fk_req_role FOREIGN KEY (career_role_id) REFERENCES career_roles(id) ON DELETE CASCADE,
    CONSTRAINT fk_req_skill FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS student_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    college VARCHAR(160),
    degree VARCHAR(120),
    year_of_study VARCHAR(40),
    technical_interests VARCHAR(500),
    target_career_role_id BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_profile_user UNIQUE (user_id),
    CONSTRAINT fk_profile_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_profile_role FOREIGN KEY (target_career_role_id) REFERENCES career_roles(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS student_skills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    level VARCHAR(20) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_student_skill UNIQUE (user_id, skill_id),
    CONSTRAINT fk_student_skill_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_student_skill_skill FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS learning_steps (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    skill_id BIGINT NOT NULL,
    target_level VARCHAR(20) NOT NULL,
    step_order INT NOT NULL,
    title VARCHAR(160) NOT NULL,
    resource_type VARCHAR(40) NOT NULL,
    provider VARCHAR(80) NOT NULL,
    resource_url VARCHAR(400) NOT NULL,
    estimated_hours INT NOT NULL,
    description VARCHAR(500) NOT NULL,
    CONSTRAINT fk_step_skill FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS student_roadmap_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    learning_step_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',
    notes VARCHAR(400),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_student_learning_step UNIQUE (user_id, learning_step_id),
    CONSTRAINT fk_progress_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_progress_step FOREIGN KEY (learning_step_id) REFERENCES learning_steps(id) ON DELETE CASCADE
);
