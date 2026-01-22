package mephi.ormfinalnew.integration;

import mephi.ormfinalnew.BaseH2Test;
import mephi.ormfinalnew.entity.*;
import mephi.ormfinalnew.entity.Module;
import mephi.ormfinalnew.entity.Tag;
import mephi.ormfinalnew.entity.enums.UserRole;
import mephi.ormfinalnew.repository.*;
import mephi.ormfinalnew.service.CourseService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CourseIntegrationTest extends BaseH2Test {
    @Autowired
    private CourseService courseService;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TagRepository tagRepository;

    private Teacher teacher;
    private Category category;

    @BeforeEach
    void setUp() {
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);

        teacher = Teacher.builder()
            .name("Integration Teacher")
            .email("integration.teacher." + uniqueId + "@test.com")
            .password("password123")
            .role(UserRole.TEACHER)
            .department("Computer Science")
            .specialization("ORM Technologies")
            .bio("Expert in Hibernate and JPA")
            .build();
        teacher = teacherRepository.save(teacher);

        category = Category.builder()
            .name("Backend Development-" + uniqueId)
            .description("Server-side development courses")
            .build();
        category = categoryRepository.save(category);
    }

    @Test
    @Order(1)
    @DisplayName("Should create course with all associations")
    @Transactional
    void shouldCreateCourseWithAssociations() {
        Tag javaTag = tagRepository.save(Tag.builder().name("Java").build());
        Tag hibernateTag = tagRepository.save(Tag.builder().name("Hibernate").build());

        Course course = courseService.create(
            "Hibernate Masterclass",
            "Complete guide to Hibernate ORM",
            teacher.getId(),
            category.getId()
        );

        course.setTags(new HashSet<>(List.of(javaTag, hibernateTag)));
        course.setDurationHours(40);
        course.setIsPublished(true);
        course = courseRepository.save(course);

        assertThat(course.getId()).isNotNull();
        assertThat(course.getTitle()).isEqualTo("Hibernate Masterclass");
        assertThat(course.getTeacher().getId()).isEqualTo(teacher.getId());
        assertThat(course.getCategory().getId()).isEqualTo(category.getId());
        assertThat(course.getTags()).hasSize(2);
    }

    @Test
    @Order(2)
    @DisplayName("Should create complete course structure with modules and lessons")
    @Transactional
    void shouldCreateCompleteCourseStructure() {
        Course course = Course.builder()
            .title("Complete ORM Course")
            .description("Learn ORM from scratch")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .durationHours(60)
            .build();

        Module module1 = Module.builder()
            .title("Introduction to ORM")
            .description("Basic concepts")
            .orderIndex(1)
            .build();
        course.addModule(module1);

        Lesson lesson1 = Lesson.builder()
            .title("What is ORM?")
            .content("ORM stands for Object-Relational Mapping...")
            .orderIndex(1)
            .durationMinutes(30)
            .module(module1)
            .build();
        module1.getLessons().add(lesson1);

        Lesson lesson2 = Lesson.builder()
            .title("ORM Benefits")
            .content("Benefits include...")
            .orderIndex(2)
            .durationMinutes(25)
            .module(module1)
            .build();
        module1.getLessons().add(lesson2);

        Module module2 = Module.builder()
            .title("Hibernate Basics")
            .description("Getting started with Hibernate")
            .orderIndex(2)
            .build();
        course.addModule(module2);

        Lesson lesson3 = Lesson.builder()
            .title("Hibernate Setup")
            .content("How to set up Hibernate...")
            .orderIndex(1)
            .durationMinutes(45)
            .module(module2)
            .build();
        module2.getLessons().add(lesson3);

        course = courseRepository.save(course);

        Course fetched = courseService.findByIdWithModules(course.getId());
        assertThat(fetched.getModules()).hasSize(2);

        Module savedModule1 = fetched.getModules().stream()
            .filter(m -> m.getTitle().equals("Introduction to ORM"))
            .findFirst().orElseThrow();
        List<Lesson> module1Lessons = lessonRepository.findByModuleId(savedModule1.getId());
        assertThat(module1Lessons).hasSize(2);

        Module savedModule2 = fetched.getModules().stream()
            .filter(m -> m.getTitle().equals("Hibernate Basics"))
            .findFirst().orElseThrow();
        List<Lesson> module2Lessons = lessonRepository.findByModuleId(savedModule2.getId());
        assertThat(module2Lessons).hasSize(1);
    }

    @Test
    @Order(3)
    @DisplayName("Should update course details")
    void shouldUpdateCourseDetails() {
        Course course = Course.builder()
            .title("Original Title")
            .description("Original Description")
            .teacher(teacher)
            .category(category)
            .isPublished(false)
            .durationHours(20)
            .build();
        course = courseRepository.save(course);
        Long courseId = course.getId();

        Course updated = courseService.updateTitle(courseId, "Updated Title");
        updated = courseService.updateDescription(courseId, "Updated Description");

        updated.setDurationHours(30);
        updated.setIsPublished(true);
        courseRepository.save(updated);

        Course fetched = courseService.findById(courseId);
        assertThat(fetched.getTitle()).isEqualTo("Updated Title");
        assertThat(fetched.getDescription()).isEqualTo("Updated Description");
        assertThat(fetched.getDurationHours()).isEqualTo(30);
        assertThat(fetched.getIsPublished()).isTrue();
    }

    @Test
    @Order(4)
    @DisplayName("Should find courses by various criteria")
    void shouldFindCoursesByVariousCriteria() {
        Course course1 = Course.builder()
            .title("Java Fundamentals")
            .description("Learn Java")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();
        courseRepository.save(course1);

        Course course2 = Course.builder()
            .title("Advanced Java")
            .description("Advanced topics")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();
        courseRepository.save(course2);

        Course course3 = Course.builder()
            .title("Python Basics")
            .description("Learn Python")
            .teacher(teacher)
            .category(category)
            .isPublished(false)
            .build();
        courseRepository.save(course3);

        List<Course> teacherCourses = courseService.findByTeacherId(teacher.getId());
        assertThat(teacherCourses).hasSize(3);

        List<Course> categoryCourses = courseService.findByCategoryId(category.getId());
        assertThat(categoryCourses).hasSize(3);

        List<Course> publishedCourses = courseService.findPublished();
        assertThat(publishedCourses).hasSize(2);

        List<Course> javaCourses = courseService.searchByTitle("Java");
        assertThat(javaCourses).hasSize(2);
    }

    @Test
    @Order(5)
    @DisplayName("Should delete course and cascade to modules")
    @Transactional
    void shouldDeleteCourseWithCascade() {
        Course course = Course.builder()
            .title("Course to Delete")
            .description("Will be deleted")
            .teacher(teacher)
            .category(category)
            .isPublished(false)
            .build();

        Module module = Module.builder()
            .title("Module to Delete")
            .description("Will cascade delete")
            .orderIndex(1)
            .build();
        course.addModule(module);

        course = courseRepository.save(course);
        Long courseId = course.getId();
        Long moduleId = course.getModules().getFirst().getId();

        assertThat(courseRepository.findById(courseId)).isPresent();
        assertThat(moduleRepository.findById(moduleId)).isPresent();

        courseService.delete(courseId);

        assertThat(courseRepository.findById(courseId)).isEmpty();
        assertThat(moduleRepository.findById(moduleId)).isEmpty();
    }

    @Test
    @Order(6)
    @DisplayName("Should count courses correctly")
    void shouldCountCourses() {
        long initialCount = courseService.count();

        Course course1 = Course.builder()
            .title("Count Test 1")
            .description("Desc")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();
        courseRepository.save(course1);

        Course course2 = Course.builder()
            .title("Count Test 2")
            .description("Desc")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();
        courseRepository.save(course2);

        long newCount = courseService.count();
        assertThat(newCount).isEqualTo(initialCount + 2);
    }
}
