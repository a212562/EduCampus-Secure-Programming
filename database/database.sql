CREATE DATABASE IF NOT EXISTS educampus;

USE educampus;

CREATE TABLE IF NOT EXISTS grades (
    student_id VARCHAR(20) NOT NULL,
    course_code VARCHAR(20) NOT NULL,
    grade DECIMAL(5,2),
    remarks TEXT,
    PRIMARY KEY (student_id, course_code)
);

INSERT INTO grades (student_id, course_code, grade, remarks)
VALUES ('S001', 'TTTN3133', 75.00, 'Initial grade')
ON DUPLICATE KEY UPDATE
    grade = 75.00,
    remarks = 'Initial grade';
