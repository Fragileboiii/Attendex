CREATE DATABASE IF NOT EXISTS uams;
USE uams;

CREATE TABLE IF NOT EXISTS users (
    username       VARCHAR(50) PRIMARY KEY,
    password_hash  VARCHAR(255) NOT NULL,
    role           ENUM('ADMIN','FACULTY','STUDENT') NOT NULL,
    linked_id      VARCHAR(50) NOT NULL,
    failed_attempts INT DEFAULT 0,
    locked         BOOLEAN DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS students (
    student_id  VARCHAR(50) PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    department  VARCHAR(100) NOT NULL,
    year        INT NOT NULL,
    semester    INT NOT NULL
);

CREATE TABLE IF NOT EXISTS faculty (
    faculty_id  VARCHAR(50) PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    department  VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS courses (
    course_id   VARCHAR(50) PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    department  VARCHAR(100) NOT NULL,
    faculty_id  VARCHAR(50) REFERENCES faculty(faculty_id)
);

CREATE TABLE IF NOT EXISTS attendance (
    student_id  VARCHAR(50) REFERENCES students(student_id),
    course_id   VARCHAR(50) REFERENCES courses(course_id),
    date        DATE NOT NULL,
    status      ENUM('PRESENT','ABSENT') NOT NULL,
    PRIMARY KEY (student_id, course_id, date)
);
