package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.entity.CourseReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
    List<CourseReview> findByStudentId(Long studentId);

    List<CourseReview> findByCourseId(Long courseId);

    Optional<CourseReview> findByStudentIdAndCourseId(Long studentId, Long courseId);

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    @Query("SELECT cr FROM CourseReview cr JOIN FETCH cr.student JOIN FETCH cr.course WHERE cr.id = :id")
    Optional<CourseReview> findByIdWithStudentAndCourse(@Param("id") Long id);

    @Query("SELECT cr FROM CourseReview cr JOIN FETCH cr.student WHERE cr.course.id = :courseId")
    List<CourseReview> findByCourseIdWithStudent(@Param("courseId") Long courseId);

    @Query("SELECT AVG(cr.rating) FROM CourseReview cr WHERE cr.course.id = :courseId")
    Optional<Double> findAverageRatingByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT COUNT(cr) FROM CourseReview cr WHERE cr.course.id = :courseId")
    long countByCourseId(@Param("courseId") Long courseId);

    List<CourseReview> findByCourseIdAndRatingGreaterThanEqual(Long courseId, Integer minRating);
}
