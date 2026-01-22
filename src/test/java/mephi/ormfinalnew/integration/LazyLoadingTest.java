package mephi.ormfinalnew.integration;

import jakarta.persistence.EntityManager;
import mephi.ormfinalnew.BaseH2Test;
import mephi.ormfinalnew.entity.*;
import mephi.ormfinalnew.entity.Module;
import mephi.ormfinalnew.entity.enums.UserRole;
import mephi.ormfinalnew.repository.*;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Fail.fail;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class LazyLoadingTest extends BaseH2Test {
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
    private EntityManager entityManager;

    private Long courseId;
    private Long moduleId;

    @BeforeEach
    void setUp() {
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);

        Teacher teacher = Teacher.builder()
            .name("Lazy Test Teacher")
            .email("lazy.teacher." + uniqueId + "@test.com")
            .password("password123")
            .role(UserRole.TEACHER)
            .department("CS")
            .build();
        teacher = teacherRepository.save(teacher);

        Category category = Category.builder()
            .name("Testing-" + uniqueId)
            .description("Testing courses")
            .build();
        category = categoryRepository.save(category);

        Course course = Course.builder()
            .title("Lazy Loading Demo Course")
            .description("Course for testing lazy loading")
            .teacher(teacher)
            .category(category)
            .isPublished(true)
            .build();

        Module module1 = Module.builder()
            .title("Module 1")
            .description("First module")
            .orderIndex(1)
            .build();
        course.addModule(module1);

        Module module2 = Module.builder()
            .title("Module 2")
            .description("Second module")
            .orderIndex(2)
            .build();
        course.addModule(module2);

        Lesson lesson1 = Lesson.builder()
            .title("Lesson 1.1")
            .content("Content 1.1")
            .orderIndex(1)
            .module(module1)
            .build();
        module1.getLessons().add(lesson1);

        Lesson lesson2 = Lesson.builder()
            .title("Lesson 1.2")
            .content("Content 1.2")
            .orderIndex(2)
            .module(module1)
            .build();
        module1.getLessons().add(lesson2);

        course = courseRepository.save(course);
        courseId = course.getId();
        moduleId = course.getModules().getFirst().getId();
    }

    @Test
    @Order(1)
    @DisplayName("Should throw LazyInitializationException when accessing lazy collection outside transaction")
    void shouldThrowLazyInitializationException() {
        Optional<Course> courseOpt = courseRepository.findById(courseId);
        assertThat(courseOpt).isPresent();
        Course course = courseOpt.get();

        assertThatThrownBy(() -> {
            int size = course.getModules().size();
        })
            .isInstanceOf(LazyInitializationException.class);
    }

    @Test
    @Order(2)
    @DisplayName("Should access lazy collection within transaction")
    @Transactional
    void shouldAccessLazyCollectionWithinTransaction() {
        Course course = courseRepository.findById(courseId).orElseThrow();

        List<Module> modules = course.getModules();
        assertThat(modules).hasSize(2);

        Module firstModule = modules.stream()
            .filter(m -> m.getOrderIndex() == 1)
            .findFirst()
            .orElseThrow();

        List<Lesson> lessons = firstModule.getLessons();
        assertThat(lessons).hasSize(2);
    }

    @Test
    @Order(3)
    @DisplayName("Should use JOIN FETCH to eagerly load modules")
    void shouldUseJoinFetchForModules() {
        Optional<Course> courseOpt = courseRepository.findByIdWithModules(courseId);
        assertThat(courseOpt).isPresent();
        Course course = courseOpt.get();

        List<Module> modules = course.getModules();
        assertThat(modules).hasSize(2);
    }

    @Test
    @Order(4)
    @DisplayName("Should demonstrate N+1 problem and solution")
    @Transactional
    void shouldDemonstrateNPlusOneProblem() {
        Teacher teacher = teacherRepository.findAll().getFirst();
        Category category = categoryRepository.findAll().getFirst();

        for (int i = 2; i <= 5; i++) {
            Course c = Course.builder()
                .title("Course " + i)
                .description("Description " + i)
                .teacher(teacher)
                .category(category)
                .isPublished(true)
                .build();
            c = courseRepository.save(c);

            Module m = Module.builder()
                .title("Module " + i)
                .description("Desc")
                .orderIndex(1)
                .course(c)
                .build();
            moduleRepository.save(m);
        }

        entityManager.clear();

        List<Course> allCourses = courseRepository.findAll();
        int totalModules = 0;
        for (Course c : allCourses) {
            totalModules += c.getModules().size();
        }
        assertThat(totalModules).isGreaterThanOrEqualTo(5);
    }

    @Test
    @Order(5)
    @DisplayName("Should verify lazy loading is default for @OneToMany")
    void shouldVerifyLazyIsDefault() {
        Course course = courseRepository.findById(courseId).orElseThrow();

        try {
            course.getModules().size();
            fail("Expected LazyInitializationException");
        }
        catch (LazyInitializationException e) {
            assertThat(e.getMessage()).contains("initialize");
        }
    }

    @Test
    @Order(6)
    @DisplayName("Should load entity with multiple associations using separate queries")
    @Transactional
    void shouldLoadWithMultipleAssociations() {
        Course course = courseRepository.findById(courseId).orElseThrow();

        assertThat(course.getTeacher()).isNotNull();
        assertThat(course.getTeacher().getName()).isEqualTo("Lazy Test Teacher");

        assertThat(course.getCategory()).isNotNull();
        assertThat(course.getCategory().getName()).startsWith("Testing");

        assertThat(course.getModules()).hasSize(2);

        assertThat(course.getTags()).isEmpty();
    }

    @Test
    @Order(7)
    @DisplayName("Should demonstrate that findByIdWithModules avoids LazyInitializationException")
    void shouldAvoidLazyExceptionWithFetchJoin() {
        Course standardCourse = courseRepository.findById(courseId).orElseThrow();
        assertThatThrownBy(() -> standardCourse.getModules().size())
            .isInstanceOf(LazyInitializationException.class);

        Course fetchedCourse = courseRepository.findByIdWithModules(courseId).orElseThrow();
        assertThatCode(() -> {
            int moduleCount = fetchedCourse.getModules().size();
            assertThat(moduleCount).isEqualTo(2);
        })
            .doesNotThrowAnyException();
    }

    @Test
    @Order(8)
    @DisplayName("Should show that initializing collection in transaction persists for read")
    @Transactional
    void shouldInitializeCollectionInTransaction() {
        Course course = courseRepository.findById(courseId).orElseThrow();

        int moduleCount = course.getModules().size();
        assertThat(moduleCount).isEqualTo(2);

        Module firstModule = course.getModules().getFirst();
        assertThat(firstModule.getTitle()).isNotEmpty();
    }
}
