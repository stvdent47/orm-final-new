package mephi.ormfinalnew.config;

import mephi.ormfinalnew.entity.*;
import mephi.ormfinalnew.entity.Module;
import mephi.ormfinalnew.entity.enums.*;
import mephi.ormfinalnew.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
//import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Component
//@Profile("init-data")
@org.springframework.context.annotation.Profile("init-data")
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final AdminRepository adminRepository;
    private final ProfileRepository profileRepository;
    private final CourseRepository courseRepository;
    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final AssignmentRepository assignmentRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubmissionRepository submissionRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;
    private final CertificateRepository certificateRepository;
    private final CourseReviewRepository courseReviewRepository;
    private final NotificationRepository notificationRepository;

    public DataInitializer(
        CategoryRepository categoryRepository,
        TagRepository tagRepository,
        TeacherRepository teacherRepository,
        StudentRepository studentRepository,
        AdminRepository adminRepository,
        ProfileRepository profileRepository,
        CourseRepository courseRepository,
        ModuleRepository moduleRepository,
        LessonRepository lessonRepository,
        AssignmentRepository assignmentRepository,
        QuizRepository quizRepository,
        QuestionRepository questionRepository,
        AnswerOptionRepository answerOptionRepository,
        EnrollmentRepository enrollmentRepository,
        SubmissionRepository submissionRepository,
        QuizSubmissionRepository quizSubmissionRepository,
        CertificateRepository certificateRepository,
        CourseReviewRepository courseReviewRepository,
        NotificationRepository notificationRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.adminRepository = adminRepository;
        this.profileRepository = profileRepository;
        this.courseRepository = courseRepository;
        this.moduleRepository = moduleRepository;
        this.lessonRepository = lessonRepository;
        this.assignmentRepository = assignmentRepository;
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.answerOptionRepository = answerOptionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.submissionRepository = submissionRepository;
        this.quizSubmissionRepository = quizSubmissionRepository;
        this.certificateRepository = certificateRepository;
        this.courseReviewRepository = courseReviewRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            log.info("Database already contains data, skipping initialization");
            return;
        }

        log.info("Starting data initialization...");

        List<Category> categories = createCategories();
        List<Tag> tags = createTags();
        List<Teacher> teachers = createTeachers();
        List<Student> students = createStudents();
        List<Admin> admins = createAdmins();
        createProfiles(teachers, students);
        List<Course> courses = createCourses(categories, tags, teachers);
        List<Module> modules = createModules(courses);
        List<Lesson> lessons = createLessons(modules);
        List<Assignment> assignments = createAssignments(lessons);
        List<Quiz> quizzes = createQuizzes(modules);
        createQuestionsAndOptions(quizzes);
        createEnrollments(students, courses);
        createSubmissions(assignments, students);
        createQuizSubmissions(quizzes, students);
        createCertificates(students, courses);
        createCourseReviews(courses, students);
        createNotifications(students);

        log.info("Data initialization completed successfully!");
        logStatistics();
    }

    private List<Category> createCategories() {
        log.info("Creating categories...");

        List<Category> categories = List.of(
            Category.builder().name("Programming").description("Software development and coding courses").build(),
            Category.builder().name("Database").description("Database design and management courses").build(),
            Category.builder().name("DevOps").description("DevOps and cloud infrastructure courses").build(),
            Category.builder().name("Web Development").description("Frontend and backend web development").build(),
            Category.builder().name("Data Science").description("Data analysis and machine learning").build()
        );

        return categoryRepository.saveAll(categories);
    }

    private List<Tag> createTags() {
        log.info("Creating tags...");

        List<Tag> tags = List.of(
            Tag.builder().name("Java").build(),
            Tag.builder().name("Spring").build(),
            Tag.builder().name("Hibernate").build(),
            Tag.builder().name("JPA").build(),
            Tag.builder().name("SQL").build(),
            Tag.builder().name("PostgreSQL").build(),
            Tag.builder().name("REST API").build(),
            Tag.builder().name("Beginner").build(),
            Tag.builder().name("Intermediate").build(),
            Tag.builder().name("Advanced").build()
        );

        return tagRepository.saveAll(tags);
    }

    private List<Teacher> createTeachers() {
        log.info("Creating teachers...");

        List<Teacher> teachers = List.of(
            Teacher.builder()
                .name("Dr. Ivan Petrov")
                .email("ivan.petrov@university.edu")
                .password("$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e")
                .role(UserRole.TEACHER)
                .department("Computer Science")
                .specialization("Object-Relational Mapping")
                .bio("Expert in ORM technologies with 15+ years of experience.")
                .build(),
            Teacher.builder()
                .name("Prof. Maria Sidorova")
                .email("maria.sidorova@university.edu")
                .password("$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e")
                .role(UserRole.TEACHER)
                .department("Information Systems")
                .specialization("Database Architecture")
                .bio("Database architect and SQL optimization specialist.")
                .build(),
            Teacher.builder()
                .name("Dr. Alexey Kozlov")
                .email("alexey.kozlov@university.edu")
                .password("$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e")
                .role(UserRole.TEACHER)
                .department("Software Engineering")
                .specialization("Enterprise Applications")
                .bio("Specialist in enterprise-grade applications.")
                .build()
        );

        return teacherRepository.saveAll(teachers);
    }

    private List<Student> createStudents() {
        log.info("Creating students...");

        List<Student> students = List.of(
            Student.builder()
                .name("Anna Ivanova")
                .email("anna.ivanova@student.edu")
                .password("$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e")
                .role(UserRole.STUDENT)
                .studentNumber("STU-2023-001")
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .build(),
            Student.builder()
                .name("Dmitry Smirnov")
                .email("dmitry.smirnov@student.edu")
                .password("$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e")
                .role(UserRole.STUDENT)
                .studentNumber("STU-2023-002")
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .build(),
            Student.builder()
                .name("Elena Volkova")
                .email("elena.volkova@student.edu")
                .password("$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e")
                .role(UserRole.STUDENT)
                .studentNumber("STU-2022-001")
                .enrollmentDate(LocalDate.of(2022, 9, 1))
                .build(),
            Student.builder()
                .name("Sergey Novikov")
                .email("sergey.novikov@student.edu")
                .password("$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e")
                .role(UserRole.STUDENT)
                .studentNumber("STU-2022-002")
                .enrollmentDate(LocalDate.of(2022, 9, 1))
                .build(),
            Student.builder()
                .name("Olga Fedorova")
                .email("olga.fedorova@student.edu")
                .password("$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e")
                .role(UserRole.STUDENT)
                .studentNumber("STU-2024-001")
                .enrollmentDate(LocalDate.of(2024, 9, 1))
                .build()
        );

        return studentRepository.saveAll(students);
    }

    private List<Admin> createAdmins() {
        log.info("Creating admins...");

        List<Admin> admins = List.of(
            Admin.builder()
                .name("Admin Principal")
                .email("admin@university.edu")
                .password("$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e")
                .role(UserRole.ADMIN)
                .adminLevel(10)
                .department("Administration")
                .build(),
            Admin.builder()
                .name("System Admin")
                .email("system.admin@university.edu")
                .password("$2a$10$xJwL5vWDnGuv8pj9bQM1EOTqM1h.R0P1VYrJLxP8vF1DkGqZ5vK6e")
                .role(UserRole.ADMIN)
                .adminLevel(5)
                .department("IT Support")
                .build()
        );

        return adminRepository.saveAll(admins);
    }

    private void createProfiles(List<Teacher> teachers, List<Student> students) {
        log.info("Creating profiles...");

        List<Profile> profiles = new ArrayList<>();

        profiles.add(
            Profile.builder()
                .user(teachers.get(0))
                .bio("Expert in ORM technologies with 15+ years of experience.")
                .avatarUrl("https://example.com/avatars/petrov.jpg")
                .phoneNumber("+7-999-111-2233")
                .address("Lenina St. 15, apt. 42")
                .city("Moscow")
                .country("Russia")
                .build()
        );

        profiles.add(
            Profile.builder()
                .user(teachers.get(1))
                .bio("Database architect and SQL optimization specialist.")
                .avatarUrl("https://example.com/avatars/sidorova.jpg")
                .phoneNumber("+7-999-222-3344")
                .address("Pushkina St. 8")
                .city("Saint Petersburg")
                .country("Russia")
                .build()
        );

        profiles.add(
            Profile.builder()
                .user(students.get(0))
                .bio("Third-year CS student passionate about backend development.")
                .avatarUrl("https://example.com/avatars/ivanova.jpg")
                .phoneNumber("+7-999-333-4455")
                .address("Studencheskaya St. 1, room 305")
                .city("Moscow")
                .country("Russia")
                .build()
        );

        profiles.add(
            Profile.builder()
                .user(students.get(1))
                .bio("Software engineering student interested in microservices.")
                .phoneNumber("+7-999-444-5566")
                .city("Kazan")
                .country("Russia")
                .build()
        );

        profileRepository.saveAll(profiles);
    }

    private List<Course> createCourses(List<Category> categories, List<Tag> tags, List<Teacher> teachers) {
        log.info("Creating courses...");

        Course course1 = Course.builder()
            .title("Hibernate & JPA Fundamentals")
            .description("Master the essentials of Object-Relational Mapping with Hibernate and JPA.")
            .category(categories.get(0))
            .teacher(teachers.get(0))
            .isPublished(true)
            .durationHours(40)
            .startDate(LocalDate.now().minusMonths(2))
            .endDate(LocalDate.now().plusMonths(2))
            .tags(new HashSet<>(Arrays.asList(tags.get(0), tags.get(2), tags.get(3), tags.get(8))))
            .build();

        Course course2 = Course.builder()
            .title("Advanced Spring Data JPA")
            .description("Deep dive into Spring Data JPA: repositories, specifications, projections.")
            .category(categories.get(0))
            .teacher(teachers.get(0))
            .isPublished(true)
            .durationHours(30)
            .startDate(LocalDate.now().minusMonths(1))
            .endDate(LocalDate.now().plusMonths(3))
            .tags(new HashSet<>(Arrays.asList(tags.get(0), tags.get(1), tags.get(3), tags.get(9))))
            .build();

        Course course3 = Course.builder()
            .title("PostgreSQL for Developers")
            .description("Comprehensive PostgreSQL course covering advanced SQL and performance tuning.")
            .category(categories.get(1))
            .teacher(teachers.get(1))
            .isPublished(true)
            .durationHours(35)
            .startDate(LocalDate.now().minusMonths(1))
            .endDate(LocalDate.now().plusMonths(2))
            .tags(new HashSet<>(Arrays.asList(tags.get(4), tags.get(5), tags.get(8))))
            .build();

        Course course4 = Course.builder()
            .title("Building REST APIs with Spring Boot")
            .description("Create production-ready REST APIs using Spring Boot.")
            .category(categories.get(3))
            .teacher(teachers.get(2))
            .isPublished(true)
            .durationHours(45)
            .startDate(LocalDate.now())
            .endDate(LocalDate.now().plusMonths(3))
            .tags(new HashSet<>(Arrays.asList(tags.get(0), tags.get(1), tags.get(6), tags.get(8))))
            .build();

        Course course5 = Course.builder()
            .title("Database Design Patterns")
            .description("Learn common database design patterns and anti-patterns.")
            .category(categories.get(1))
            .teacher(teachers.get(1))
            .isPublished(false)
            .durationHours(25)
            .tags(new HashSet<>(Arrays.asList(tags.get(4), tags.get(5), tags.get(9))))
            .build();

        return courseRepository.saveAll(List.of(course1, course2, course3, course4, course5));
    }

    private List<Module> createModules(List<Course> courses) {
        log.info("Creating modules...");
        List<Module> modules = new ArrayList<>();

        // Course 1: Hibernate & JPA Fundamentals (4 modules)
        modules.add(Module.builder().course(courses.getFirst()).title("Introduction to ORM").description("Understanding ORM concepts.").orderIndex(1).build());
        modules.add(Module.builder().course(courses.getFirst()).title("Entity Mapping").description("Mapping Java classes to database tables.").orderIndex(2).build());
        modules.add(Module.builder().course(courses.get(0)).title("Relationships").description("Entity relationships: OneToOne, OneToMany, ManyToMany.").orderIndex(3).build());
        modules.add(Module.builder().course(courses.get(0)).title("JPQL and Queries").description("Queries using JPQL and Criteria API.").orderIndex(4).build());

        // Course 2: Advanced Spring Data JPA (3 modules)
        modules.add(Module.builder().course(courses.get(1)).title("Spring Data Repositories").description("Repository abstraction and custom implementations.").orderIndex(1).build());
        modules.add(Module.builder().course(courses.get(1)).title("Specifications & Projections").description("Dynamic queries with Specifications.").orderIndex(2).build());
        modules.add(Module.builder().course(courses.get(1)).title("Performance Optimization").description("N+1 problems and caching strategies.").orderIndex(3).build());

        // Course 3: PostgreSQL for Developers (3 modules)
        modules.add(Module.builder().course(courses.get(2)).title("Advanced SQL").description("Window functions, CTEs, and complex queries.").orderIndex(1).build());
        modules.add(Module.builder().course(courses.get(2)).title("Indexing Strategies").description("B-tree, GiST, GIN indexes.").orderIndex(2).build());
        modules.add(Module.builder().course(courses.get(2)).title("Performance Tuning").description("Query plans and optimization.").orderIndex(3).build());

        // Course 4: Building REST APIs (4 modules)
        modules.add(Module.builder().course(courses.get(3)).title("REST Fundamentals").description("HTTP methods and RESTful design.").orderIndex(1).build());
        modules.add(Module.builder().course(courses.get(3)).title("Spring MVC Controllers").description("Building controllers and request mapping.").orderIndex(2).build());
        modules.add(Module.builder().course(courses.get(3)).title("API Security").description("Authentication and authorization.").orderIndex(3).build());
        modules.add(Module.builder().course(courses.get(3)).title("Testing & Documentation").description("API testing and Swagger documentation.").orderIndex(4).build());

        return moduleRepository.saveAll(modules);
    }

    private List<Lesson> createLessons(List<Module> modules) {
        log.info("Creating lessons...");
        List<Lesson> lessons = new ArrayList<>();

        // Module 0: Introduction to ORM
        lessons.add(Lesson.builder().module(modules.getFirst()).title("What is ORM?").content("ORM is a technique that converts data between incompatible systems.").videoUrl("https://videos.example.com/orm-intro-1.mp4").orderIndex(1).durationMinutes(30).build());
        lessons.add(Lesson.builder().module(modules.get(0)).title("ORM vs Plain JDBC").content("Comparing ORM frameworks with traditional JDBC.").videoUrl("https://videos.example.com/orm-intro-2.mp4").orderIndex(2).durationMinutes(25).build());
        lessons.add(Lesson.builder().module(modules.get(0)).title("Setting Up Hibernate").content("Configuring Hibernate in a Spring Boot project.").videoUrl("https://videos.example.com/orm-intro-3.mp4").orderIndex(3).durationMinutes(35).build());

        // Module 1: Entity Mapping
        lessons.add(Lesson.builder().module(modules.get(1)).title("Basic Entity Annotations").content("@Entity, @Table, @Id, @GeneratedValue annotations.").videoUrl("https://videos.example.com/entity-1.mp4").orderIndex(1).durationMinutes(40).build());
        lessons.add(Lesson.builder().module(modules.get(1)).title("Column Mappings").content("@Column, @Temporal, @Enumerated, @Lob.").videoUrl("https://videos.example.com/entity-2.mp4").orderIndex(2).durationMinutes(35).build());
        lessons.add(Lesson.builder().module(modules.get(1)).title("Inheritance Strategies").content("SINGLE_TABLE, JOINED, TABLE_PER_CLASS mapping.").videoUrl("https://videos.example.com/entity-3.mp4").orderIndex(3).durationMinutes(45).build());

        // Module 2: Relationships
        lessons.add(Lesson.builder().module(modules.get(2)).title("OneToOne Relationships").content("One-to-one with shared and separate keys.").videoUrl("https://videos.example.com/rel-1.mp4").orderIndex(1).durationMinutes(30).build());
        lessons.add(Lesson.builder().module(modules.get(2)).title("OneToMany and ManyToOne").content("Bidirectional relationships.").videoUrl("https://videos.example.com/rel-2.mp4").orderIndex(2).durationMinutes(40).build());
        lessons.add(Lesson.builder().module(modules.get(2)).title("ManyToMany Relationships").content("Join tables and best practices.").videoUrl("https://videos.example.com/rel-3.mp4").orderIndex(3).durationMinutes(35).build());

        // Module 3: JPQL
        lessons.add(Lesson.builder().module(modules.get(3)).title("JPQL Basics").content("JPQL syntax and structure.").videoUrl("https://videos.example.com/jpql-1.mp4").orderIndex(1).durationMinutes(35).build());
        lessons.add(Lesson.builder().module(modules.get(3)).title("Joins and Fetch Joins").content("Avoiding N+1 problems.").videoUrl("https://videos.example.com/jpql-2.mp4").orderIndex(2).durationMinutes(40).build());
        lessons.add(Lesson.builder().module(modules.get(3)).title("Criteria API").content("Type-safe queries.").videoUrl("https://videos.example.com/jpql-3.mp4").orderIndex(3).durationMinutes(45).build());

        // Module 4: Spring Data Repositories
        lessons.add(Lesson.builder().module(modules.get(4)).title("Repository Interfaces").content("JpaRepository, CrudRepository.").videoUrl("https://videos.example.com/sdr-1.mp4").orderIndex(1).durationMinutes(30).build());
        lessons.add(Lesson.builder().module(modules.get(4)).title("Query Methods").content("Derived queries and @Query.").videoUrl("https://videos.example.com/sdr-2.mp4").orderIndex(2).durationMinutes(35).build());
        lessons.add(Lesson.builder().module(modules.get(4)).title("Custom Implementations").content("Custom repository methods.").videoUrl("https://videos.example.com/sdr-3.mp4").orderIndex(3).durationMinutes(40).build());

        // Module 7: Advanced SQL
        lessons.add(Lesson.builder().module(modules.get(7)).title("Window Functions").content("ROW_NUMBER, RANK, DENSE_RANK.").videoUrl("https://videos.example.com/sql-1.mp4").orderIndex(1).durationMinutes(45).build());
        lessons.add(Lesson.builder().module(modules.get(7)).title("Common Table Expressions").content("CTEs and recursive CTEs.").videoUrl("https://videos.example.com/sql-2.mp4").orderIndex(2).durationMinutes(40).build());

        // Module 10: REST Fundamentals
        lessons.add(Lesson.builder().module(modules.get(10)).title("REST Architecture").content("RESTful constraints and best practices.").videoUrl("https://videos.example.com/rest-1.mp4").orderIndex(1).durationMinutes(35).build());
        lessons.add(Lesson.builder().module(modules.get(10)).title("HTTP Methods in Depth").content("GET, POST, PUT, PATCH, DELETE.").videoUrl("https://videos.example.com/rest-2.mp4").orderIndex(2).durationMinutes(30).build());
        lessons.add(Lesson.builder().module(modules.get(10)).title("Status Codes").content("HTTP status codes in REST APIs.").videoUrl("https://videos.example.com/rest-3.mp4").orderIndex(3).durationMinutes(25).build());

        return lessonRepository.saveAll(lessons);
    }

    private List<Assignment> createAssignments(List<Lesson> lessons) {
        log.info("Creating assignments...");
        List<Assignment> assignments = new ArrayList<>();

        assignments.add(Assignment.builder().lesson(lessons.get(2)).title("Hibernate Setup Project").description("Create a Spring Boot project with Hibernate configured.").dueDate(LocalDateTime.now().plusDays(7)).maxScore(100).build());
        assignments.add(Assignment.builder().lesson(lessons.get(5)).title("Entity Inheritance Exercise").description("Implement a class hierarchy using JOINED inheritance.").dueDate(LocalDateTime.now().plusDays(10)).maxScore(100).build());
        assignments.add(Assignment.builder().lesson(lessons.get(8)).title("ManyToMany Implementation").description("Implement ManyToMany between Course and Tag.").dueDate(LocalDateTime.now().plusDays(14)).maxScore(100).build());
        assignments.add(Assignment.builder().lesson(lessons.get(11)).title("Complex Query Challenge").description("Write 5 JPQL queries using joins and aggregations.").dueDate(LocalDateTime.now().plusDays(7)).maxScore(100).build());
        assignments.add(Assignment.builder().lesson(lessons.get(14)).title("Custom Repository").description("Implement a custom repository with Specifications.").dueDate(LocalDateTime.now().plusDays(10)).maxScore(100).build());
        assignments.add(Assignment.builder().lesson(lessons.get(16)).title("CTE Practice").description("Solve 3 problems using CTEs in PostgreSQL.").dueDate(LocalDateTime.now().plusDays(7)).maxScore(100).build());
        assignments.add(Assignment.builder().lesson(lessons.get(19)).title("REST API Design").description("Design a REST API for a library system.").dueDate(LocalDateTime.now().plusDays(14)).maxScore(100).build());

        return assignmentRepository.saveAll(assignments);
    }

    private List<Quiz> createQuizzes(List<Module> modules) {
        log.info("Creating quizzes...");
        List<Quiz> quizzes = new ArrayList<>();

        quizzes.add(Quiz.builder().module(modules.get(0)).title("ORM Fundamentals Quiz").description("Test your understanding of ORM concepts.").timeLimitMinutes(15).passingScore(70).build());
        quizzes.add(Quiz.builder().module(modules.get(1)).title("Entity Mapping Quiz").description("Quiz on JPA annotations.").timeLimitMinutes(20).passingScore(70).build());
        quizzes.add(Quiz.builder().module(modules.get(2)).title("Relationships Quiz").description("Test your knowledge of JPA relationships.").timeLimitMinutes(20).passingScore(70).build());
        quizzes.add(Quiz.builder().module(modules.get(3)).title("JPQL Quiz").description("Quiz on JPQL and Criteria API.").timeLimitMinutes(25).passingScore(70).build());
        quizzes.add(Quiz.builder().module(modules.get(7)).title("Advanced SQL Quiz").description("Test your PostgreSQL knowledge.").timeLimitMinutes(30).passingScore(75).build());
        quizzes.add(Quiz.builder().module(modules.get(10)).title("REST Fundamentals Quiz").description("Quiz on REST architecture.").timeLimitMinutes(15).passingScore(70).build());

        return quizRepository.saveAll(quizzes);
    }

    private void createQuestionsAndOptions(List<Quiz> quizzes) {
        log.info("Creating questions and answer options...");

        // Quiz 0: ORM Fundamentals
        Question q1 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.getFirst())
                .text("What does ORM stand for?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(1)
                .orderIndex(1)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q1).text("Object-Relational Mapping").isCorrect(true).build(),
            AnswerOption.builder().question(q1).text("Object-Reference Model").isCorrect(false).build(),
            AnswerOption.builder().question(q1).text("Operational Resource Management").isCorrect(false).build(),
            AnswerOption.builder().question(q1).text("Object-Relation Module").isCorrect(false).build()
        ));

        Question q2 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.getFirst())
                .text("Which is NOT a benefit of ORM?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(1)
                .orderIndex(2)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q2).text("Automatic SQL generation").isCorrect(false).build(),
            AnswerOption.builder().question(q2).text("Direct memory access to DB files").isCorrect(true).build(),
            AnswerOption.builder().question(q2).text("Database independence").isCorrect(false).build(),
            AnswerOption.builder().question(q2).text("Reduced boilerplate code").isCorrect(false).build()
        ));

        Question q3 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.getFirst())
                .text("What is the main purpose of EntityManager?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(2)
                .orderIndex(3)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q3).text("Managing entity lifecycle").isCorrect(true).build(),
            AnswerOption.builder().question(q3).text("Compiling Java code").isCorrect(false).build(),
            AnswerOption.builder().question(q3).text("Managing DB connections only").isCorrect(false).build(),
            AnswerOption.builder().question(q3).text("Creating database tables").isCorrect(false).build()
        ));

        Question q4 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.get(0))
                .text("Which annotation marks a JPA entity?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(1)
                .orderIndex(4)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q4).text("@Entity").isCorrect(true).build(),
            AnswerOption.builder().question(q4).text("@Table").isCorrect(false).build(),
            AnswerOption.builder().question(q4).text("@Persistent").isCorrect(false).build(),
            AnswerOption.builder().question(q4).text("@JpaEntity").isCorrect(false).build()
        ));

        // Quiz 1: Entity Mapping
        Question q5 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.get(1))
                .text("Which annotation specifies the primary key?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(1)
                .orderIndex(1)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q5).text("@Id").isCorrect(true).build(),
            AnswerOption.builder().question(q5).text("@PrimaryKey").isCorrect(false).build(),
            AnswerOption.builder().question(q5).text("@Key").isCorrect(false).build(),
            AnswerOption.builder().question(q5).text("@Identifier").isCorrect(false).build()
        ));

        Question q6 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.get(1))
                .text("Default fetch type for @ManyToOne?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(2)
                .orderIndex(2)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q6).text("EAGER").isCorrect(true).build(),
            AnswerOption.builder().question(q6).text("LAZY").isCorrect(false).build(),
            AnswerOption.builder().question(q6).text("NONE").isCorrect(false).build(),
            AnswerOption.builder().question(q6).text("DEFAULT").isCorrect(false).build()
        ));

        Question q7 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.get(1))
                .text("Which strategy creates a single table?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(2)
                .orderIndex(3)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q7).text("SINGLE_TABLE").isCorrect(true).build(),
            AnswerOption.builder().question(q7).text("JOINED").isCorrect(false).build(),
            AnswerOption.builder().question(q7).text("TABLE_PER_CLASS").isCorrect(false).build(),
            AnswerOption.builder().question(q7).text("MAPPED_SUPERCLASS").isCorrect(false).build()
        ));

        // Quiz 2: Relationships
        Question q8 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.get(2))
                .text("Which side is the owning side in bidirectional?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(2)
                .orderIndex(1)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q8).text("The side with foreign key").isCorrect(true).build(),
            AnswerOption.builder().question(q8).text("The side with collection").isCorrect(false).build(),
            AnswerOption.builder().question(q8).text("Both sides equally").isCorrect(false).build(),
            AnswerOption.builder().question(q8).text("The parent entity").isCorrect(false).build()
        ));

        Question q9 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.get(2))
                .text("Purpose of mappedBy attribute?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(2)
                .orderIndex(2)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q9).text("Indicates inverse side").isCorrect(true).build(),
            AnswerOption.builder().question(q9).text("Maps table name").isCorrect(false).build(),
            AnswerOption.builder().question(q9).text("Creates foreign key").isCorrect(false).build(),
            AnswerOption.builder().question(q9).text("Enables lazy loading").isCorrect(false).build()
        ));

        // Quiz 4: Advanced SQL
        Question q10 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.get(4))
                .text("Which function returns row number?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(1)
                .orderIndex(1)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q10).text("ROW_NUMBER()").isCorrect(true).build(),
            AnswerOption.builder().question(q10).text("RANK()").isCorrect(false).build(),
            AnswerOption.builder().question(q10).text("COUNT()").isCorrect(false).build(),
            AnswerOption.builder().question(q10).text("INDEX()").isCorrect(false).build()
        ));

        Question q11 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.get(4))
                .text("What does CTE stand for?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(1)
                .orderIndex(2)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q11).text("Common Table Expression").isCorrect(true).build(),
            AnswerOption.builder().question(q11).text("Computed Temporary Entity").isCorrect(false).build(),
            AnswerOption.builder().question(q11).text("Cached Table Extension").isCorrect(false).build(),
            AnswerOption.builder().question(q11).text("Complex Transaction Engine").isCorrect(false).build()
        ));

        // Quiz 5: REST Fundamentals
        Question q12 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.get(5))
                .text("Which HTTP method is idempotent?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(1)
                .orderIndex(1)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q12).text("PUT").isCorrect(true).build(),
            AnswerOption.builder().question(q12).text("POST").isCorrect(false).build(),
            AnswerOption.builder().question(q12).text("PATCH (always)").isCorrect(false).build(),
            AnswerOption.builder().question(q12).text("None of the above").isCorrect(false).build()
        ));

        Question q13 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.get(5))
                .text("Status code for resource created?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(1)
                .orderIndex(2)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q13).text("201 Created").isCorrect(true).build(),
            AnswerOption.builder().question(q13).text("200 OK").isCorrect(false).build(),
            AnswerOption.builder().question(q13).text("204 No Content").isCorrect(false).build(),
            AnswerOption.builder().question(q13).text("202 Accepted").isCorrect(false).build()
        ));

        Question q14 = questionRepository.save(
            Question.builder()
                .quiz(quizzes.get(5))
                .text("What does REST stand for?")
                .type(QuestionType.SINGLE_CHOICE)
                .points(1)
                .orderIndex(3)
                .build()
        );
        answerOptionRepository.saveAll(List.of(
            AnswerOption.builder().question(q14).text("Representational State Transfer").isCorrect(true).build(),
            AnswerOption.builder().question(q14).text("Remote Service Technology").isCorrect(false).build(),
            AnswerOption.builder().question(q14).text("Resource State Transmission").isCorrect(false).build(),
            AnswerOption.builder().question(q14).text("Request-Response State Transfer").isCorrect(false).build()
        ));
    }

    private void createEnrollments(List<Student> students, List<Course> courses) {
        log.info("Creating enrollments...");
        List<Enrollment> enrollments = new ArrayList<>();

        enrollments.add(Enrollment.builder().student(students.get(0)).course(courses.get(0)).status(EnrollmentStatus.ACTIVE).progress(75).enrollmentDate(LocalDate.now().minusDays(30)).build());
        enrollments.add(Enrollment.builder().student(students.get(0)).course(courses.get(2)).status(EnrollmentStatus.ACTIVE).progress(40).enrollmentDate(LocalDate.now().minusDays(20)).build());
        enrollments.add(Enrollment.builder().student(students.get(1)).course(courses.get(0)).status(EnrollmentStatus.ACTIVE).progress(90).enrollmentDate(LocalDate.now().minusDays(45)).build());
        enrollments.add(Enrollment.builder().student(students.get(1)).course(courses.get(3)).status(EnrollmentStatus.ACTIVE).progress(25).enrollmentDate(LocalDate.now().minusDays(10)).build());
        enrollments.add(Enrollment.builder().student(students.get(2)).course(courses.get(0)).status(EnrollmentStatus.COMPLETED).progress(100).enrollmentDate(LocalDate.now().minusDays(90)).completionDate(LocalDate.now().minusDays(30)).build());
        enrollments.add(Enrollment.builder().student(students.get(2)).course(courses.get(1)).status(EnrollmentStatus.ACTIVE).progress(60).enrollmentDate(LocalDate.now().minusDays(30)).build());
        enrollments.add(Enrollment.builder().student(students.get(3)).course(courses.get(2)).status(EnrollmentStatus.ACTIVE).progress(55).enrollmentDate(LocalDate.now().minusDays(25)).build());
        enrollments.add(Enrollment.builder().student(students.get(3)).course(courses.get(3)).status(EnrollmentStatus.DROPPED).progress(15).enrollmentDate(LocalDate.now().minusDays(40)).build());
        enrollments.add(Enrollment.builder().student(students.get(4)).course(courses.get(0)).status(EnrollmentStatus.ACTIVE).progress(10).enrollmentDate(LocalDate.now().minusDays(5)).build());
        enrollments.add(Enrollment.builder().student(students.get(4)).course(courses.get(3)).status(EnrollmentStatus.ACTIVE).progress(5).enrollmentDate(LocalDate.now().minusDays(3)).build());

        enrollmentRepository.saveAll(enrollments);
    }

    private void createSubmissions(List<Assignment> assignments, List<Student> students) {
        log.info("Creating submissions...");

        Submission sub1 = Submission.builder().assignment(assignments.get(0)).student(students.get(0)).content("GitHub: https://github.com/anna/hibernate-setup").submittedAt(LocalDateTime.now().minusDays(25)).score(95).feedback("Excellent work!").status(SubmissionStatus.GRADED).gradedAt(LocalDateTime.now().minusDays(24)).build();
        Submission sub2 = Submission.builder().assignment(assignments.get(0)).student(students.get(1)).content("Repository: https://github.com/dmitry/jpa-config").submittedAt(LocalDateTime.now().minusDays(30)).score(88).feedback("Good job!").status(SubmissionStatus.GRADED).gradedAt(LocalDateTime.now().minusDays(28)).build();
        Submission sub3 = Submission.builder().assignment(assignments.get(1)).student(students.get(0)).content("Implemented User, Student, Teacher hierarchy.").submittedAt(LocalDateTime.now().minusDays(20)).score(92).feedback("Correct implementation.").status(SubmissionStatus.GRADED).gradedAt(LocalDateTime.now().minusDays(18)).build();
        Submission sub4 = Submission.builder().assignment(assignments.get(1)).student(students.get(2)).content("Entity inheritance with JOINED strategy.").submittedAt(LocalDateTime.now().minusDays(60)).score(100).feedback("Perfect!").status(SubmissionStatus.GRADED).gradedAt(LocalDateTime.now().minusDays(58)).build();
        Submission sub5 = Submission.builder().assignment(assignments.get(2)).student(students.get(2)).content("ManyToMany implementation.").submittedAt(LocalDateTime.now().minusDays(50)).score(98).feedback("Excellent work!").status(SubmissionStatus.GRADED).gradedAt(LocalDateTime.now().minusDays(48)).build();
        Submission sub6 = Submission.builder().assignment(assignments.get(3)).student(students.get(1)).content("JPQL queries submitted.").submittedAt(LocalDateTime.now().minusDays(5)).status(SubmissionStatus.SUBMITTED).build();
        Submission sub7 = Submission.builder().assignment(assignments.get(5)).student(students.get(3)).content("CTE solutions.").submittedAt(LocalDateTime.now().minusDays(10)).score(85).feedback("Good work!").status(SubmissionStatus.GRADED).gradedAt(LocalDateTime.now().minusDays(8)).build();

        submissionRepository.saveAll(List.of(sub1, sub2, sub3, sub4, sub5, sub6, sub7));
    }

    private void createQuizSubmissions(List<Quiz> quizzes, List<Student> students) {
        log.info("Creating quiz submissions...");

        quizSubmissionRepository.saveAll(List.of(
            QuizSubmission.builder().quiz(quizzes.get(0)).student(students.get(0)).score(4).maxScore(5).percentage(80.0).passed(true).takenAt(LocalDateTime.now().minusDays(28)).timeSpentSeconds(720).build(),
            QuizSubmission.builder().quiz(quizzes.get(0)).student(students.get(1)).score(5).maxScore(5).percentage(100.0).passed(true).takenAt(LocalDateTime.now().minusDays(40)).timeSpentSeconds(600).build(),
            QuizSubmission.builder().quiz(quizzes.get(0)).student(students.get(2)).score(5).maxScore(5).percentage(100.0).passed(true).takenAt(LocalDateTime.now().minusDays(85)).timeSpentSeconds(540).build(),
            QuizSubmission.builder().quiz(quizzes.get(1)).student(students.get(0)).score(5).maxScore(6).percentage(83.3).passed(true).takenAt(LocalDateTime.now().minusDays(22)).timeSpentSeconds(900).build(),
            QuizSubmission.builder().quiz(quizzes.get(1)).student(students.get(1)).score(6).maxScore(6).percentage(100.0).passed(true).takenAt(LocalDateTime.now().minusDays(35)).timeSpentSeconds(780).build(),
            QuizSubmission.builder().quiz(quizzes.get(1)).student(students.get(2)).score(6).maxScore(6).percentage(100.0).passed(true).takenAt(LocalDateTime.now().minusDays(75)).timeSpentSeconds(660).build(),
            QuizSubmission.builder().quiz(quizzes.get(2)).student(students.get(0)).score(4).maxScore(4).percentage(100.0).passed(true).takenAt(LocalDateTime.now().minusDays(15)).timeSpentSeconds(1020).build(),
            QuizSubmission.builder().quiz(quizzes.get(2)).student(students.get(2)).score(4).maxScore(4).percentage(100.0).passed(true).takenAt(LocalDateTime.now().minusDays(65)).timeSpentSeconds(840).build(),
            QuizSubmission.builder().quiz(quizzes.get(4)).student(students.get(3)).score(2).maxScore(2).percentage(100.0).passed(true).takenAt(LocalDateTime.now().minusDays(18)).timeSpentSeconds(1200).build(),
            QuizSubmission.builder().quiz(quizzes.get(5)).student(students.get(1)).score(2).maxScore(3).percentage(66.7).passed(false).takenAt(LocalDateTime.now().minusDays(8)).timeSpentSeconds(480).build(),
            QuizSubmission.builder().quiz(quizzes.get(5)).student(students.get(4)).score(3).maxScore(3).percentage(100.0).passed(true).takenAt(LocalDateTime.now().minusDays(2)).timeSpentSeconds(420).build()
        ));
    }

    private void createCertificates(List<Student> students, List<Course> courses) {
        log.info("Creating certificates...");
        certificateRepository.save(Certificate.builder().student(students.get(2)).course(courses.getFirst()).certificateNumber("CERT-2024-001-HJF").issueDate(LocalDate.now().minusDays(30)).finalGrade(98.0).build());
    }

    private void createCourseReviews(List<Course> courses, List<Student> students) {
        log.info("Creating course reviews...");
        courseReviewRepository.saveAll(List.of(
            CourseReview.builder().course(courses.get(0)).student(students.get(2)).rating(5).comment("Excellent course! Very clear explanations.").build(),
            CourseReview.builder().course(courses.get(0)).student(students.get(0)).rating(4).comment("Very informative. More exercises would be nice.").build(),
            CourseReview.builder().course(courses.get(2)).student(students.get(3)).rating(4).comment("Good PostgreSQL coverage.").build(),
            CourseReview.builder().course(courses.get(3)).student(students.get(1)).rating(5).comment("Best REST API course!").build()
        ));
    }

    private void createNotifications(List<Student> students) {
        log.info("Creating notifications...");
        notificationRepository.saveAll(List.of(
            Notification.builder().user(students.get(0)).title("Assignment Graded").message("Score: 95/100").isRead(true).readAt(LocalDateTime.now().minusDays(23)).build(),
            Notification.builder().user(students.get(0)).title("New Assignment").message("Entity Inheritance Exercise is available.").isRead(true).readAt(LocalDateTime.now().minusDays(21)).build(),
            Notification.builder().user(students.get(0)).title("Quiz Available").message("JPQL Quiz is now available.").isRead(false).build(),
            Notification.builder().user(students.get(1)).title("Enrollment Confirmed").message("Enrolled in REST APIs course.").isRead(true).readAt(LocalDateTime.now().minusDays(9)).build(),
            Notification.builder().user(students.get(1)).title("Assignment Due Soon").message("Complex Query Challenge due in 2 days.").isRead(false).build(),
            Notification.builder().user(students.get(2)).title("Certificate Issued").message("Your certificate is ready!").isRead(true).readAt(LocalDateTime.now().minusDays(29)).build(),
            Notification.builder().user(students.get(2)).title("Course Recommendation").message("Try Advanced Spring Data JPA.").isRead(false).build(),
            Notification.builder().user(students.get(3)).title("Submission Feedback").message("CTE Practice has been reviewed.").isRead(true).readAt(LocalDateTime.now().minusDays(7)).build(),
            Notification.builder().user(students.get(4)).title("Welcome").message("Welcome to ORM Learning Platform!").isRead(true).readAt(LocalDateTime.now().minusDays(4)).build(),
            Notification.builder().user(students.get(4)).title("Progress Update").message("10% completed!").isRead(false).build()
        ));
    }

    private void logStatistics() {
        log.info("=== Data Statistics ===");
        log.info("Categories: {}", categoryRepository.count());
        log.info("Tags: {}", tagRepository.count());
        log.info("Teachers: {}", teacherRepository.count());
        log.info("Students: {}", studentRepository.count());
        log.info("Admins: {}", adminRepository.count());
        log.info("Profiles: {}", profileRepository.count());
        log.info("Courses: {}", courseRepository.count());
        log.info("Modules: {}", moduleRepository.count());
        log.info("Lessons: {}", lessonRepository.count());
        log.info("Assignments: {}", assignmentRepository.count());
        log.info("Quizzes: {}", quizRepository.count());
        log.info("Questions: {}", questionRepository.count());
        log.info("Answer Options: {}", answerOptionRepository.count());
        log.info("Enrollments: {}", enrollmentRepository.count());
        log.info("Submissions: {}", submissionRepository.count());
        log.info("Quiz Submissions: {}", quizSubmissionRepository.count());
        log.info("Certificates: {}", certificateRepository.count());
        log.info("Course Reviews: {}", courseReviewRepository.count());
        log.info("Notifications: {}", notificationRepository.count());
        log.info("========================");
    }
}
