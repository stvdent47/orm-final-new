-- Clear existing data (in reverse order of dependencies)
TRUNCATE TABLE quiz_submissions CASCADE;
TRUNCATE TABLE submissions CASCADE;
TRUNCATE TABLE enrollments CASCADE;
TRUNCATE TABLE course_reviews CASCADE;
TRUNCATE TABLE certificates CASCADE;
TRUNCATE TABLE notifications CASCADE;
TRUNCATE TABLE answer_options CASCADE;
TRUNCATE TABLE questions CASCADE;
TRUNCATE TABLE quizzes CASCADE;
TRUNCATE TABLE assignments CASCADE;
TRUNCATE TABLE lessons CASCADE;
TRUNCATE TABLE modules CASCADE;
TRUNCATE TABLE course_tags CASCADE;
TRUNCATE TABLE courses CASCADE;
TRUNCATE TABLE tags CASCADE;
TRUNCATE TABLE categories CASCADE;
TRUNCATE TABLE profiles CASCADE;
TRUNCATE TABLE admins CASCADE;
TRUNCATE TABLE teachers CASCADE;
TRUNCATE TABLE students CASCADE;
TRUNCATE TABLE users CASCADE;

-- Reset sequences
ALTER SEQUENCE users_id_seq RESTART WITH 1;
ALTER SEQUENCE categories_id_seq RESTART WITH 1;
ALTER SEQUENCE tags_id_seq RESTART WITH 1;
ALTER SEQUENCE courses_id_seq RESTART WITH 1;
ALTER SEQUENCE modules_id_seq RESTART WITH 1;
ALTER SEQUENCE lessons_id_seq RESTART WITH 1;
ALTER SEQUENCE assignments_id_seq RESTART WITH 1;
ALTER SEQUENCE quizzes_id_seq RESTART WITH 1;
ALTER SEQUENCE questions_id_seq RESTART WITH 1;
ALTER SEQUENCE answer_options_id_seq RESTART WITH 1;
ALTER SEQUENCE enrollments_id_seq RESTART WITH 1;
ALTER SEQUENCE submissions_id_seq RESTART WITH 1;
ALTER SEQUENCE quiz_submissions_id_seq RESTART WITH 1;
ALTER SEQUENCE certificates_id_seq RESTART WITH 1;
ALTER SEQUENCE course_reviews_id_seq RESTART WITH 1;
ALTER SEQUENCE notifications_id_seq RESTART WITH 1;
ALTER SEQUENCE profiles_id_seq RESTART WITH 1;

-- ============================================================
-- CATEGORIES
-- ============================================================
INSERT INTO categories (id, name, description, created_at, updated_at) VALUES
    (1, 'Programming', 'Software development and coding courses', NOW(), NOW()),
    (2, 'Database', 'Database design and management courses', NOW(), NOW()),
    (3, 'DevOps', 'DevOps and cloud infrastructure courses', NOW(), NOW()),
    (4, 'Web Development', 'Frontend and backend web development', NOW(), NOW()),
    (5, 'Data Science', 'Data analysis and machine learning', NOW(), NOW());

SELECT setval('categories_id_seq', 5);

-- ============================================================
-- TAGS
-- ============================================================
INSERT INTO tags (id, name, created_at, updated_at) VALUES
    (1, 'Java', NOW(), NOW()),
    (2, 'Spring', NOW(), NOW()),
    (3, 'Hibernate', NOW(), NOW()),
    (4, 'JPA', NOW(), NOW()),
    (5, 'SQL', NOW(), NOW()),
    (6, 'PostgreSQL', NOW(), NOW()),
    (7, 'REST API', NOW(), NOW()),
    (8, 'Beginner', NOW(), NOW()),
    (9, 'Intermediate', NOW(), NOW()),
    (10, 'Advanced', NOW(), NOW());

SELECT setval('tags_id_seq', 10);

