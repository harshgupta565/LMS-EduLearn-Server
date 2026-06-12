-- Database Initialization and Dummy Data Script for EduLearn LMS
-- Ensure MySQL is running on localhost:3306 with root user (or change credentials as needed)

-- 1. AUTH SERVICE
CREATE DATABASE IF NOT EXISTS auth_db;
USE auth_db;
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
INSERT IGNORE INTO users (id, username, email, password, role) VALUES
(1, 'admin', 'admin@edulearn.com', '$2a$10$xyz', 'ROLE_ADMIN'), -- You might need to update password hashes based on your BCrypt config
(2, 'instructor1', 'instructor1@edulearn.com', '$2a$10$xyz', 'ROLE_INSTRUCTOR'),
(3, 'student1', 'student1@edulearn.com', '$2a$10$xyz', 'ROLE_STUDENT');

-- 2. COURSE SERVICE
CREATE DATABASE IF NOT EXISTS course_db;
USE course_db;
CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    instructor_id BIGINT NOT NULL,
    price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    thumbnail_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
INSERT IGNORE INTO courses (id, title, description, instructor_id, price, thumbnail_url) VALUES
(1, 'Introduction to React', 'Learn the basics of React and Vite.', 2, 49.99, 'https://via.placeholder.com/300'),
(2, 'Advanced Spring Boot Microservices', 'Master microservices architecture.', 2, 99.99, 'https://via.placeholder.com/300');

-- 3. LESSON SERVICE
CREATE DATABASE IF NOT EXISTS lesson_db;
USE lesson_db;
CREATE TABLE IF NOT EXISTS lessons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT,
    video_url VARCHAR(255),
    order_index INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
INSERT IGNORE INTO lessons (id, course_id, title, content, video_url, order_index) VALUES
(1, 1, 'What is React?', 'Introduction to React components and JSX.', 'https://www.youtube.com/watch?v=dQw4w9WgXcQ', 1),
(2, 1, 'State and Props', 'Understanding React state management.', 'https://www.youtube.com/watch?v=dQw4w9WgXcQ', 2),
(3, 2, 'Service Discovery with Eureka', 'How to set up Eureka server.', 'https://www.youtube.com/watch?v=dQw4w9WgXcQ', 1);

-- 4. ENROLLMENT SERVICE
CREATE DATABASE IF NOT EXISTS enrollment_db;
USE enrollment_db;
CREATE TABLE IF NOT EXISTS enrollments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    enrollment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) DEFAULT 'ACTIVE'
);
INSERT IGNORE INTO enrollments (id, user_id, course_id, status) VALUES
(1, 3, 1, 'ACTIVE'),
(2, 3, 2, 'ACTIVE');

-- 5. ASSESSMENT SERVICE
CREATE DATABASE IF NOT EXISTS assessment_db;
USE assessment_db;
CREATE TABLE IF NOT EXISTS quizzes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    quiz_id BIGINT NOT NULL,
    question_text TEXT NOT NULL,
    options JSON NOT NULL,
    correct_answer VARCHAR(255) NOT NULL
);
INSERT IGNORE INTO quizzes (id, course_id, title, description) VALUES
(1, 1, 'React Basics Quiz', 'Test your knowledge on React basics.');
INSERT IGNORE INTO questions (id, quiz_id, question_text, options, correct_answer) VALUES
(1, 1, 'What is JSX?', '["JavaScript XML", "Java Syntax Extension", "JSON XML"]', 'JavaScript XML');

-- 6. PROGRESS SERVICE
CREATE DATABASE IF NOT EXISTS progress_db;
USE progress_db;
CREATE TABLE IF NOT EXISTS progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    lesson_id BIGINT NOT NULL,
    completed BOOLEAN DEFAULT FALSE,
    completed_at TIMESTAMP NULL
);
INSERT IGNORE INTO progress (id, user_id, course_id, lesson_id, completed) VALUES
(1, 3, 1, 1, TRUE);

-- 7. NOTIFICATION SERVICE (OPTIONAL)
CREATE DATABASE IF NOT EXISTS notification_db;
-- 8. DISCUSSION SERVICE (OPTIONAL)
CREATE DATABASE IF NOT EXISTS disscussion_db; 
-- 9. PAYMENT SERVICE (OPTIONAL)
CREATE DATABASE IF NOT EXISTS payment_db;

-- DONE
