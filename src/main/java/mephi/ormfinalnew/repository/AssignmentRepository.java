package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByLessonId(Long lessonId);

    @Query("SELECT a FROM Assignment a LEFT JOIN FETCH a.submissions WHERE a.id = :id")
    Optional<Assignment> findByIdWithSubmissions(@Param("id") Long id);

    @Query("SELECT a FROM Assignment a JOIN FETCH a.lesson WHERE a.id = :id")
    Optional<Assignment> findByIdWithLesson(@Param("id") Long id);

    @Query("SELECT a FROM Assignment a JOIN a.lesson l JOIN l.module m WHERE m.course.id = :courseId")
    List<Assignment> findByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT a FROM Assignment a WHERE a.dueDate BETWEEN :start AND :end")
    List<Assignment> findByDueDateBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query(
        "SELECT a FROM Assignment a WHERE a.dueDate < :now AND a.id NOT IN " +
        "(SELECT s.assignment.id FROM Submission s WHERE s.student.id = :studentId)"
    )
    List<Assignment> findOverdueByStudentId(@Param("studentId") Long studentId, @Param("now") LocalDateTime now);
}