-- ============================================================
-- USERS - Teachers (IDs 1-3)
-- Teacher fields: department, specialization, bio (no hire_date)
-- ============================================================
INSERT INTO users (id, name, email, password, role, created_at, updated_at) VALUES
    (1, 'Dr. Ivan Petrov', 'ivan.petrov@university.edu', '$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e', 'TEACHER', NOW(), NOW()),
    (2, 'Prof. Maria Sidorova', 'maria.sidorova@university.edu', '$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e', 'TEACHER', NOW(), NOW()),
    (3, 'Dr. Alexey Kozlov', 'alexey.kozlov@university.edu', '$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e', 'TEACHER', NOW(), NOW());

INSERT INTO teachers (user_id, department, specialization, bio) VALUES
    (1, 'Computer Science', 'Object-Relational Mapping', 'Expert in ORM technologies with 15+ years of experience.'),
    (2, 'Information Systems', 'Database Architecture', 'Database architect and SQL optimization specialist.'),
    (3, 'Software Engineering', 'Enterprise Applications', 'Specialist in enterprise-grade applications.');

-- ============================================================
-- USERS - Students (IDs 4-8)
-- Student fields: student_number, enrollment_date (no enrollment_year, program)
-- ============================================================
INSERT INTO users (id, name, email, password, role, created_at, updated_at) VALUES
    (4, 'Anna Ivanova', 'anna.ivanova@student.edu', '$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e', 'STUDENT', NOW(), NOW()),
    (5, 'Dmitry Smirnov', 'dmitry.smirnov@student.edu', '$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e', 'STUDENT', NOW(), NOW()),
    (6, 'Elena Volkova', 'elena.volkova@student.edu', '$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e', 'STUDENT', NOW(), NOW()),
    (7, 'Sergey Novikov', 'sergey.novikov@student.edu', '$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e', 'STUDENT', NOW(), NOW()),
    (8, 'Olga Fedorova', 'olga.fedorova@student.edu', '$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e', 'STUDENT', NOW(), NOW());

INSERT INTO students (user_id, student_number, enrollment_date) VALUES
    (4, 'STU-2023-001', '2023-09-01'),
    (5, 'STU-2023-002', '2023-09-01'),
    (6, 'STU-2022-001', '2022-09-01'),
    (7, 'STU-2022-002', '2022-09-01'),
    (8, 'STU-2024-001', '2024-09-01');

-- ============================================================
-- USERS - Admins (IDs 9-10)
-- ============================================================
INSERT INTO users (id, name, email, password, role, created_at, updated_at) VALUES
    (9, 'Admin Principal', 'admin@university.edu', '$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e', 'ADMIN', NOW(), NOW()),
    (10, 'System Admin', 'system.admin@university.edu', '$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e', 'ADMIN', NOW(), NOW());

INSERT INTO admins (user_id, admin_level, department) VALUES
    (9, 10, 'Administration'),
    (10, 5, 'IT Support');

SELECT setval('users_id_seq', 10);

-- ============================================================
-- PROFILES
-- Profile fields: bio, avatar_url, phone_number (not phone), address, city, country
-- ============================================================
INSERT INTO profiles (id, user_id, bio, avatar_url, phone_number, address, city, country, created_at, updated_at) VALUES
    (1, 1, 'Expert in ORM technologies with 15+ years of experience.', 'https://example.com/avatars/petrov.jpg', '+7-999-111-2233', 'Lenina St. 15, apt. 42', 'Moscow', 'Russia', NOW(), NOW()),
    (2, 2, 'Database architect and SQL optimization specialist.', 'https://example.com/avatars/sidorova.jpg', '+7-999-222-3344', 'Pushkina St. 8', 'Saint Petersburg', 'Russia', NOW(), NOW()),
    (3, 4, 'Third-year CS student passionate about backend development.', 'https://example.com/avatars/ivanova.jpg', '+7-999-333-4455', 'Studencheskaya St. 1, room 305', 'Moscow', 'Russia', NOW(), NOW()),
    (4, 5, 'Software engineering student interested in microservices.', NULL, '+7-999-444-5566', NULL, 'Kazan', 'Russia', NOW(), NOW());

SELECT setval('profiles_id_seq', 4);

