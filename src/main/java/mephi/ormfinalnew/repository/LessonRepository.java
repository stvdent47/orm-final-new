package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByModuleId(Long moduleId);

    List<Lesson> findByModuleIdOrderByOrderIndexAsc(Long moduleId);

    Optional<Lesson> findByModuleIdAndOrderIndex(Long moduleId, Integer orderIndex);

    @Query("SELECT l FROM Lesson l LEFT JOIN FETCH l.assignments WHERE l.id = :id")
    Optional<Lesson> findByIdWithAssignments(@Param("id") Long id);

    @Query("SELECT l FROM Lesson l JOIN FETCH l.module WHERE l.id = :id")
    Optional<Lesson> findByIdWithModule(@Param("id") Long id);

    @Query("SELECT l FROM Lesson l JOIN l.module m WHERE m.course.id = :courseId ORDER BY m.orderIndex, l.orderIndex")
    List<Lesson> findByCourseIdOrdered(@Param("courseId") Long courseId);

    @Query("SELECT MAX(l.orderIndex) FROM Lesson l WHERE l.module.id = :moduleId")
    Optional<Integer> findMaxOrderIndexByModuleId(@Param("moduleId") Long moduleId);

    @Query("SELECT COUNT(l) FROM Lesson l WHERE l.module.id = :moduleId")
    long countByModuleId(@Param("moduleId") Long moduleId);
}
