package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.*;
import mephi.ormfinalnew.entity.enums.EnrollmentStatus;
import mephi.ormfinalnew.entity.enums.UserRole;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.CourseRepository;
import mephi.ormfinalnew.repository.EnrollmentRepository;
import mephi.ormfinalnew.repository.StudentRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EnrollmentServiceTest {
    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private Student student;
    private Course course;
    private Teacher teacher;
    private Category category;
    private Enrollment enrollment;

    @BeforeEach
    void setUp() {
        teacher = Teacher.builder()
            .name("Teacher")
            .email("teacher@test.com")
            .password("password")
            .role(UserRole.TEACHER)
            .department("CS")
            .build();
        teacher.setId(1L);

        category = Category.builder()
            .name("Programming")
            .build();
        category.setId(1L);

        student = Student.builder()
            .name("Test Student")
            .email("student@test.com")
            .password("password123")
            .role(UserRole.STUDENT)
            .studentNumber("STU-001")
            .enrollmentDate(LocalDate.of(2023, 9, 1))
            .build();
        student.setId(1L);

        course = Course.builder()
            .title("Test Course")
            .description("Description")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();
        course.setId(1L);

        enrollment = Enrollment.builder()
            .student(student)
            .course(course)
            .enrollmentDate(LocalDate.now())
            .status(EnrollmentStatus.ACTIVE)
            .progress(0)
            .build();
        enrollment.setId(1L);
    }

    @Test
    @Order(1)
    @DisplayName("Should find enrollment by ID")
    void shouldFindById() {
        when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment));

        Enrollment found = enrollmentService.findById(1L);

        assertThat(found).isNotNull();
        assertThat(found.getStudent().getId()).isEqualTo(1L);
        assertThat(found.getCourse().getId()).isEqualTo(1L);
    }

    @Test
    @Order(2)
    @DisplayName("Should throw when enrollment not found")
    void shouldThrowWhenNotFound() {
        when(enrollmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> enrollmentService.findById(999L))
            .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @Order(3)
    @DisplayName("Should enroll student in course")
    void shouldEnrollStudent() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 1L)).thenReturn(false);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(invocation -> {
            Enrollment e = invocation.getArgument(0);
            e.setId(1L);
            return e;
        });

        Enrollment created = enrollmentService.enrollStudent(1L, 1L);

        assertThat(created).isNotNull();
        assertThat(created.getStudent()).isEqualTo(student);
        assertThat(created.getCourse()).isEqualTo(course);
        assertThat(created.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
        assertThat(created.getProgress()).isEqualTo(0);
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    @Order(4)
    @DisplayName("Should throw when student already enrolled")
    void shouldThrowWhenAlreadyEnrolled()
    {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> enrollmentService.enrollStudent(1L, 1L))
                .isInstanceOf(DuplicateEntityException.class);
    }

    @Test
    @Order(5)
    @DisplayName("Should find enrollments by student ID")
    void shouldFindByStudentId()
    {
        when(enrollmentRepository.findByStudentId(1L)).thenReturn(List.of(enrollment));

        List<Enrollment> enrollments = enrollmentService.findByStudentId(1L);

        assertThat(enrollments).hasSize(1);
        assertThat(enrollments.getFirst().getStudent().getId()).isEqualTo(1L);
    }

    @Test
    @Order(6)
    @DisplayName("Should find enrollments by course ID")
    void shouldFindByCourseId() {
        when(enrollmentRepository.findByCourseId(1L)).thenReturn(List.of(enrollment));

        List<Enrollment> enrollments = enrollmentService.findByCourseId(1L);

        assertThat(enrollments).hasSize(1);
        assertThat(enrollments.getFirst().getCourse().getId()).isEqualTo(1L);
    }

    @Test
    @Order(7)
    @DisplayName("Should update progress")
    void shouldUpdateProgress() {
        when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment));
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(enrollment);

        Enrollment updated = enrollmentService.updateProgress(1L, 50);

        assertThat(updated.getProgress()).isEqualTo(50);
        verify(enrollmentRepository).save(enrollment);
    }

    @Test
    @Order(8)
    @DisplayName("Should complete enrollment")
    void shouldCompleteEnrollment() {
        when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment));
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(enrollment);

        Enrollment completed = enrollmentService.complete(1L);

        assertThat(completed.getStatus()).isEqualTo(EnrollmentStatus.COMPLETED);
        assertThat(completed.getProgress()).isEqualTo(100);
        assertThat(completed.getCompletionDate()).isNotNull();
    }

    @Test
    @Order(9)
    @DisplayName("Should drop enrollment")
    void shouldDropEnrollment() {
        when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment));
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(enrollment);

        Enrollment dropped = enrollmentService.drop(1L);

        assertThat(dropped.getStatus()).isEqualTo(EnrollmentStatus.DROPPED);
    }

    @Test
    @Order(10)
    @DisplayName("Should count enrollments by course")
    void shouldCountByCourse() {
        when(enrollmentRepository.countByCourseId(1L)).thenReturn(5L);

        long count = enrollmentService.countByCourseId(1L);

        assertThat(count).isEqualTo(5L);
    }
}