-- ============================================================
-- COURSES
-- Course fields: title, description, duration_hours, start_date, end_date, is_published
-- (no status, difficulty_level, max_students)
-- ============================================================
INSERT INTO courses (id, title, description, category_id, teacher_id, duration_hours, start_date, end_date, is_published, created_at, updated_at) VALUES
    (1, 'Hibernate & JPA Fundamentals', 'Master the essentials of Object-Relational Mapping with Hibernate and JPA.', 1, 1, 40, CURRENT_DATE - INTERVAL '2 months', CURRENT_DATE + INTERVAL '2 months', true, NOW(), NOW()),
    (2, 'Advanced Spring Data JPA', 'Deep dive into Spring Data JPA: repositories, specifications, projections.', 1, 1, 30, CURRENT_DATE - INTERVAL '1 month', CURRENT_DATE + INTERVAL '3 months', true, NOW(), NOW()),
    (3, 'PostgreSQL for Developers', 'Comprehensive PostgreSQL course covering advanced SQL and performance tuning.', 2, 2, 35, CURRENT_DATE - INTERVAL '1 month', CURRENT_DATE + INTERVAL '2 months', true, NOW(), NOW()),
    (4, 'Building REST APIs with Spring Boot', 'Create production-ready REST APIs using Spring Boot.', 4, 3, 45, CURRENT_DATE, CURRENT_DATE + INTERVAL '3 months', true, NOW(), NOW()),
    (5, 'Database Design Patterns', 'Learn common database design patterns and anti-patterns.', 2, 2, 25, NULL, NULL, false, NOW(), NOW());

SELECT setval('courses_id_seq', 5);

-- ============================================================
-- COURSE_TAGS (Many-to-Many relationship)
-- ============================================================
INSERT INTO course_tags (course_id, tag_id) VALUES
    (1, 1), (1, 3), (1, 4), (1, 9),
    (2, 1), (2, 2), (2, 4), (2, 10),
    (3, 5), (3, 6), (3, 9),
    (4, 1), (4, 2), (4, 7), (4, 9),
    (5, 5), (5, 6), (5, 10);

-- ============================================================
-- MODULES
-- ============================================================
INSERT INTO modules (id, course_id, title, description, order_index, created_at, updated_at) VALUES
    (1, 1, 'Introduction to ORM', 'Understanding ORM concepts.', 1, NOW(), NOW()),
    (2, 1, 'Entity Mapping', 'Mapping Java classes to database tables.', 2, NOW(), NOW()),
    (3, 1, 'Relationships', 'Entity relationships.', 3, NOW(), NOW()),
    (4, 1, 'JPQL and Queries', 'Queries using JPQL and Criteria API.', 4, NOW(), NOW()),
    (5, 2, 'Spring Data Repositories', 'Repository abstraction.', 1, NOW(), NOW()),
    (6, 2, 'Specifications & Projections', 'Dynamic queries.', 2, NOW(), NOW()),
    (7, 2, 'Performance Optimization', 'N+1 problems and caching.', 3, NOW(), NOW()),
    (8, 3, 'Advanced SQL', 'Window functions and CTEs.', 1, NOW(), NOW()),
    (9, 3, 'Indexing Strategies', 'B-tree, GiST, GIN indexes.', 2, NOW(), NOW()),
    (10, 3, 'Performance Tuning', 'Query plans and optimization.', 3, NOW(), NOW()),
    (11, 4, 'REST Fundamentals', 'HTTP methods and RESTful design.', 1, NOW(), NOW()),
    (12, 4, 'Spring MVC Controllers', 'Building controllers.', 2, NOW(), NOW()),
    (13, 4, 'API Security', 'Authentication and authorization.', 3, NOW(), NOW()),
    (14, 4, 'Testing & Documentation', 'API testing and Swagger.', 4, NOW(), NOW());

SELECT setval('modules_id_seq', 14);

