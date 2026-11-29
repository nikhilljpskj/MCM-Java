-- ==============================================================================
-- Flyway Database Migration: V1__init_schema.sql
-- Database: Oracle Database (Compatible with ANSI SQL & H2 Oracle Mode)
-- ==============================================================================

-- 1. USERS TABLE
CREATE TABLE users (
    id NUMBER(19) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR2(50) NOT NULL UNIQUE,
    password_hash VARCHAR2(255) NOT NULL,
    email VARCHAR2(100) NOT NULL UNIQUE,
    full_name VARCHAR2(100) NOT NULL,
    enabled NUMBER(1) DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- 2. ROLES TABLE
CREATE TABLE roles (
    id NUMBER(19) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR2(50) NOT NULL UNIQUE,
    description VARCHAR2(255)
);

-- 3. USER_ROLES JOIN TABLE
CREATE TABLE user_roles (
    user_id NUMBER(19) NOT NULL,
    role_id NUMBER(19) NOT NULL,
    CONSTRAINT pk_user_roles PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- 4. SMTP_CONFIGURATIONS TABLE
CREATE TABLE smtp_configurations (
    id NUMBER(19) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR2(100) NOT NULL UNIQUE,
    host VARCHAR2(100) NOT NULL,
    port NUMBER(5) NOT NULL,
    username VARCHAR2(100) NOT NULL,
    encrypted_password VARCHAR2(255) NOT NULL,
    from_email VARCHAR2(100) NOT NULL,
    from_name VARCHAR2(100) NOT NULL,
    tls_enabled NUMBER(1) DEFAULT 1 NOT NULL,
    is_default NUMBER(1) DEFAULT 0 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- 5. CAMPAIGNS TABLE
CREATE TABLE campaigns (
    id NUMBER(19) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id NUMBER(19),
    smtp_config_id NUMBER(19),
    name VARCHAR2(150) NOT NULL,
    subject VARCHAR2(255) NOT NULL,
    body_html CLOB,
    status VARCHAR2(30) DEFAULT 'DRAFT' NOT NULL,
    batch_size NUMBER(5) DEFAULT 50 NOT NULL,
    pause_duration_seconds NUMBER(5) DEFAULT 5 NOT NULL,
    scheduled_at TIMESTAMP,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_camp_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_camp_smtp FOREIGN KEY (smtp_config_id) REFERENCES smtp_configurations(id) ON DELETE SET NULL
);

-- 6. RECIPIENTS TABLE
CREATE TABLE recipients (
    id NUMBER(19) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    campaign_id NUMBER(19) NOT NULL,
    email VARCHAR2(255) NOT NULL,
    name VARCHAR2(150),
    status VARCHAR2(30) DEFAULT 'PENDING' NOT NULL,
    attempts NUMBER(3) DEFAULT 0 NOT NULL,
    sent_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_rec_campaign FOREIGN KEY (campaign_id) REFERENCES campaigns(id) ON DELETE CASCADE,
    CONSTRAINT uq_camp_email UNIQUE (campaign_id, email)
);

-- 7. EMAIL_LOGS TABLE
CREATE TABLE email_logs (
    id NUMBER(19) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recipient_id NUMBER(19) NOT NULL,
    campaign_id NUMBER(19) NOT NULL,
    smtp_response_code NUMBER(5),
    status VARCHAR2(30) NOT NULL,
    error_message VARCHAR2(1000),
    attempted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_log_rec FOREIGN KEY (recipient_id) REFERENCES recipients(id) ON DELETE CASCADE,
    CONSTRAINT fk_log_camp FOREIGN KEY (campaign_id) REFERENCES campaigns(id) ON DELETE CASCADE
);

-- 8. ATTACHMENTS TABLE
CREATE TABLE attachments (
    id NUMBER(19) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    campaign_id NUMBER(19) NOT NULL,
    file_name VARCHAR2(255) NOT NULL,
    file_type VARCHAR2(100) NOT NULL,
    file_size NUMBER(12) NOT NULL,
    storage_path VARCHAR2(500) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_att_campaign FOREIGN KEY (campaign_id) REFERENCES campaigns(id) ON DELETE CASCADE
);

-- 9. CAMPAIGN_EXECUTIONS TABLE
CREATE TABLE campaign_executions (
    id NUMBER(19) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    campaign_id NUMBER(19) NOT NULL,
    status VARCHAR2(30) NOT NULL,
    total_recipients NUMBER(9) DEFAULT 0 NOT NULL,
    processed_count NUMBER(9) DEFAULT 0 NOT NULL,
    success_count NUMBER(9) DEFAULT 0 NOT NULL,
    failure_count NUMBER(9) DEFAULT 0 NOT NULL,
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    ended_at TIMESTAMP,
    CONSTRAINT fk_exec_campaign FOREIGN KEY (campaign_id) REFERENCES campaigns(id) ON DELETE CASCADE
);

-- 10. AUDIT_LOGS TABLE
CREATE TABLE audit_logs (
    id NUMBER(19) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id NUMBER(19),
    action VARCHAR2(100) NOT NULL,
    entity_name VARCHAR2(50) NOT NULL,
    entity_id NUMBER(19),
    details VARCHAR2(2000),
    ip_address VARCHAR2(45),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- SEED INITIAL SYSTEM ROLES AND ADMIN USER
INSERT INTO roles (name, description) VALUES ('ROLE_ADMIN', 'Full system administrative access');
INSERT INTO roles (name, description) VALUES ('ROLE_OPERATOR', 'Campaign creation and dispatch access');

-- Default admin user (password is "Admin@123" encrypted with BCrypt)
INSERT INTO users (username, password_hash, email, full_name, enabled)
VALUES ('admin', '$2a$10$wNnQ0V1WvO33U84wJ610f.pS12K31s49h9P5cWwG86h11gV7zG.fK', 'admin@mcm.local', 'System Administrator', 1);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN';
