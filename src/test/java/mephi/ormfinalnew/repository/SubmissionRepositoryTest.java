package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.BaseH2Test;
import mephi.ormfinalnew.entity.*;
import mephi.ormfinalnew.entity.Module;
import mephi.ormfinalnew.entity.enums.SubmissionStatus;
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
class SubmissionRepositoryTest extends BaseH2Test {
    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private LessonRepository lessonRepository;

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
    private Assignment assignment1;
    private Assignment assignment2;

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

        Module module = Module.builder()
            .title("Test Module")
            .description("Module description")
            .orderIndex(1)
            .course(course)
            .build();
        module = moduleRepository.save(module);

        Lesson lesson1 = Lesson.builder()
            .title("Lesson 1")
            .content("Content 1")
            .orderIndex(1)
            .module(module)
            .build();
        lesson1 = lessonRepository.save(lesson1);

        Lesson lesson2 = Lesson.builder()
            .title("Lesson 2")
            .content("Content 2")
            .orderIndex(2)
            .module(module)
            .build();
        lesson2 = lessonRepository.save(lesson2);

        assignment1 = Assignment.builder()
            .title("Assignment 1")
            .description("First assignment")
            .lesson(lesson1)
            .dueDate(LocalDateTime.now().plusDays(7))
            .maxScore(100)
            .build();
        assignment1 = assignmentRepository.save(assignment1);

        assignment2 = Assignment.builder()
            .title("Assignment 2")
            .description("Second assignment")
            .lesson(lesson2)
            .dueDate(LocalDateTime.now().plusDays(14))
            .maxScore(100)
            .build();
        assignment2 = assignmentRepository.save(assignment2);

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
    @DisplayName("Should create submission")
    void shouldCreateSubmission() {
        Submission submission = Submission.builder()
            .student(student1)
            .assignment(assignment1)
            .content("My solution code")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.SUBMITTED)
            .build();

