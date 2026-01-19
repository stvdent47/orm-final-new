package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Course;
import mephi.ormfinalnew.entity.CourseReview;
import mephi.ormfinalnew.entity.Student;
import mephi.ormfinalnew.exception.BusinessRuleException;
import mephi.ormfinalnew.exception.DuplicateEntityException;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.CourseRepository;
import mephi.ormfinalnew.repository.CourseReviewRepository;
import mephi.ormfinalnew.repository.EnrollmentRepository;
import mephi.ormfinalnew.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class CourseReviewService {
    private final CourseRepository courseRepository;
    private final CourseReviewRepository courseReviewRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;

    public CourseReviewService(
        CourseRepository courseRepository,
        CourseReviewRepository courseReviewRepository,
        EnrollmentRepository enrollmentRepository,
        StudentRepository studentRepository
    ) {
        this.courseRepository = courseRepository;
        this.courseReviewRepository = courseReviewRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
    }

    public CourseReview findById(Long id) {
        return courseReviewRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("CourseReview", id));
    }

    public CourseReview findByIdWithStudentAndCourse(Long id) {
        return courseReviewRepository.findByIdWithStudentAndCourse(id)
            .orElseThrow(() -> new EntityNotFoundException("CourseReview", id));
    }

    public Optional<CourseReview> findByStudentIdAndCourseId(Long studentId, Long courseId) {
        return courseReviewRepository.findByStudentIdAndCourseId(studentId, courseId);
    }

    public List<CourseReview> findAll() {
        return courseReviewRepository.findAll();
    }

    public List<CourseReview> findByStudentId(Long studentId) {
        return courseReviewRepository.findByStudentId(studentId);
    }

    public List<CourseReview> findByCourseId(Long courseId) {
        return courseReviewRepository.findByCourseId(courseId);
    }

    public List<CourseReview> findByCourseIdWithStudent(Long courseId) {
        return courseReviewRepository.findByCourseIdWithStudent(courseId);
    }

    public Optional<Double> findAverageRatingByCourseId(Long courseId) {
        return courseReviewRepository.findAverageRatingByCourseId(courseId);
    }

    public long countByCourseId(Long courseId) {
        return courseReviewRepository.countByCourseId(courseId);
    }

    @Transactional
    public CourseReview create(Long studentId, Long courseId, Integer rating, String comment) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Student", studentId));

        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new EntityNotFoundException("Course", courseId));

        if (courseReviewRepository.findByStudentIdAndCourseId(studentId, courseId).isPresent()) {
            throw new DuplicateEntityException(
                "CourseReview", "student and course",
                studentId + " / " + courseId
            );
        }

        if (!enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new BusinessRuleException("Student must be enrolled in the course to leave a review");
        }

        validateRating(rating);

        CourseReview review = CourseReview.builder()
            .student(student)
            .course(course)
            .rating(rating)
            .comment(comment)
            .build();

        return courseReviewRepository.save(review);
    }

    @Transactional
    public CourseReview save(CourseReview courseReview) {
        return courseReviewRepository.save(courseReview);
    }

    @Transactional
    public CourseReview updateRating(Long reviewId, Integer newRating) {
        CourseReview review = findById(reviewId);
        validateRating(newRating);
        review.setRating(newRating);

        return courseReviewRepository.save(review);
    }

    @Transactional
    public CourseReview updateComment(Long reviewId, String newComment) {
        CourseReview review = findById(reviewId);
        review.setComment(newComment);

        return courseReviewRepository.save(review);
    }

    @Transactional
    public CourseReview update(Long reviewId, Integer rating, String comment) {
        CourseReview review = findById(reviewId);

        if (rating != null) {
            validateRating(rating);
            review.setRating(rating);
        }

        if (comment != null) {
            review.setComment(comment);
        }

        return courseReviewRepository.save(review);
    }

    @Transactional
    public void delete(Long id) {
        if (!courseReviewRepository.existsById(id)) {
            throw new EntityNotFoundException("CourseReview", id);
        }

        courseReviewRepository.deleteById(id);
    }

    @Transactional
    public void deleteByStudentIdAndCourseId(Long studentId, Long courseId) {
        CourseReview review = courseReviewRepository.findByStudentIdAndCourseId(studentId, courseId)
            .orElseThrow(() -> new EntityNotFoundException(
                "CourseReview for student " + studentId + " and course " + courseId
            ));
        courseReviewRepository.delete(review);
    }

    public long count() {
        return courseReviewRepository.count();
    }

    public boolean hasStudentReviewedCourse(Long studentId, Long courseId) {
        return courseReviewRepository.findByStudentIdAndCourseId(studentId, courseId).isPresent();
    }

    public Double getAverageRating(Long courseId) {
        return courseReviewRepository.findAverageRatingByCourseId(courseId).orElse(null);
    }

    private void validateRating(Integer rating) {
        if (rating == null || rating < 1 || rating > 5) {
            throw new BusinessRuleException("Rating must be between 1 and 5");
        }
    }
}