-- ============================================================
-- LESSONS
-- ============================================================
INSERT INTO lessons (id, module_id, title, content, video_url, order_index, duration_minutes, created_at, updated_at) VALUES
    (1, 1, 'What is ORM?', 'ORM is a technique that converts data between systems.', 'https://videos.example.com/orm-intro-1.mp4', 1, 30, NOW(), NOW()),
    (2, 1, 'ORM vs Plain JDBC', 'Comparing ORM with traditional JDBC.', 'https://videos.example.com/orm-intro-2.mp4', 2, 25, NOW(), NOW()),
    (3, 1, 'Setting Up Hibernate', 'Configuring Hibernate in Spring Boot.', 'https://videos.example.com/orm-intro-3.mp4', 3, 35, NOW(), NOW()),
    (4, 2, 'Basic Entity Annotations', '@Entity, @Table, @Id, @GeneratedValue.', 'https://videos.example.com/entity-1.mp4', 1, 40, NOW(), NOW()),
    (5, 2, 'Column Mappings', '@Column, @Temporal, @Enumerated, @Lob.', 'https://videos.example.com/entity-2.mp4', 2, 35, NOW(), NOW()),
    (6, 2, 'Inheritance Strategies', 'SINGLE_TABLE, JOINED, TABLE_PER_CLASS.', 'https://videos.example.com/entity-3.mp4', 3, 45, NOW(), NOW()),
    (7, 3, 'OneToOne Relationships', 'One-to-one with shared and separate keys.', 'https://videos.example.com/rel-1.mp4', 1, 30, NOW(), NOW()),
    (8, 3, 'OneToMany and ManyToOne', 'Bidirectional relationships.', 'https://videos.example.com/rel-2.mp4', 2, 40, NOW(), NOW()),
    (9, 3, 'ManyToMany Relationships', 'Join tables and best practices.', 'https://videos.example.com/rel-3.mp4', 3, 35, NOW(), NOW()),
    (10, 4, 'JPQL Basics', 'JPQL syntax and structure.', 'https://videos.example.com/jpql-1.mp4', 1, 35, NOW(), NOW()),
    (11, 4, 'Joins and Fetch Joins', 'Avoiding N+1 problems.', 'https://videos.example.com/jpql-2.mp4', 2, 40, NOW(), NOW()),
    (12, 4, 'Criteria API', 'Type-safe queries.', 'https://videos.example.com/jpql-3.mp4', 3, 45, NOW(), NOW()),
    (13, 5, 'Repository Interfaces', 'JpaRepository, CrudRepository.', 'https://videos.example.com/sdr-1.mp4', 1, 30, NOW(), NOW()),
    (14, 5, 'Query Methods', 'Derived queries and @Query.', 'https://videos.example.com/sdr-2.mp4', 2, 35, NOW(), NOW()),
    (15, 5, 'Custom Implementations', 'Custom repository methods.', 'https://videos.example.com/sdr-3.mp4', 3, 40, NOW(), NOW()),
    (16, 8, 'Window Functions', 'ROW_NUMBER, RANK, DENSE_RANK.', 'https://videos.example.com/sql-1.mp4', 1, 45, NOW(), NOW()),
    (17, 8, 'Common Table Expressions', 'CTEs and recursive CTEs.', 'https://videos.example.com/sql-2.mp4', 2, 40, NOW(), NOW()),
    (18, 11, 'REST Architecture', 'RESTful constraints.', 'https://videos.example.com/rest-1.mp4', 1, 35, NOW(), NOW()),
    (19, 11, 'HTTP Methods in Depth', 'GET, POST, PUT, PATCH, DELETE.', 'https://videos.example.com/rest-2.mp4', 2, 30, NOW(), NOW()),
    (20, 11, 'Status Codes', 'HTTP status codes in REST APIs.', 'https://videos.example.com/rest-3.mp4', 3, 25, NOW(), NOW());

SELECT setval('lessons_id_seq', 20);

-- ============================================================
-- ASSIGNMENTS
-- ============================================================
INSERT INTO assignments (id, lesson_id, title, description, due_date, max_score, created_at, updated_at) VALUES
    (1, 3, 'Hibernate Setup Project', 'Create a Spring Boot project with Hibernate configured.', NOW() + INTERVAL '7 days', 100, NOW(), NOW()),
    (2, 6, 'Entity Inheritance Exercise', 'Implement a class hierarchy using JOINED inheritance.', NOW() + INTERVAL '10 days', 100, NOW(), NOW()),
    (3, 9, 'ManyToMany Implementation', 'Implement ManyToMany between Course and Tag.', NOW() + INTERVAL '14 days', 100, NOW(), NOW()),
    (4, 12, 'Complex Query Challenge', 'Write 5 JPQL queries using joins and aggregations.', NOW() + INTERVAL '7 days', 100, NOW(), NOW()),
    (5, 15, 'Custom Repository', 'Implement a custom repository with Specifications.', NOW() + INTERVAL '10 days', 100, NOW(), NOW()),
    (6, 17, 'CTE Practice', 'Solve 3 problems using CTEs in PostgreSQL.', NOW() + INTERVAL '7 days', 100, NOW(), NOW()),
    (7, 20, 'REST API Design', 'Design a REST API for a library system.', NOW() + INTERVAL '14 days', 100, NOW(), NOW());

