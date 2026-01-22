package mephi.ormfinalnew.integration;

import mephi.ormfinalnew.BaseH2Test;
import mephi.ormfinalnew.entity.*;
import mephi.ormfinalnew.entity.enums.EnrollmentStatus;
import mephi.ormfinalnew.entity.enums.UserRole;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.repository.*;
import mephi.ormfinalnew.service.EnrollmentService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EnrollmentIntegrationTest extends BaseH2Test {
    @Autowired
    private EnrollmentService enrollmentService;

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
    private Teacher teacher;
    private Category category;

    @BeforeEach
    void setUp() {
        enrollmentRepository.deleteAll();
        courseRepository.deleteAll();
        studentRepository.deleteAll();
        teacherRepository.deleteAll();
        categoryRepository.deleteAll();

        teacher = Teacher.builder()
            .name("Test Teacher")
            .email("teacher@integration.com")
            .password("password123")
            .role(UserRole.TEACHER)
            .department("CS")
            .specialization("Backend")
            .build();
        teacher = teacherRepository.save(teacher);

        category = Category.builder()
            .name("Development")
            .description("Dev courses")
            .build();
        category = categoryRepository.save(category);

        student1 = Student.builder()
            .name("Alice Student")
            .email("alice@test.com")
            .password("password123")
            .role(UserRole.STUDENT)
            .studentNumber("STU-ALICE-001")
            .enrollmentDate(LocalDate.of(2023, 9, 1))
            .build();
        student1 = studentRepository.save(student1);

        student2 = Student.builder()
            .name("Bob Student")
            .email("bob@test.com")
            .password("password123")
            .role(UserRole.STUDENT)
            .studentNumber("STU-BOB-002")
            .enrollmentDate(LocalDate.of(2023, 9, 1))
            .build();
        student2 = studentRepository.save(student2);

        course1 = Course.builder()
            .title("Spring Boot Course")
            .description("Learn Spring Boot")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .durationHours(30)
            .build();
        course1 = courseRepository.save(course1);

        course2 = Course.builder()
            .title("Hibernate Course")
            .description("Learn Hibernate")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .durationHours(25)
            .build();
        course2 = courseRepository.save(course2);
    }

    @Test
    @Order(1)
    @DisplayName("Should enroll student in course")
    void shouldEnrollStudentInCourse() {
        Enrollment enrollment = enrollmentService.enrollStudent(student1.getId(), course1.getId());

        assertThat(enrollment).isNotNull();
        assertThat(enrollment.getId()).isNotNull();
        assertThat(enrollment.getStudent().getId()).isEqualTo(student1.getId());
        assertThat(enrollment.getCourse().getId()).isEqualTo(course1.getId());
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
        assertThat(enrollment.getProgress()).isEqualTo(0);
        assertThat(enrollment.getEnrollmentDate()).isNotNull();
    }

    @Test
    @Order(2)
    @DisplayName("Should prevent duplicate enrollment")
    void shouldPreventDuplicateEnrollment() {
        enrollmentService.enrollStudent(student1.getId(), course1.getId());

        assertThatThrownBy(() -> enrollmentService.enrollStudent(student1.getId(), course1.getId()))
            .isInstanceOf(DuplicateEntityException.class);
    }

    @Test
    @Order(3)
    @DisplayName("Should enroll student in multiple courses")
    void shouldEnrollInMultipleCourses() {
        enrollmentService.enrollStudent(student1.getId(), course1.getId());
        enrollmentService.enrollStudent(student1.getId(), course2.getId());

        List<Enrollment> enrollments = enrollmentService.findByStudentId(student1.getId());

        assertThat(enrollments).hasSize(2);
    }

    @Test
    @Order(4)
    @DisplayName("Should enroll multiple students in same course")
    void shouldEnrollMultipleStudentsInCourse() {
        enrollmentService.enrollStudent(student1.getId(), course1.getId());
        enrollmentService.enrollStudent(student2.getId(), course1.getId());

        List<Enrollment> enrollments = enrollmentService.findByCourseId(course1.getId());

        assertThat(enrollments).hasSize(2);
    }

    @Test
    @Order(5)
    @DisplayName("Should update enrollment progress")
    void shouldUpdateProgress() {
        Enrollment enrollment = enrollmentService.enrollStudent(student1.getId(), course1.getId());
        Long enrollmentId = enrollment.getId();

        Enrollment updated = enrollmentService.updateProgress(enrollmentId, 25);
        assertThat(updated.getProgress()).isEqualTo(25);

        updated = enrollmentService.updateProgress(enrollmentId, 50);
        assertThat(updated.getProgress()).isEqualTo(50);

        updated = enrollmentService.updateProgress(enrollmentId, 75);
        assertThat(updated.getProgress()).isEqualTo(75);
    }

    @Test
    @Order(6)
    @DisplayName("Should complete enrollment workflow")
    void shouldCompleteEnrollmentWorkflow() {
        Enrollment enrollment = enrollmentService.enrollStudent(student1.getId(), course1.getId());
        Long enrollmentId = enrollment.getId();
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);

        enrollmentService.updateProgress(enrollmentId, 50);
        enrollmentService.updateProgress(enrollmentId, 100);

        Enrollment completed = enrollmentService.complete(enrollmentId);

        assertThat(completed.getStatus()).isEqualTo(EnrollmentStatus.COMPLETED);
        assertThat(completed.getProgress()).isEqualTo(100);
        assertThat(completed.getCompletionDate()).isNotNull();
    }

    @Test
    @Order(7)
    @DisplayName("Should drop enrollment")
    void shouldDropEnrollment() {
        Enrollment enrollment = enrollmentService.enrollStudent(student1.getId(), course1.getId());
        Long enrollmentId = enrollment.getId();

        Enrollment dropped = enrollmentService.drop(enrollmentId);

        assertThat(dropped.getStatus()).isEqualTo(EnrollmentStatus.DROPPED);
    }

    @Test
    @Order(8)
    @DisplayName("Should suspend and reactivate enrollment")
    void shouldSuspendAndReactivate() {
        Enrollment enrollment = enrollmentService.enrollStudent(student1.getId(), course1.getId());
        Long enrollmentId = enrollment.getId();

        Enrollment suspended = enrollmentService.suspend(enrollmentId);
        assertThat(suspended.getStatus()).isEqualTo(EnrollmentStatus.SUSPENDED);

        Enrollment reactivated = enrollmentService.reactivate(enrollmentId);
        assertThat(reactivated.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
    }

    @Test
    @Order(9)
    @DisplayName("Should find enrollments by status")
    void shouldFindByStatus() {
        Enrollment active = enrollmentService.enrollStudent(student1.getId(), course1.getId());
        Enrollment completed = enrollmentService.enrollStudent(student2.getId(), course1.getId());
        enrollmentService.complete(completed.getId());

        List<Enrollment> activeEnrollments = enrollmentService.findByStatus(EnrollmentStatus.ACTIVE);
        List<Enrollment> completedEnrollments = enrollmentService.findByStatus(EnrollmentStatus.COMPLETED);

        assertThat(activeEnrollments).hasSize(1);
        assertThat(completedEnrollments).hasSize(1);
    }

    @Test
    @Order(10)
    @DisplayName("Should count enrollments correctly")
    void shouldCountEnrollments() {
        enrollmentService.enrollStudent(student1.getId(), course1.getId());
        enrollmentService.enrollStudent(student2.getId(), course1.getId());

        long totalCount = enrollmentService.countByCourseId(course1.getId());
        assertThat(totalCount).isEqualTo(2);

        Optional<Enrollment> e = enrollmentService.findByStudentIdAndCourseId(student1.getId(), course1.getId());
        enrollmentService.complete(e.get().getId());

        long activeCount = enrollmentService.countActiveStudentsByCourseId(course1.getId());
        assertThat(activeCount).isEqualTo(1);
    }

    @Test
    @Order(11)
    @DisplayName("Should delete enrollment")
    void shouldDeleteEnrollment() {
        Enrollment enrollment = enrollmentService.enrollStudent(student1.getId(), course1.getId());
        Long enrollmentId = enrollment.getId();

        enrollmentRepository.deleteById(enrollmentId);

        assertThat(enrollmentRepository.findById(enrollmentId)).isEmpty();
    }
}
