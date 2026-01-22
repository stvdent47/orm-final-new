package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Category;
import mephi.ormfinalnew.entity.Course;
import mephi.ormfinalnew.entity.Teacher;
import mephi.ormfinalnew.entity.enums.UserRole;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.CategoryRepository;
import mephi.ormfinalnew.repository.CourseRepository;
import mephi.ormfinalnew.repository.TeacherRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CourseServiceTest {
    @Mock
    private CourseRepository courseRepository;

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CourseService courseService;

    private Teacher teacher;
    private Category category;
    private Course course;

    @BeforeEach
    void setUp() {
        teacher = Teacher.builder()
            .name("John Teacher")
            .email("teacher@test.com")
            .password("password123")
            .role(UserRole.TEACHER)
            .department("Computer Science")
            .specialization("Databases")
            .build();
        teacher.setId(1L);

        category = Category.builder()
            .name("Programming")
            .description("Programming courses")
            .build();
        category.setId(1L);

        course = Course.builder()
            .title("Test Course")
            .description("Test Description")
            .teacher(teacher)
            .category(category)
            .isPublished(false)
            .durationHours(40)
            .build();
        course.setId(1L);
    }

    @Test
    @Order(1)
    @DisplayName("Should find course by ID")
    void shouldFindById() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        Course found = courseService.findById(1L);

        assertThat(found).isNotNull();
        assertThat(found.getTitle()).isEqualTo("Test Course");
        verify(courseRepository).findById(1L);
    }

    @Test
    @Order(2)
    @DisplayName("Should throw exception when course not found")
    void shouldThrowWhenNotFound() {
        when(courseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.findById(999L))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("Course");
    }

    @Test
    @Order(3)
    @DisplayName("Should find all courses")
    void shouldFindAll() {
        Course course2 = Course.builder()
            .title("Second Course")
            .description("Description 2")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();
        course2.setId(2L);

        when(courseRepository.findAll()).thenReturn(List.of(course, course2));

        List<Course> courses = courseService.findAll();

        assertThat(courses).hasSize(2);
        verify(courseRepository).findAll();
    }

    @Test
    @Order(4)
    @DisplayName("Should find courses by teacher ID")
    void shouldFindByTeacherId() {
        when(courseRepository.findByTeacherId(1L)).thenReturn(List.of(course));

        List<Course> courses = courseService.findByTeacherId(1L);

        assertThat(courses).hasSize(1);
        assertThat(courses.getFirst().getTeacher().getId()).isEqualTo(1L);
    }

    @Test
    @Order(5)
    @DisplayName("Should find published courses")
    void shouldFindPublished() {
        Course publishedCourse = Course.builder()
            .title("Published Course")
            .description("Description")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();
        publishedCourse.setId(2L);

        when(courseRepository.findByIsPublished(true)).thenReturn(List.of(publishedCourse));

        List<Course> courses = courseService.findPublished();

        assertThat(courses).hasSize(1);
        assertThat(courses.getFirst().getIsPublished()).isTrue();
    }

    @Test
    @Order(6)
    @DisplayName("Should create course")
    void shouldCreateCourse() {
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(courseRepository.save(any(Course.class))).thenAnswer(invocation -> {
            Course c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });

        Course created = courseService.create("New Course", "New Description", 1L, 1L);

        assertThat(created).isNotNull();
        assertThat(created.getTitle()).isEqualTo("New Course");
        assertThat(created.getTeacher()).isEqualTo(teacher);
        assertThat(created.getCategory()).isEqualTo(category);
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    @Order(7)
    @DisplayName("Should throw when creating course with non-existent teacher")
    void shouldThrowWhenTeacherNotFound() {
        when(teacherRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.create("Course", "Desc", 999L, 1L))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("Teacher");
    }

    @Test
    @Order(8)
    @DisplayName("Should update course title")
    void shouldUpdateTitle() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(courseRepository.save(any(Course.class))).thenReturn(course);

        Course updated = courseService.updateTitle(1L, "Updated Title");

        assertThat(updated.getTitle()).isEqualTo("Updated Title");
        verify(courseRepository).save(course);
    }

    @Test
    @Order(9)
    @DisplayName("Should search courses by title")
    void shouldSearchByTitle() {
        when(courseRepository.findByTitleContainingIgnoreCase("java"))
                .thenReturn(List.of(course));

        List<Course> courses = courseService.searchByTitle("java");

        assertThat(courses).hasSize(1);
        verify(courseRepository).findByTitleContainingIgnoreCase("java");
    }

    @Test
    @Order(10)
    @DisplayName("Should delete course without enrollments")
    void shouldDeleteCourse() {
        course.setEnrollments(new java.util.ArrayList<>());
        when(courseRepository.findByIdWithEnrollments(1L)).thenReturn(Optional.of(course));
        doNothing().when(courseRepository).deleteById(1L);

        courseService.delete(1L);

        verify(courseRepository).deleteById(1L);
    }
}