SELECT setval('assignments_id_seq', 7);

-- ============================================================
-- QUIZZES
-- Quiz fields: title, description, time_limit_minutes, passing_score (no is_published)
-- ============================================================
INSERT INTO quizzes (id, module_id, title, description, time_limit_minutes, passing_score, created_at, updated_at) VALUES
    (1, 1, 'ORM Fundamentals Quiz', 'Test your understanding of ORM concepts.', 15, 70, NOW(), NOW()),
    (2, 2, 'Entity Mapping Quiz', 'Quiz on JPA annotations.', 20, 70, NOW(), NOW()),
    (3, 3, 'Relationships Quiz', 'Test your knowledge of JPA relationships.', 20, 70, NOW(), NOW()),
    (4, 4, 'JPQL Quiz', 'Quiz on JPQL and Criteria API.', 25, 70, NOW(), NOW()),
    (5, 8, 'Advanced SQL Quiz', 'Test your PostgreSQL knowledge.', 30, 75, NOW(), NOW()),
    (6, 11, 'REST Fundamentals Quiz', 'Quiz on REST architecture.', 15, 70, NOW(), NOW());

SELECT setval('quizzes_id_seq', 6);

-- ============================================================
-- QUESTIONS
-- Question fields: text, type, order_index, points
-- ============================================================
INSERT INTO questions (id, quiz_id, text, type, order_index, points, created_at, updated_at) VALUES
    (1, 1, 'What does ORM stand for?', 'SINGLE_CHOICE', 1, 1, NOW(), NOW()),
    (2, 1, 'Which is NOT a benefit of ORM?', 'SINGLE_CHOICE', 2, 1, NOW(), NOW()),
    (3, 1, 'What is the main purpose of EntityManager?', 'SINGLE_CHOICE', 3, 2, NOW(), NOW()),
    (4, 1, 'Which annotation marks a JPA entity?', 'SINGLE_CHOICE', 4, 1, NOW(), NOW()),
    (5, 2, 'Which annotation specifies the primary key?', 'SINGLE_CHOICE', 1, 1, NOW(), NOW()),
    (6, 2, 'Default fetch type for @ManyToOne?', 'SINGLE_CHOICE', 2, 2, NOW(), NOW()),
    (7, 2, 'Which strategy creates a single table?', 'SINGLE_CHOICE', 3, 2, NOW(), NOW()),
    (8, 3, 'Which side is the owning side in bidirectional?', 'SINGLE_CHOICE', 1, 2, NOW(), NOW()),
    (9, 3, 'Purpose of mappedBy attribute?', 'SINGLE_CHOICE', 2, 2, NOW(), NOW()),
    (10, 5, 'Which function returns row number?', 'SINGLE_CHOICE', 1, 1, NOW(), NOW()),
    (11, 5, 'What does CTE stand for?', 'SINGLE_CHOICE', 2, 1, NOW(), NOW()),
    (12, 6, 'Which HTTP method is idempotent?', 'SINGLE_CHOICE', 1, 1, NOW(), NOW()),
    (13, 6, 'Status code for resource created?', 'SINGLE_CHOICE', 2, 1, NOW(), NOW()),
    (14, 6, 'What does REST stand for?', 'SINGLE_CHOICE', 3, 1, NOW(), NOW());

SELECT setval('questions_id_seq', 14);

