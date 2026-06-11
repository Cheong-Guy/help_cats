CREATE DATABASE IF NOT EXISTS cat_care
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE cat_care;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS system_config;
DROP TABLE IF EXISTS adoption_review;
DROP TABLE IF EXISTS adoption_application;
DROP TABLE IF EXISTS adoption_post;
DROP TABLE IF EXISTS rescue_expense;
DROP TABLE IF EXISTS rescue_medical_record;
DROP TABLE IF EXISTS inventory_flow;
DROP TABLE IF EXISTS inventory_item;
DROP TABLE IF EXISTS feeding_record;
DROP TABLE IF EXISTS feeding_task;
DROP TABLE IF EXISTS feeding_point;
DROP TABLE IF EXISTS cat_health_event;
DROP TABLE IF EXISTS sys_role_permission;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_permission;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS likes;
DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS announcements;
DROP TABLE IF EXISTS rescue_tasks;
DROP TABLE IF EXISTS donations;
DROP TABLE IF EXISTS rescue_records;
DROP TABLE IF EXISTS cat_reports;
DROP TABLE IF EXISTS cat_photos;
DROP TABLE IF EXISTS cats;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    student_id VARCHAR(20) UNIQUE,
    name VARCHAR(50) NOT NULL,
    department VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    avatar VARCHAR(255),
    willing_to_help BOOLEAN DEFAULT FALSE,
    role ENUM('ADMIN', 'VOLUNTEER', 'TEACHER_STUDENT', 'ADOPTER') DEFAULT 'TEACHER_STUDENT',
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE cats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    status ENUM('NORMAL', 'RESCUED', 'ADOPTED') DEFAULT 'NORMAL',
    gender ENUM('MALE', 'FEMALE') NOT NULL,
    age VARCHAR(20),
    color VARCHAR(50),
    breed VARCHAR(50),
    description TEXT,
    location VARCHAR(100) NOT NULL,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    is_neutered BOOLEAN DEFAULT FALSE,
    is_healthy BOOLEAN DEFAULT TRUE,
    is_friendly BOOLEAN DEFAULT TRUE,
    photo_url VARCHAR(255),
    reporter_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (reporter_id) REFERENCES users(id)
);

CREATE TABLE cat_photos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cat_id BIGINT NOT NULL,
    photo_url VARCHAR(255) NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cat_id) REFERENCES cats(id)
);

CREATE TABLE cat_reports (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cat_id BIGINT NOT NULL UNIQUE,
    reporter_id BIGINT NOT NULL,
    status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    rejection_reason VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP NULL,
    reviewer_id BIGINT,
    FOREIGN KEY (cat_id) REFERENCES cats(id),
    FOREIGN KEY (reporter_id) REFERENCES users(id),
    FOREIGN KEY (reviewer_id) REFERENCES users(id)
);

CREATE TABLE rescue_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cat_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    type ENUM('FEEDING', 'MEDICAL', 'OTHER') NOT NULL,
    description TEXT,
    photos JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cat_id) REFERENCES cats(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE donations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    donor_name VARCHAR(50) NOT NULL,
    donor_phone VARCHAR(20) NOT NULL,
    item_type VARCHAR(50) NOT NULL,
    quantity INT NOT NULL,
    unit VARCHAR(20),
    status ENUM('DONATED', 'PENDING', 'DELIVERED') DEFAULT 'DONATED',
    delivery_location VARCHAR(100),
    note TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE rescue_tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    cat_id BIGINT,
    assigned_to BIGINT,
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    task_type ENUM('VET_VISIT', 'NEUTERING', 'FOOD_DELIVERY', 'OTHER'),
    deadline TIMESTAMP,
    completed_at TIMESTAMP NULL,
    proof_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (cat_id) REFERENCES cats(id),
    FOREIGN KEY (assigned_to) REFERENCES users(id)
);

CREATE TABLE announcements (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    author_id BIGINT,
    pinned BOOLEAN DEFAULT FALSE,
    views INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (author_id) REFERENCES users(id)
);

CREATE TABLE comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cat_id BIGINT,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    parent_id BIGINT,
    likes INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (cat_id) REFERENCES cats(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (parent_id) REFERENCES comments(id)
);

CREATE TABLE likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    comment_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (comment_id) REFERENCES comments(id),
    UNIQUE KEY uk_user_comment (user_id, comment_id)
);

CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE sys_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (role_id) REFERENCES sys_role(id)
);

CREATE TABLE sys_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES sys_role(id),
    FOREIGN KEY (permission_id) REFERENCES sys_permission(id)
);

CREATE TABLE cat_health_event (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cat_id BIGINT NOT NULL,
    event_type ENUM('VACCINE', 'NEUTER', 'VISIT', 'MEDICAL_RECORD') NOT NULL,
    event_time TIMESTAMP NOT NULL,
    content TEXT,
    operator_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (cat_id) REFERENCES cats(id),
    FOREIGN KEY (operator_id) REFERENCES users(id)
);

