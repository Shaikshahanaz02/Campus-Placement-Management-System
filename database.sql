DROP DATABASE IF EXISTS campus_placement;

CREATE DATABASE campus_placement;

USE campus_placement;
CREATE TABLE students (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL
);
CREATE TABLE student_semester_marks (
    mark_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    semester_no INT NOT NULL,
    percentage DECIMAL(5,2) NOT NULL,

    FOREIGN KEY (student_id)
    REFERENCES students(student_id),

    UNIQUE (student_id, semester_no),

    CHECK (semester_no BETWEEN 1 AND 6),
    CHECK (percentage BETWEEN 0 AND 100)
);
CREATE TABLE student_skills (
    skill_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    skill_name VARCHAR(100) NOT NULL,

    FOREIGN KEY (student_id)
    REFERENCES students(student_id),

    UNIQUE (student_id, skill_name)
);
CREATE TABLE jobs (
    job_id INT PRIMARY KEY AUTO_INCREMENT,
    company_name VARCHAR(100) NOT NULL,
    job_title VARCHAR(100) NOT NULL,
    min_percentage DECIMAL(5,2) NOT NULL,

    CHECK (min_percentage BETWEEN 0 AND 100)
);
CREATE TABLE job_applications (
    application_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    job_id INT NOT NULL,

    application_status ENUM(
        'PENDING',
        'SELECTED',
        'REJECTED'
    ) NOT NULL DEFAULT 'PENDING',

    FOREIGN KEY (student_id)
    REFERENCES students(student_id),

    FOREIGN KEY (job_id)
    REFERENCES jobs(job_id),

    UNIQUE (student_id, job_id)
);
INSERT INTO students (student_name, department)
VALUES
('Shaik Salma', 'CSE'),
('Sandhaya Annavarapu', 'ECE');
INSERT INTO student_semester_marks
(student_id, semester_no, percentage)
VALUES
(1, 1, 80),
(1, 2, 75),
(1, 3, 85),
(1, 4, 70),
(1, 5, 90),
(1, 6, 80),

(2, 1, 60),
(2, 2, 55),
(2, 3, 58),
(2, 4, 57),
(2, 5, 59),
(2, 6, 56);

INSERT INTO student_skills
(student_id, skill_name)
VALUES
(1, 'JAVA'),
(1, 'SQL'),
(2, 'JAVA');

INSERT INTO jobs
(company_name, job_title, min_percentage)
VALUES
('ExampleTech', 'Java Trainee', 70),
('CitySoft', 'Support Trainee', 55),
('TechSolutions', 'Software Developer', 65);
INSERT INTO job_applications
(student_id, job_id, application_status)
VALUES
(1, 1, 'PENDING'),
(2, 2, 'PENDING');
SELECT * FROM students;

SELECT * FROM student_semester_marks;

SELECT * FROM student_skills;

SELECT * FROM jobs;

SELECT * FROM job_applications;