-- ============================================================
-- ANSWER OPTIONS
-- AnswerOption fields: text, is_correct (no order_index)
-- ============================================================
INSERT INTO answer_options (id, question_id, text, is_correct, created_at, updated_at) VALUES
    (1, 1, 'Object-Relational Mapping', true, NOW(), NOW()),
    (2, 1, 'Object-Reference Model', false, NOW(), NOW()),
    (3, 1, 'Operational Resource Management', false, NOW(), NOW()),
    (4, 1, 'Object-Relation Module', false, NOW(), NOW()),
    (5, 2, 'Automatic SQL generation', false, NOW(), NOW()),
    (6, 2, 'Direct memory access to DB files', true, NOW(), NOW()),
    (7, 2, 'Database independence', false, NOW(), NOW()),
    (8, 2, 'Reduced boilerplate code', false, NOW(), NOW()),
    (9, 3, 'Managing entity lifecycle', true, NOW(), NOW()),
    (10, 3, 'Compiling Java code', false, NOW(), NOW()),
    (11, 3, 'Managing DB connections only', false, NOW(), NOW()),
    (12, 3, 'Creating database tables', false, NOW(), NOW()),
    (13, 4, '@Entity', true, NOW(), NOW()),
    (14, 4, '@Table', false, NOW(), NOW()),
    (15, 4, '@Persistent', false, NOW(), NOW()),
    (16, 4, '@JpaEntity', false, NOW(), NOW()),
    (17, 5, '@Id', true, NOW(), NOW()),
    (18, 5, '@PrimaryKey', false, NOW(), NOW()),
    (19, 5, '@Key', false, NOW(), NOW()),
    (20, 5, '@Identifier', false, NOW(), NOW()),
    (21, 6, 'EAGER', true, NOW(), NOW()),
    (22, 6, 'LAZY', false, NOW(), NOW()),
    (23, 6, 'NONE', false, NOW(), NOW()),
    (24, 6, 'DEFAULT', false, NOW(), NOW()),
    (25, 7, 'SINGLE_TABLE', true, NOW(), NOW()),
    (26, 7, 'JOINED', false, NOW(), NOW()),
    (27, 7, 'TABLE_PER_CLASS', false, NOW(), NOW()),
    (28, 7, 'MAPPED_SUPERCLASS', false, NOW(), NOW()),
    (29, 8, 'The side with foreign key', true, NOW(), NOW()),
    (30, 8, 'The side with collection', false, NOW(), NOW()),
    (31, 8, 'Both sides equally', false, NOW(), NOW()),
    (32, 8, 'The parent entity', false, NOW(), NOW()),
    (33, 9, 'Indicates inverse side', true, NOW(), NOW()),
    (34, 9, 'Maps table name', false, NOW(), NOW()),
    (35, 9, 'Creates foreign key', false, NOW(), NOW()),
    (36, 9, 'Enables lazy loading', false, NOW(), NOW()),
    (37, 10, 'ROW_NUMBER()', true, NOW(), NOW()),
    (38, 10, 'RANK()', false, NOW(), NOW()),
    (39, 10, 'COUNT()', false, NOW(), NOW()),
    (40, 10, 'INDEX()', false, NOW(), NOW()),
    (41, 11, 'Common Table Expression', true, NOW(), NOW()),
    (42, 11, 'Computed Temporary Entity', false, NOW(), NOW()),
    (43, 11, 'Cached Table Extension', false, NOW(), NOW()),
    (44, 11, 'Complex Transaction Engine', false, NOW(), NOW()),
    (45, 12, 'PUT', true, NOW(), NOW()),
    (46, 12, 'POST', false, NOW(), NOW()),
    (47, 12, 'PATCH (always)', false, NOW(), NOW()),
    (48, 12, 'None of the above', false, NOW(), NOW()),
    (49, 13, '201 Created', true, NOW(), NOW()),
    (50, 13, '200 OK', false, NOW(), NOW()),
    (51, 13, '204 No Content', false, NOW(), NOW()),
    (52, 13, '202 Accepted', false, NOW(), NOW()),
    (53, 14, 'Representational State Transfer', true, NOW(), NOW()),
    (54, 14, 'Remote Service Technology', false, NOW(), NOW()),
    (55, 14, 'Resource State Transmission', false, NOW(), NOW()),
    (56, 14, 'Request-Response State Transfer', false, NOW(), NOW());