CREATE TABLE feeding_point (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    location VARCHAR(150) NOT NULL,
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    description TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE feeding_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    point_id BIGINT NOT NULL,
    title VARCHAR(120) NOT NULL,
    description TEXT,
    task_date DATE NOT NULL,
    status ENUM('PENDING', 'CLAIMED', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    claimer_id BIGINT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (point_id) REFERENCES feeding_point(id),
    FOREIGN KEY (claimer_id) REFERENCES users(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE feeding_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT NOT NULL,
    cat_id BIGINT,
    operator_id BIGINT NOT NULL,
    food_type VARCHAR(100),
    quantity DECIMAL(10,2),
    note TEXT,
    photos JSON,
    record_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (task_id) REFERENCES feeding_task(id),
    FOREIGN KEY (cat_id) REFERENCES cats(id),
    FOREIGN KEY (operator_id) REFERENCES users(id)
);

CREATE TABLE inventory_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    unit VARCHAR(20),
    quantity DECIMAL(10,2) DEFAULT 0,
    warning_line DECIMAL(10,2) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE inventory_flow (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    item_id BIGINT NOT NULL,
    flow_type ENUM('IN', 'OUT', 'ADJUST') NOT NULL,
    change_amount DECIMAL(10,2) NOT NULL,
    before_amount DECIMAL(10,2),
    after_amount DECIMAL(10,2),
    reason VARCHAR(200),
    operator_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (item_id) REFERENCES inventory_item(id),
    FOREIGN KEY (operator_id) REFERENCES users(id)
);

CREATE TABLE rescue_medical_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT,
    cat_id BIGINT NOT NULL,
    vet_hospital VARCHAR(100),
    diagnosis TEXT,
    treatment TEXT,
    record_time TIMESTAMP,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (task_id) REFERENCES rescue_tasks(id),
    FOREIGN KEY (cat_id) REFERENCES cats(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE rescue_expense (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT,
    cat_id BIGINT,
    expense_type VARCHAR(50),
    amount DECIMAL(10,2) NOT NULL,
    pay_time TIMESTAMP,
    note TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (task_id) REFERENCES rescue_tasks(id),
    FOREIGN KEY (cat_id) REFERENCES cats(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE adoption_post (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cat_id BIGINT NOT NULL,
    title VARCHAR(120) NOT NULL,
    content TEXT NOT NULL,
    status ENUM('PUBLISHED', 'CLOSED') DEFAULT 'PUBLISHED',
    publisher_id BIGINT NOT NULL,
    publish_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (cat_id) REFERENCES cats(id),
    FOREIGN KEY (publisher_id) REFERENCES users(id)
);

CREATE TABLE adoption_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    post_id BIGINT NOT NULL,
    applicant_id BIGINT NOT NULL,
    reason TEXT,
    status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (post_id) REFERENCES adoption_post(id),
    FOREIGN KEY (applicant_id) REFERENCES users(id)
);

CREATE TABLE adoption_review (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    reviewer_id BIGINT NOT NULL,
    decision ENUM('APPROVED', 'REJECTED') NOT NULL,
    comment VARCHAR(255),
    review_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (application_id) REFERENCES adoption_application(id),
    FOREIGN KEY (reviewer_id) REFERENCES users(id)
);

CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    module VARCHAR(50),
    operation VARCHAR(50),
    detail TEXT,
    ip VARCHAR(64),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value VARCHAR(500),
    description VARCHAR(255),
    updated_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (updated_by) REFERENCES users(id)
);

INSERT INTO sys_role (code, name) VALUES
('ADMIN', 'Administrator'),
('VOLUNTEER', 'Volunteer'),
('TEACHER_STUDENT', 'Teacher or Student'),
('ADOPTER', 'Adopter');

CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_student_id ON users(student_id);
CREATE INDEX idx_cats_status ON cats(status);
CREATE INDEX idx_cats_location ON cats(location);
CREATE INDEX idx_cat_reports_status ON cat_reports(status);
CREATE INDEX idx_rescue_records_cat_id ON rescue_records(cat_id);
CREATE INDEX idx_rescue_records_user_id ON rescue_records(user_id);
CREATE INDEX idx_donations_status ON donations(status);
CREATE INDEX idx_rescue_tasks_status ON rescue_tasks(status);
CREATE INDEX idx_announcements_pinned ON announcements(pinned);
CREATE INDEX idx_comments_cat_id ON comments(cat_id);
CREATE INDEX idx_comments_user_id ON comments(user_id);
CREATE INDEX idx_feeding_task_date ON feeding_task(task_date);
CREATE INDEX idx_adoption_application_status ON adoption_application(status);
CREATE INDEX idx_operation_log_module ON operation_log(module);
CREATE INDEX idx_system_config_key ON system_config(config_key);
