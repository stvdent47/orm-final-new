package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.BaseH2Test;
import mephi.ormfinalnew.entity.*;
import mephi.ormfinalnew.entity.enums.EnrollmentStatus;
import mephi.ormfinalnew.entity.enums.UserRole;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EnrollmentRepositoryTest extends BaseH2Test {
    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Student student1;
    private Student student2;
    private Course course1;
    private Course course2;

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
            .description("Programming courses")
            .build();
        category = categoryRepository.save(category);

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

        course1 = Course.builder()
            .title("Course One")
            .description("First course")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();
        course1 = courseRepository.save(course1);

        course2 = Course.builder()
            .title("Course Two")
            .description("Second course")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();
        course2 = courseRepository.save(course2);
    }

    @Test
    @Order(1)
    @DisplayName("Should create enrollment")
    void shouldCreateEnrollment() {
        Enrollment enrollment = Enrollment.builder()
            .student(student1)
            .course(course1)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(0)
            .build();

        Enrollment saved = enrollmentRepository.save(enrollment);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStudent().getId()).isEqualTo(student1.getId());
        assertThat(saved.getCourse().getId()).isEqualTo(course1.getId());
        assertThat(saved.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
    }

    @Test
    @Order(2)
    @DisplayName("Should find enrollment by student and course")
    void shouldFindByStudentIdAndCourseId() {
        Enrollment enrollment = Enrollment.builder()
            .student(student1)
            .course(course1)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(50)
            .build();
        enrollmentRepository.save(enrollment);

        Optional<Enrollment> found = enrollmentRepository.findByStudentIdAndCourseId(
            student1.getId(), course1.getId()
        );

        assertThat(found).isPresent();
        assertThat(found.get().getProgress()).isEqualTo(50);
    }

    @Test
    @Order(3)
    @DisplayName("Should check if enrollment exists")
    void shouldCheckExistsByStudentAndCourse() {
        Enrollment enrollment = Enrollment.builder()
            .student(student1)
            .course(course1)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(0)
            .build();
        enrollmentRepository.save(enrollment);

        boolean exists = enrollmentRepository.existsByStudentIdAndCourseId(
            student1.getId(), course1.getId()
        );
        boolean notExists = enrollmentRepository.existsByStudentIdAndCourseId(
            student2.getId(), course1.getId()
        );

        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    @Order(4)
    @DisplayName("Should prevent duplicate enrollment")
    void shouldPreventDuplicateEnrollment() {
        Enrollment enrollment1 = Enrollment.builder()
            .student(student1)
            .course(course1)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(0)
            .build();
        enrollmentRepository.save(enrollment1);

        Enrollment duplicate = Enrollment.builder()
            .student(student1)
            .course(course1)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(10)
            .build();

        assertThatThrownBy(() -> enrollmentRepository.saveAndFlush(duplicate))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @Order(5)
    @DisplayName("Should find enrollments by student ID")
    void shouldFindByStudentId() {
        Enrollment e1 = Enrollment.builder()
            .student(student1)
            .course(course1)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(25)
            .build();

        Enrollment e2 = Enrollment.builder()
            .student(student1)
            .course(course2)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(50)
            .build();

        enrollmentRepository.saveAll(List.of(e1, e2));

        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(student1.getId());

        assertThat(enrollments).hasSize(2);
    }

    @Test
    @Order(6)
    @DisplayName("Should find enrollments by course ID")
    void shouldFindByCourseId() {
        Enrollment e1 = Enrollment.builder()
            .student(student1)
            .course(course1)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(30)
            .build();

        Enrollment e2 = Enrollment.builder()
            .student(student2)
            .course(course1)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(60)
            .build();

        enrollmentRepository.saveAll(List.of(e1, e2));

        List<Enrollment> enrollments = enrollmentRepository.findByCourseId(course1.getId());

        assertThat(enrollments).hasSize(2);
    }

    @Test
    @Order(7)
    @DisplayName("Should find enrollments by status")
    void shouldFindByStatus() {
        Enrollment active = Enrollment.builder()
            .student(student1)
            .course(course1)
            .enrollmentDate(LocalDate.now().minusDays(30))
            .status(EnrollmentStatus.ACTIVE)
            .progress(80)
            .build();

        Enrollment completed = Enrollment.builder()
            .student(student2)
            .course(course1)
            .enrollmentDate(LocalDate.now().minusDays(60))
            .status(EnrollmentStatus.COMPLETED)
            .progress(100)
            .completionDate(LocalDate.now())
            .build();

        enrollmentRepository.saveAll(List.of(active, completed));

        List<Enrollment> activeEnrollments = enrollmentRepository.findByStatus(EnrollmentStatus.ACTIVE);
        List<Enrollment> completedEnrollments = enrollmentRepository.findByStatus(EnrollmentStatus.COMPLETED);

        assertThat(activeEnrollments).hasSize(1);
        assertThat(completedEnrollments).hasSize(1);
    }

    @Test
    @Order(8)
    @DisplayName("Should update enrollment progress")
    void shouldUpdateProgress() {
        Enrollment enrollment = Enrollment.builder()
            .student(student1)
            .course(course1)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(0)
            .build();
        Enrollment saved = enrollmentRepository.save(enrollment);

        saved.setProgress(75);
        Enrollment updated = enrollmentRepository.save(saved);

        assertThat(updated.getProgress()).isEqualTo(75);
    }

    @Test
    @Order(9)
    @DisplayName("Should complete enrollment")
    void shouldCompleteEnrollment() {
        Enrollment enrollment = Enrollment.builder()
            .student(student1)
            .course(course1)
            .enrollmentDate(LocalDate.now().minusDays(30))
            .status(EnrollmentStatus.ACTIVE)
            .progress(100)
            .build();
        Enrollment saved = enrollmentRepository.save(enrollment);

        saved.setStatus(EnrollmentStatus.COMPLETED);
        saved.setCompletionDate(LocalDate.now());
        Enrollment completed = enrollmentRepository.save(saved);

        assertThat(completed.getStatus()).isEqualTo(EnrollmentStatus.COMPLETED);
        assertThat(completed.getCompletionDate()).isNotNull();
    }

    @Test
    @Order(10)
    @DisplayName("Should delete enrollment")
    void shouldDeleteEnrollment() {
        Enrollment enrollment = Enrollment.builder()
            .student(student1)
            .course(course1)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(10)
            .build();
        Enrollment saved = enrollmentRepository.save(enrollment);
        Long id = saved.getId();

        enrollmentRepository.deleteById(id);

        Optional<Enrollment> found = enrollmentRepository.findById(id);
        assertThat(found).isEmpty();
    }

    @Test
    @Order(11)
    @DisplayName("Should count enrollments by course")
    void shouldCountByCourse() {
        Enrollment e1 = Enrollment.builder()
            .student(student1)
            .course(course1)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(20)
            .build();

        Enrollment e2 = Enrollment.builder()
            .student(student2)
            .course(course1)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.COMPLETED)
            .progress(100)
            .completionDate(LocalDate.now())
            .build();

        enrollmentRepository.saveAll(List.of(e1, e2));

        long total = enrollmentRepository.countByCourseId(course1.getId());
        long active = enrollmentRepository.countByCourseIdAndStatus(course1.getId(), EnrollmentStatus.ACTIVE);

        assertThat(total).isEqualTo(2);
        assertThat(active).isEqualTo(1);
    }
}