SELECT setval('answer_options_id_seq', 56);

-- ============================================================
-- ENROLLMENTS
-- Enrollment fields: enrollment_date (not enrolled_at), completion_date (not completed_at), status, progress
-- ============================================================
INSERT INTO enrollments (id, student_id, course_id, status, progress, enrollment_date, completion_date, created_at, updated_at) VALUES
    (1, 4, 1, 'ACTIVE', 75, CURRENT_DATE - INTERVAL '30 days', NULL, NOW(), NOW()),
    (2, 4, 3, 'ACTIVE', 40, CURRENT_DATE - INTERVAL '20 days', NULL, NOW(), NOW()),
    (3, 5, 1, 'ACTIVE', 90, CURRENT_DATE - INTERVAL '45 days', NULL, NOW(), NOW()),
    (4, 5, 4, 'ACTIVE', 25, CURRENT_DATE - INTERVAL '10 days', NULL, NOW(), NOW()),
    (5, 6, 1, 'COMPLETED', 100, CURRENT_DATE - INTERVAL '90 days', CURRENT_DATE - INTERVAL '30 days', NOW(), NOW()),
    (6, 6, 2, 'ACTIVE', 60, CURRENT_DATE - INTERVAL '30 days', NULL, NOW(), NOW()),
    (7, 7, 3, 'ACTIVE', 55, CURRENT_DATE - INTERVAL '25 days', NULL, NOW(), NOW()),
    (8, 7, 4, 'DROPPED', 15, CURRENT_DATE - INTERVAL '40 days', NULL, NOW(), NOW()),
    (9, 8, 1, 'ACTIVE', 10, CURRENT_DATE - INTERVAL '5 days', NULL, NOW(), NOW()),
    (10, 8, 4, 'ACTIVE', 5, CURRENT_DATE - INTERVAL '3 days', NULL, NOW(), NOW());

SELECT setval('enrollments_id_seq', 10);

-- ============================================================
-- SUBMISSIONS
-- Submission fields: content, file_url, submitted_at, score, feedback, status, graded_at
-- ============================================================
INSERT INTO submissions (id, assignment_id, student_id, content, submitted_at, score, feedback, status, graded_at, created_at, updated_at) VALUES
    (1, 1, 4, 'GitHub: https://github.com/anna/hibernate-setup', NOW() - INTERVAL '25 days', 95, 'Excellent work!', 'GRADED', NOW() - INTERVAL '24 days', NOW(), NOW()),
    (2, 1, 5, 'Repository: https://github.com/dmitry/jpa-config', NOW() - INTERVAL '30 days', 88, 'Good job!', 'GRADED', NOW() - INTERVAL '28 days', NOW(), NOW()),
    (3, 2, 4, 'Implemented User, Student, Teacher hierarchy.', NOW() - INTERVAL '20 days', 92, 'Correct implementation.', 'GRADED', NOW() - INTERVAL '18 days', NOW(), NOW()),
    (4, 2, 6, 'Entity inheritance with JOINED strategy.', NOW() - INTERVAL '60 days', 100, 'Perfect!', 'GRADED', NOW() - INTERVAL '58 days', NOW(), NOW()),
    (5, 3, 6, 'ManyToMany implementation.', NOW() - INTERVAL '50 days', 98, 'Excellent work!', 'GRADED', NOW() - INTERVAL '48 days', NOW(), NOW()),
    (6, 4, 5, 'JPQL queries submitted.', NOW() - INTERVAL '5 days', NULL, NULL, 'SUBMITTED', NULL, NOW(), NOW()),
    (7, 6, 7, 'CTE solutions.', NOW() - INTERVAL '10 days', 85, 'Good work!', 'GRADED', NOW() - INTERVAL '8 days', NOW(), NOW());

SELECT setval('submissions_id_seq', 7);

