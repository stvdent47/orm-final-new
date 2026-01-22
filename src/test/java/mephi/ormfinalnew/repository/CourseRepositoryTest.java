package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.BaseH2Test;
import mephi.ormfinalnew.entity.Category;
import mephi.ormfinalnew.entity.Course;
import mephi.ormfinalnew.entity.Teacher;
import mephi.ormfinalnew.entity.enums.UserRole;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CourseRepositoryTest extends BaseH2Test {
    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Teacher teacher;
    private Category category;

    @BeforeEach
    void setUp() {
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);

        teacher = Teacher.builder()
            .name("Test Teacher")
            .email("teacher." + uniqueId + "@test.com")
            .password("password123")
            .role(UserRole.TEACHER)
            .department("Computer Science")
            .specialization("Databases")
            .build();
        teacher = teacherRepository.save(teacher);

        category = Category.builder()
            .name("Programming-" + uniqueId)
            .description("Programming courses")
            .build();
        category = categoryRepository.save(category);
    }

    @Test
    @Order(1)
    @DisplayName("Should create and save a course")
    void shouldCreateCourse() {
        Course course = Course.builder()
            .title("Test Course")
            .description("Test Description")
            .teacher(teacher)
            .category(category)
            .durationHours(40)
            .isPublished(false)
            .build();

        Course saved = courseRepository.save(course);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Test Course");
        assertThat(saved.getTeacher().getId()).isEqualTo(teacher.getId());
    }

    @Test
    @Order(2)
    @DisplayName("Should find course by ID")
    void shouldFindById() {
        Course course = Course.builder()
            .title("Find Me Course")
            .description("Description")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();
        Course saved = courseRepository.save(course);

        Optional<Course> found = courseRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Find Me Course");
    }

    @Test
    @Order(3)
    @DisplayName("Should find courses by teacher ID")
    @Transactional
    void shouldFindByTeacherId() {
        Course course1 = Course.builder()
            .title("Course 1")
            .description("Desc 1")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();

        Course course2 = Course.builder()
            .title("Course 2")
            .description("Desc 2")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();

        courseRepository.saveAll(List.of(course1, course2));

        List<Course> courses = courseRepository.findByTeacherId(teacher.getId());

        assertThat(courses).hasSize(2);
    }

    @Test
    @Order(4)
    @DisplayName("Should find published courses")
    void shouldFindPublishedCourses() {
        Course published = Course.builder()
            .title("Published Course")
            .description("Desc")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();

        Course unpublished = Course.builder()
            .title("Unpublished Course")
            .description("Desc")
            .teacher(teacher)
            .category(category)
            .isPublished(false)
            .build();

        courseRepository.saveAll(List.of(published, unpublished));

        List<Course> publishedCourses = courseRepository.findByIsPublished(true);

        assertThat(publishedCourses).hasSize(1);
        assertThat(publishedCourses.getFirst().getTitle()).isEqualTo("Published Course");
    }

    @Test
    @Order(5)
    @DisplayName("Should update course")
    void shouldUpdateCourse() {
        Course course = Course.builder()
            .title("Original Title")
            .description("Original Desc")
            .teacher(teacher)
            .category(category)
            .durationHours(20)
            .isPublished(false)
            .build();
        Course saved = courseRepository.save(course);

        saved.setTitle("Updated Title");
        saved.setDurationHours(30);
        saved.setIsPublished(true);
        Course updated = courseRepository.save(saved);

        assertThat(updated.getTitle()).isEqualTo("Updated Title");
        assertThat(updated.getDurationHours()).isEqualTo(30);
        assertThat(updated.getIsPublished()).isTrue();
    }

    @Test
    @Order(6)
    @DisplayName("Should delete course")
    void shouldDeleteCourse() {
        Course course = Course.builder()
            .title("To Delete")
            .description("Desc")
            .teacher(teacher)
            .category(category)
            .isPublished(false)
            .build();
        Course saved = courseRepository.save(course);
        Long id = saved.getId();

        courseRepository.deleteById(id);

        Optional<Course> found = courseRepository.findById(id);
        assertThat(found).isEmpty();
    }

    @Test
    @Order(7)
    @DisplayName("Should find courses by category ID")
    void shouldFindByCategoryId() {
        Category anotherCategory = Category.builder()
            .name("Database")
            .description("DB courses")
            .build();
        anotherCategory = categoryRepository.save(anotherCategory);

        Course course1 = Course.builder()
            .title("Programming Course")
            .description("Desc")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();

        Course course2 = Course.builder()
            .title("Database Course")
            .description("Desc")
            .teacher(teacher)
            .category(anotherCategory)
            .isPublished(true)
            .build();

        courseRepository.saveAll(List.of(course1, course2));

        List<Course> programmingCourses = courseRepository.findByCategoryId(category.getId());

        assertThat(programmingCourses).hasSize(1);
        assertThat(programmingCourses.getFirst().getTitle()).isEqualTo("Programming Course");
    }

    @Test
    @Order(8)
    @DisplayName("Should search courses by title containing keyword")
    void shouldSearchByTitleContaining() {
        Course course1 = Course.builder()
            .title("Java Programming")
            .description("Learn Java")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();

        Course course2 = Course.builder()
            .title("Python Basics")
            .description("Learn Python")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();

        courseRepository.saveAll(List.of(course1, course2));

        List<Course> javaCourses = courseRepository.findByTitleContainingIgnoreCase("java");

        assertThat(javaCourses).hasSize(1);
        assertThat(javaCourses.getFirst().getTitle()).isEqualTo("Java Programming");
    }
}
