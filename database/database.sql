CREATE DATABASE IF NOT EXISTS educampus;

USE educampus;

-- Users table for secure authentication
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(60) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'student'
);

-- Forum posts
CREATE TABLE IF NOT EXISTS posts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    author VARCHAR(50) NOT NULL,
    content VARCHAR(500) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Student grades
CREATE TABLE IF NOT EXISTS grades (
    student_id VARCHAR(20) NOT NULL,
    course_code VARCHAR(20) NOT NULL,
    grade DECIMAL(5,2),
    remarks TEXT,
    PRIMARY KEY (student_id, course_code)
);

-- Sample grade record
INSERT INTO grades (student_id, course_code, grade, remarks)
VALUES ('S001', 'TTTN3133', 75.00, 'Initial grade')
ON DUPLICATE KEY UPDATE
    grade = 75.00,
    remarks = 'Initial grade';
