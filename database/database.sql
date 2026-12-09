CREATE DATABASE IF NOT EXISTS educampus;

USE educampus;

CREATE TABLE IF NOT EXISTS grades (
    student_id VARCHAR(20) NOT NULL,
    course_code VARCHAR(20) NOT NULL,
    grade DECIMAL(5,2),
    remarks TEXT,
    PRIMARY KEY (student_id, course_code)
);
