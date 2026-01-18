package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ModuleRepository extends JpaRepository<Module, Long> {
    List<Module> findByCourseIdOrderByOrderIndexAsc(Long courseId);

    Optional<Module> findByCourseIdAndOrderIndex(Long courseId, Integer orderIndex);

    @Query("SELECT m FROM Module m LEFT JOIN FETCH m.lessons WHERE m.id = :id")
    Optional<Module> findByIdWithLessons(@Param("id") Long id);

    @Query("SELECT m FROM Module m LEFT JOIN FETCH m.quiz WHERE m.id = :id")
    Optional<Module> findByIdWithQuiz(@Param("id") Long id);

    @Query("SELECT m FROM Module m JOIN FETCH m.course WHERE m.id = :id")
    Optional<Module> findByIdWithCourse(@Param("id") Long id);

    @Query("SELECT MAX(m.orderIndex) FROM Module m WHERE m.course.id = :courseId")
    Optional<Integer> findMaxOrderIndexByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT COUNT(m) FROM Module m WHERE m.course.id = :courseId")
    long countByCourseId(@Param("courseId") Long courseId);
}
