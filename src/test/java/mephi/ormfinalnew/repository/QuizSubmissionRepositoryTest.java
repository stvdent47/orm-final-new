package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.BaseH2Test;
import mephi.ormfinalnew.entity.*;
import mephi.ormfinalnew.entity.Module;
import mephi.ormfinalnew.entity.enums.UserRole;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class QuizSubmissionRepositoryTest extends BaseH2Test {
    @Autowired
    private QuizSubmissionRepository quizSubmissionRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Student student1;
    private Student student2;
    private Quiz quiz1;
    private Quiz quiz2;

    @BeforeEach
    void setUp() {
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);

        Teacher teacher = Teacher.builder()
            .name("Test Teacher")
            .email("teacher." + uniqueId + "@test.com")
            .password("password123")
            .role(UserRole.TEACHER)
            .department("CS")
            .build();
        teacher = teacherRepository.save(teacher);

        Category category = Category.builder()
            .name("Programming-" + uniqueId)
            .build();
        category = categoryRepository.save(category);

        Course course = Course.builder()
            .title("Test Course")
            .description("Course description")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();
        course = courseRepository.save(course);

        Module module1 = Module.builder()
            .title("Module 1")
            .description("First module")
            .orderIndex(1)
            .course(course)
            .build();
        module1 = moduleRepository.save(module1);

        Module module2 = Module.builder()
            .title("Module 2")
            .description("Second module")
            .orderIndex(2)
            .course(course)
            .build();
        module2 = moduleRepository.save(module2);

        quiz1 = Quiz.builder()
            .title("Quiz 1")
            .description("First quiz")
            .module(module1)
            .timeLimitMinutes(15)
            .passingScore(70)
            .build();
        quiz1 = quizRepository.save(quiz1);

        quiz2 = Quiz.builder()
            .title("Quiz 2")
            .description("Second quiz")
            .module(module2)
            .timeLimitMinutes(20)
            .passingScore(60)
            .build();
        quiz2 = quizRepository.save(quiz2);

        student1 = Student.builder()
            .name("Student One")
            .email("student1." + uniqueId + "@test.com")
            .password("password123")
            .role(UserRole.STUDENT)
            .studentNumber("STU-001-" + uniqueId)
            .enrollmentDate(LocalDate.of(2023, 9, 1))
            .build();
        student1 = studentRepository.save(student1);

        student2 = Student.builder()
            .name("Student Two")
            .email("student2." + uniqueId + "@test.com")
            .password("password123")
            .role(UserRole.STUDENT)
            .studentNumber("STU-002-" + uniqueId)
            .enrollmentDate(LocalDate.of(2023, 9, 1))
            .build();
        student2 = studentRepository.save(student2);
    }

    @Test
    @Order(1)
    @DisplayName("Should create quiz submission")
    void shouldCreateQuizSubmission() {
        QuizSubmission submission = QuizSubmission.builder()
            .student(student1)
            .quiz(quiz1)
            .score(8)
            .maxScore(10)
            .percentage(80.0)
            .passed(true)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(600)
            .build();

        QuizSubmission saved = quizSubmissionRepository.save(submission);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getScore()).isEqualTo(8);
        assertThat(saved.getPercentage()).isEqualTo(80.0);
        assertThat(saved.getPassed()).isTrue();
    }

    @Test
    @Order(2)
    @DisplayName("Should find submission by student and quiz")
    void shouldFindByStudentAndQuiz() {
        QuizSubmission submission = QuizSubmission.builder()
            .student(student1)
            .quiz(quiz1)
            .score(7)
            .maxScore(10)
            .percentage(70.0)
            .passed(true)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(720)
            .build();
        quizSubmissionRepository.save(submission);

        Optional<QuizSubmission> found = quizSubmissionRepository.findByStudentIdAndQuizId(
            student1.getId(), quiz1.getId()
        );

        assertThat(found).isPresent();
        assertThat(found.get().getPercentage()).isEqualTo(70.0);
    }

    @Test
    @Order(3)
    @DisplayName("Should check if submission exists")
    void shouldCheckExistsByStudentAndQuiz() {
        QuizSubmission submission = QuizSubmission.builder()
            .student(student1)
            .quiz(quiz1)
            .score(9)
            .maxScore(10)
            .percentage(90.0)
            .passed(true)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(500)
            .build();
        quizSubmissionRepository.save(submission);

        boolean exists = quizSubmissionRepository.existsByStudentIdAndQuizId(
            student1.getId(), quiz1.getId()
        );
        boolean notExists = quizSubmissionRepository.existsByStudentIdAndQuizId(
            student2.getId(), quiz1.getId()
        );

        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    @Order(4)
    @DisplayName("Should find submissions by student ID")
    void shouldFindByStudentId() {
        QuizSubmission qs1 = QuizSubmission.builder()
            .student(student1)
            .quiz(quiz1)
            .score(8)
            .maxScore(10)
            .percentage(80.0)
            .passed(true)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(600)
            .build();

        QuizSubmission qs2 = QuizSubmission.builder()
            .student(student1)
            .quiz(quiz2)
            .score(6)
            .maxScore(10)
            .percentage(60.0)
            .passed(true)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(800)
            .build();

        quizSubmissionRepository.saveAll(List.of(qs1, qs2));

        List<QuizSubmission> submissions = quizSubmissionRepository.findByStudentId(student1.getId());

        assertThat(submissions).hasSize(2);
    }

    @Test
    @Order(5)
    @DisplayName("Should find submissions by quiz ID")
    void shouldFindByQuizId() {
        QuizSubmission qs1 = QuizSubmission.builder()
            .student(student1)
            .quiz(quiz1)
            .score(8)
            .maxScore(10)
            .percentage(80.0)
            .passed(true)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(600)
            .build();

        QuizSubmission qs2 = QuizSubmission.builder()
            .student(student2)
            .quiz(quiz1)
            .score(5)
            .maxScore(10)
            .percentage(50.0)
            .passed(false)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(700)
            .build();

        quizSubmissionRepository.saveAll(List.of(qs1, qs2));

        List<QuizSubmission> submissions = quizSubmissionRepository.findByQuizId(quiz1.getId());

        assertThat(submissions).hasSize(2);
    }

    @Test
    @Order(6)
    @DisplayName("Should find passed and failed submissions")
    void shouldFindByPassedStatus() {
        QuizSubmission passed = QuizSubmission.builder()
            .student(student1)
            .quiz(quiz1)
            .score(8)
            .maxScore(10)
            .percentage(80.0)
            .passed(true)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(600)
            .build();

        QuizSubmission failed = QuizSubmission.builder()
            .student(student1)
            .quiz(quiz2)
            .score(4)
            .maxScore(10)
            .percentage(40.0)
            .passed(false)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(900)
            .build();

        quizSubmissionRepository.saveAll(List.of(passed, failed));

        List<QuizSubmission> passedList = quizSubmissionRepository.findByStudentIdAndPassed(
            student1.getId(), true
        );
        List<QuizSubmission> failedList = quizSubmissionRepository.findByStudentIdAndPassed(
            student1.getId(), false
        );

        assertThat(passedList).hasSize(1);
        assertThat(failedList).hasSize(1);
    }

    @Test
    @Order(7)
    @DisplayName("Should calculate average percentage by quiz")
    void shouldCalculateAveragePercentage() {
        QuizSubmission qs1 = QuizSubmission.builder()
            .student(student1)
            .quiz(quiz1)
            .score(8)
            .maxScore(10)
            .percentage(80.0)
            .passed(true)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(600)
            .build();

        QuizSubmission qs2 = QuizSubmission.builder()
            .student(student2)
            .quiz(quiz1)
            .score(6)
            .maxScore(10)
            .percentage(60.0)
            .passed(false)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(700)
            .build();

        quizSubmissionRepository.saveAll(List.of(qs1, qs2));

        Optional<Double> average = quizSubmissionRepository.findAveragePercentageByQuizId(quiz1.getId());

        assertThat(average).isPresent();
        assertThat(average.get()).isEqualTo(70.0);
    }

    @Test
    @Order(8)
    @DisplayName("Should count passed submissions by quiz")
    void shouldCountPassedByQuiz() {
        QuizSubmission passed1 = QuizSubmission.builder()
            .student(student1)
            .quiz(quiz1)
            .score(8)
            .maxScore(10)
            .percentage(80.0)
            .passed(true)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(600)
            .build();

        QuizSubmission failed = QuizSubmission.builder()
            .student(student2)
            .quiz(quiz1)
            .score(5)
            .maxScore(10)
            .percentage(50.0)
            .passed(false)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(700)
            .build();

        quizSubmissionRepository.saveAll(List.of(passed1, failed));

        long passedCount = quizSubmissionRepository.countPassedByQuizId(quiz1.getId());

        assertThat(passedCount).isEqualTo(1);
    }

    @Test
    @Order(9)
    @DisplayName("Should count submissions by student")
    void shouldCountByStudent() {
        QuizSubmission qs1 = QuizSubmission.builder()
            .student(student1)
            .quiz(quiz1)
            .score(7)
            .maxScore(10)
            .percentage(70.0)
            .passed(true)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(600)
            .build();

        QuizSubmission qs2 = QuizSubmission.builder()
            .student(student1)
            .quiz(quiz2)
            .score(8)
            .maxScore(10)
            .percentage(80.0)
            .passed(true)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(500)
            .build();

        quizSubmissionRepository.saveAll(List.of(qs1, qs2));

        long count = quizSubmissionRepository.countByStudentId(student1.getId());

        assertThat(count).isEqualTo(2);
    }

    @Test
    @Order(10)
    @DisplayName("Should delete quiz submission")
    void shouldDeleteQuizSubmission() {
        QuizSubmission submission = QuizSubmission.builder()
            .student(student1)
            .quiz(quiz1)
            .score(6)
            .maxScore(10)
            .percentage(60.0)
            .passed(false)
            .takenAt(LocalDateTime.now())
            .timeSpentSeconds(800)
            .build();
        QuizSubmission saved = quizSubmissionRepository.save(submission);
        Long id = saved.getId();

        quizSubmissionRepository.deleteById(id);

        Optional<QuizSubmission> found = quizSubmissionRepository.findById(id);
        assertThat(found).isEmpty();
    }
}
