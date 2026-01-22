package mephi.ormfinalnew;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Sql(statements = {
    "SET REFERENTIAL_INTEGRITY FALSE",
    "TRUNCATE TABLE quiz_submissions",
    "TRUNCATE TABLE answer_options",
    "TRUNCATE TABLE questions",
    "TRUNCATE TABLE quizzes",
    "TRUNCATE TABLE submissions",
    "TRUNCATE TABLE assignments",
    "TRUNCATE TABLE lessons",
    "TRUNCATE TABLE modules",
    "TRUNCATE TABLE enrollments",
    "TRUNCATE TABLE course_reviews",
    "TRUNCATE TABLE certificates",
    "TRUNCATE TABLE notifications",
    "TRUNCATE TABLE course_tags",
    "TRUNCATE TABLE courses",
    "TRUNCATE TABLE profiles",
    "TRUNCATE TABLE students",
    "TRUNCATE TABLE teachers",
    "TRUNCATE TABLE admins",
    "TRUNCATE TABLE users",
    "TRUNCATE TABLE tags",
    "TRUNCATE TABLE categories",
    "SET REFERENTIAL_INTEGRITY TRUE"
}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public abstract class BaseH2Test {}
