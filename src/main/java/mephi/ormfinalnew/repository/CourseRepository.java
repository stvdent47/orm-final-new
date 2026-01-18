package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByTeacherId(Long teacherId);

    List<Course> findByCategoryId(Long categoryId);

    List<Course> findByIsPublished(Boolean isPublished);

    List<Course> findByTitleContainingIgnoreCase(String title);

    @Query("SELECT c FROM Course c LEFT JOIN FETCH c.modules WHERE c.id = :id")
    Optional<Course> findByIdWithModules(@Param("id") Long id);

    @Query("SELECT c FROM Course c LEFT JOIN FETCH c.tags WHERE c.id = :id")
    Optional<Course> findByIdWithTags(@Param("id") Long id);

    @Query("SELECT c FROM Course c LEFT JOIN FETCH c.enrollments WHERE c.id = :id")
    Optional<Course> findByIdWithEnrollments(@Param("id") Long id);

    @Query("SELECT c FROM Course c JOIN FETCH c.teacher WHERE c.id = :id")
    Optional<Course> findByIdWithTeacher(@Param("id") Long id);

    @Query("SELECT c FROM Course c JOIN FETCH c.teacher LEFT JOIN FETCH c.category WHERE c.id = :id")
    Optional<Course> findByIdWithTeacherAndCategory(@Param("id") Long id);

    @Query("SELECT DISTINCT c FROM Course c JOIN c.tags t WHERE t.name IN :tagNames")
    List<Course> findByTagNames(@Param("tagNames") List<String> tagNames);

    @Query("SELECT DISTINCT c FROM Course c JOIN c.enrollments e WHERE e.student.id = :studentId")
    List<Course> findByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT c FROM Course c WHERE c.isPublished = true ORDER BY c.createdAt DESC")
    List<Course> findLatestPublished();
}