-- ============================================================
-- QUIZ SUBMISSIONS
-- ============================================================
INSERT INTO quiz_submissions (id, quiz_id, student_id, score, max_score, percentage, passed, taken_at, time_spent_seconds, created_at, updated_at) VALUES
    (1, 1, 4, 4, 5, 80.0, true, NOW() - INTERVAL '28 days', 720, NOW(), NOW()),
    (2, 1, 5, 5, 5, 100.0, true, NOW() - INTERVAL '40 days', 600, NOW(), NOW()),
    (3, 1, 6, 5, 5, 100.0, true, NOW() - INTERVAL '85 days', 540, NOW(), NOW()),
    (4, 2, 4, 5, 6, 83.3, true, NOW() - INTERVAL '22 days', 900, NOW(), NOW()),
    (5, 2, 5, 6, 6, 100.0, true, NOW() - INTERVAL '35 days', 780, NOW(), NOW()),
    (6, 2, 6, 6, 6, 100.0, true, NOW() - INTERVAL '75 days', 660, NOW(), NOW()),
    (7, 3, 4, 4, 4, 100.0, true, NOW() - INTERVAL '15 days', 1020, NOW(), NOW()),
    (8, 3, 6, 4, 4, 100.0, true, NOW() - INTERVAL '65 days', 840, NOW(), NOW()),
    (9, 5, 7, 2, 2, 100.0, true, NOW() - INTERVAL '18 days', 1200, NOW(), NOW()),
    (10, 6, 5, 2, 3, 66.7, false, NOW() - INTERVAL '8 days', 480, NOW(), NOW()),
    (11, 6, 8, 3, 3, 100.0, true, NOW() - INTERVAL '2 days', 420, NOW(), NOW());

SELECT setval('quiz_submissions_id_seq', 11);

-- ============================================================
-- CERTIFICATES
-- ============================================================
INSERT INTO certificates (id, student_id, course_id, certificate_number, issue_date, final_grade, created_at, updated_at) VALUES
    (1, 6, 1, 'CERT-2024-001-HJF', CURRENT_DATE - INTERVAL '30 days', 98.0, NOW(), NOW());

SELECT setval('certificates_id_seq', 1);

-- ============================================================
-- COURSE REVIEWS
-- ============================================================
INSERT INTO course_reviews (id, course_id, student_id, rating, comment, created_at, updated_at) VALUES
    (1, 1, 6, 5, 'Excellent course! Very clear explanations.', NOW(), NOW()),
    (2, 1, 4, 4, 'Very informative. More exercises would be nice.', NOW(), NOW()),
    (3, 3, 7, 4, 'Good PostgreSQL coverage.', NOW(), NOW()),
    (4, 4, 5, 5, 'Best REST API course!', NOW(), NOW());

SELECT setval('course_reviews_id_seq', 4);

-- ============================================================
-- NOTIFICATIONS
-- Notification fields: title, message, is_read, read_at
-- ============================================================
INSERT INTO notifications (id, user_id, title, message, is_read, read_at, created_at, updated_at) VALUES
    (1, 4, 'Assignment Graded', 'Score: 95/100', true, NOW() - INTERVAL '23 days', NOW(), NOW()),
    (2, 4, 'New Assignment', 'Entity Inheritance Exercise is available.', true, NOW() - INTERVAL '21 days', NOW(), NOW()),
    (3, 4, 'Quiz Available', 'JPQL Quiz is now available.', false, NULL, NOW(), NOW()),
    (4, 5, 'Enrollment Confirmed', 'Enrolled in REST APIs course.', true, NOW() - INTERVAL '9 days', NOW(), NOW()),
    (5, 5, 'Assignment Due Soon', 'Complex Query Challenge due in 2 days.', false, NULL, NOW(), NOW()),
    (6, 6, 'Certificate Issued', 'Your certificate is ready!', true, NOW() - INTERVAL '29 days', NOW(), NOW()),
    (7, 6, 'Course Recommendation', 'Try Advanced Spring Data JPA.', false, NULL, NOW(), NOW()),
    (8, 7, 'Submission Feedback', 'CTE Practice has been reviewed.', true, NOW() - INTERVAL '7 days', NOW(), NOW()),
    (9, 8, 'Welcome', 'Welcome to ORM Learning Platform!', true, NOW() - INTERVAL '4 days', NOW(), NOW()),
    (10, 8, 'Progress Update', '10% completed!', false, NULL, NOW(), NOW());

SELECT setval('notifications_id_seq', 10);