        Submission saved = submissionRepository.save(submission);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getContent()).isEqualTo("My solution code");
        assertThat(saved.getStatus()).isEqualTo(SubmissionStatus.SUBMITTED);
    }

    @Test
    @Order(2)
    @DisplayName("Should find submission by student and assignment")
    void shouldFindByStudentAndAssignment()
    {
        Submission submission = Submission.builder()
            .student(student1)
            .assignment(assignment1)
            .content("Solution")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.SUBMITTED)
            .build();
        submissionRepository.save(submission);

        Optional<Submission> found = submissionRepository.findByStudentIdAndAssignmentId(
            student1.getId(), assignment1.getId()
        );

        assertThat(found).isPresent();
        assertThat(found.get().getContent()).isEqualTo("Solution");
    }

    @Test
    @Order(3)
    @DisplayName("Should check if submission exists")
    void shouldCheckExistsByStudentAndAssignment() {
        Submission submission = Submission.builder()
            .student(student1)
            .assignment(assignment1)
            .content("Solution")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.SUBMITTED)
            .build();
        submissionRepository.save(submission);

        boolean exists = submissionRepository.existsByStudentIdAndAssignmentId(
            student1.getId(), assignment1.getId()
        );
        boolean notExists = submissionRepository.existsByStudentIdAndAssignmentId(
            student2.getId(), assignment1.getId()
        );

        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    @Order(4)
    @DisplayName("Should find submissions by student ID")
    void shouldFindByStudentId() {
        Submission s1 = Submission.builder()
            .student(student1)
            .assignment(assignment1)
            .content("Solution 1")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.SUBMITTED)
            .build();

        Submission s2 = Submission.builder()
            .student(student1)
            .assignment(assignment2)
            .content("Solution 2")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.GRADED)
            .score(85)
            .build();

        submissionRepository.saveAll(List.of(s1, s2));

        List<Submission> submissions = submissionRepository.findByStudentId(student1.getId());

        assertThat(submissions).hasSize(2);
    }

    @Test
    @Order(5)
    @DisplayName("Should find submissions by assignment ID")
    void shouldFindByAssignmentId() {
        Submission s1 = Submission.builder()
            .student(student1)
            .assignment(assignment1)
            .content("Solution from student 1")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.SUBMITTED)
            .build();

        Submission s2 = Submission.builder()
            .student(student2)
            .assignment(assignment1)
            .content("Solution from student 2")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.SUBMITTED)
            .build();

        submissionRepository.saveAll(List.of(s1, s2));

        List<Submission> submissions = submissionRepository.findByAssignmentId(assignment1.getId());

        assertThat(submissions).hasSize(2);
    }

    @Test
    @Order(6)
    @DisplayName("Should find submissions by status")
    void shouldFindByStatus() {
        Submission submitted = Submission.builder()
            .student(student1)
            .assignment(assignment1)
            .content("Pending review")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.SUBMITTED)
            .build();

        Submission graded = Submission.builder()
            .student(student2)
            .assignment(assignment1)
            .content("Graded submission")
            .submittedAt(LocalDateTime.now().minusDays(1))
            .status(SubmissionStatus.GRADED)
            .score(90)
            .feedback("Great work!")
            .gradedAt(LocalDateTime.now())
            .build();

        submissionRepository.saveAll(List.of(submitted, graded));

        List<Submission> submittedList = submissionRepository.findByStatus(SubmissionStatus.SUBMITTED);
        List<Submission> gradedList = submissionRepository.findByStatus(SubmissionStatus.GRADED);

        assertThat(submittedList).hasSize(1);
        assertThat(gradedList).hasSize(1);
    }

    @Test
    @Order(7)
    @DisplayName("Should grade submission")
    void shouldGradeSubmission() {
        Submission submission = Submission.builder()
            .student(student1)
            .assignment(assignment1)
            .content("Solution")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.SUBMITTED)
            .build();
        Submission saved = submissionRepository.save(submission);

        saved.setScore(95);
        saved.setFeedback("Excellent work!");
        saved.setStatus(SubmissionStatus.GRADED);
        saved.setGradedAt(LocalDateTime.now());
        Submission graded = submissionRepository.save(saved);

        assertThat(graded.getScore()).isEqualTo(95);
        assertThat(graded.getFeedback()).isEqualTo("Excellent work!");
        assertThat(graded.getStatus()).isEqualTo(SubmissionStatus.GRADED);
        assertThat(graded.getGradedAt()).isNotNull();
    }

    @Test
    @Order(8)
    @DisplayName("Should calculate average score by assignment")
    void shouldCalculateAverageScore() {
        Submission s1 = Submission.builder()
            .student(student1)
            .assignment(assignment1)
            .content("Solution 1")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.GRADED)
            .score(80)
            .build();

        Submission s2 = Submission.builder()
            .student(student2)
            .assignment(assignment1)
            .content("Solution 2")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.GRADED)
            .score(100)
            .build();

        submissionRepository.saveAll(List.of(s1, s2));

        Optional<Double> average = submissionRepository.findAverageScoreByAssignmentId(assignment1.getId());

        assertThat(average).isPresent();
        assertThat(average.get()).isEqualTo(90.0);
    }

    @Test
    @Order(9)
    @DisplayName("Should find pending review submissions")
    void shouldFindPendingReview() {
        Submission pending = Submission.builder()
            .student(student1)
            .assignment(assignment1)
            .content("Needs review")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.SUBMITTED)
            .build();

        Submission graded = Submission.builder()
            .student(student2)
            .assignment(assignment1)
            .content("Already graded")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.GRADED)
            .score(88)
            .build();

        submissionRepository.saveAll(List.of(pending, graded));

        List<Submission> pendingList = submissionRepository.findPendingReview();

        assertThat(pendingList).hasSize(1);
        assertThat(pendingList.getFirst().getContent()).isEqualTo("Needs review");
    }

    @Test
    @Order(10)
    @DisplayName("Should delete submission")
    void shouldDeleteSubmission() {
        Submission submission = Submission.builder()
            .student(student1)
            .assignment(assignment1)
            .content("To delete")
            .submittedAt(LocalDateTime.now())
            .status(SubmissionStatus.SUBMITTED)
            .build();
        Submission saved = submissionRepository.save(submission);
        Long id = saved.getId();

        submissionRepository.deleteById(id);

        Optional<Submission> found = submissionRepository.findById(id);
        assertThat(found).isEmpty();
    }
}
