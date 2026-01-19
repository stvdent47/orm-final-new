package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Category;
import mephi.ormfinalnew.entity.Course;
import mephi.ormfinalnew.entity.Tag;
import mephi.ormfinalnew.entity.Teacher;
import mephi.ormfinalnew.exception.BusinessRuleException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.CategoryRepository;
import mephi.ormfinalnew.repository.CourseRepository;
import mephi.ormfinalnew.repository.TagRepository;
import mephi.ormfinalnew.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class CourseService {
    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    private final TagRepository tagRepository;
    private final TeacherRepository teacherRepository;

    public CourseService(
        CategoryRepository categoryRepository,
        CourseRepository courseRepository,
        TagRepository tagRepository,
        TeacherRepository teacherRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.courseRepository = courseRepository;
        this.tagRepository = tagRepository;
        this.teacherRepository = teacherRepository;
    }

    public Course findById(Long id) {
        return courseRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Course", id));
    }

    public Course findByIdWithModules(Long id) {
        return courseRepository.findByIdWithModules(id)
            .orElseThrow(() -> new EntityNotFoundException("Course", id));
    }

    public Course findByIdWithTags(Long id) {
        return courseRepository.findByIdWithTags(id)
            .orElseThrow(() -> new EntityNotFoundException("Course", id));
    }

    public Course findByIdWithEnrollments(Long id) {
        return courseRepository.findByIdWithEnrollments(id)
            .orElseThrow(() -> new EntityNotFoundException("Course", id));
    }

    public Course findByIdWithTeacher(Long id) {
        return courseRepository.findByIdWithTeacher(id)
            .orElseThrow(() -> new EntityNotFoundException("Course", id));
    }

    public Course findByIdWithTeacherAndCategory(Long id) {
        return courseRepository.findByIdWithTeacherAndCategory(id)
            .orElseThrow(() -> new EntityNotFoundException("Course", id));
    }

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public List<Course> findByTeacherId(Long teacherId) {
        return courseRepository.findByTeacherId(teacherId);
    }

    public List<Course> findByCategoryId(Long categoryId) {
        return courseRepository.findByCategoryId(categoryId);
    }

    public List<Course> findByIsPublished(Boolean isPublished) {
        return courseRepository.findByIsPublished(isPublished);
    }

    public List<Course> findPublished() {
        return courseRepository.findByIsPublished(true);
    }

    public List<Course> findLatestPublished() {
        return courseRepository.findLatestPublished();
    }

    public List<Course> searchByTitle(String title) {
        return courseRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Course> findByTagNames(List<String> tagNames) {
        return courseRepository.findByTagNames(tagNames);
    }

    public List<Course> findByStudentId(Long studentId) {
        return courseRepository.findByStudentId(studentId);
    }

    @Transactional
    public Course create(String title, String description, Long teacherId, Long categoryId) {
        Teacher teacher = teacherRepository.findById(teacherId)
            .orElseThrow(() -> new EntityNotFoundException("Teacher", teacherId));

        Category category = null;
        if (categoryId != null) {
            category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Category", categoryId));
        }

        Course course = Course.builder()
            .title(title)
            .description(description)
            .teacher(teacher)
            .category(category)
            .isPublished(false)
            .build();

        return courseRepository.save(course);
    }

    @Transactional
    public Course save(Course course) {
        return courseRepository.save(course);
    }

    @Transactional
    public Course updateTitle(Long courseId, String newTitle) {
        Course course = findById(courseId);
        course.setTitle(newTitle);

        return courseRepository.save(course);
    }

    @Transactional
    public Course updateDescription(Long courseId, String newDescription) {
        Course course = findById(courseId);
        course.setDescription(newDescription);

        return courseRepository.save(course);
    }

    @Transactional
    public Course assignTeacher(Long courseId, Long teacherId) {
        Course course = findById(courseId);
        Teacher teacher = teacherRepository.findById(teacherId)
            .orElseThrow(() -> new EntityNotFoundException("Teacher", teacherId));

        course.setTeacher(teacher);

        return courseRepository.save(course);
    }

    @Transactional
    public Course assignCategory(Long courseId, Long categoryId) {
        Course course = findById(courseId);

        Category category = null;
        if (categoryId != null) {
            category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Category", categoryId));
        }

        course.setCategory(category);

        return courseRepository.save(course);
    }

    @Transactional
    public Course publish(Long courseId) {
        Course course = findByIdWithModules(courseId);

        if (course.getModules().isEmpty()) {
            throw new BusinessRuleException("Cannot publish a course without modules");
        }

        course.setIsPublished(true);

        return courseRepository.save(course);
    }

    @Transactional
    public Course unpublish(Long courseId) {
        Course course = findById(courseId);
        course.setIsPublished(false);

        return courseRepository.save(course);
    }

    @Transactional
    public Course addTag(Long courseId, Long tagId) {
        Course course = findByIdWithTags(courseId);
        Tag tag = tagRepository.findById(tagId)
            .orElseThrow(() -> new EntityNotFoundException("Tag", tagId));

        course.getTags().add(tag);

        return courseRepository.save(course);
    }

    @Transactional
    public Course addTagByName(Long courseId, String tagName) {
        Course course = findByIdWithTags(courseId);
        Tag tag = tagRepository.findByName(tagName)
            .orElseGet(() -> tagRepository.save(Tag.builder().name(tagName).build()));

        course.getTags().add(tag);

        return courseRepository.save(course);
    }

    @Transactional
    public Course removeTag(Long courseId, Long tagId) {
        Course course = findByIdWithTags(courseId);
        course.getTags().removeIf(tag -> tag.getId().equals(tagId));

        return courseRepository.save(course);
    }

    @Transactional
    public Course setTags(Long courseId, Set<Long> tagIds) {
        Course course = findByIdWithTags(courseId);
        Set<Tag> tags = new HashSet<>(tagRepository.findAllById(tagIds));
        course.setTags(tags);

        return courseRepository.save(course);
    }

    @Transactional
    public void delete(Long id) {
        Course course = findByIdWithEnrollments(id);

        if (!course.getEnrollments().isEmpty()) {
            throw new BusinessRuleException("Cannot delete course with active enrollments. " +
                    "Please remove all enrollments first.");
        }

        courseRepository.deleteById(id);
    }

    @Transactional
    public void forceDelete(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new EntityNotFoundException("Course", id);
        }

        courseRepository.deleteById(id);
    }

    public long count() {
        return courseRepository.count();
    }

    public int getModuleCount(Long courseId) {
        Course course = findByIdWithModules(courseId);

        return course.getModules().size();
    }

    public int getEnrollmentCount(Long courseId) {
        Course course = findByIdWithEnrollments(courseId);

        return course.getEnrollments().size();
    }
}
