package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmail(String email);

    Optional<Student> findByStudentNumber(String studentNumber);

    boolean existsByEmail(String email);

    boolean existsByStudentNumber(String studentNumber);

    @Query("SELECT s FROM Student s LEFT JOIN FETCH s.enrollments WHERE s.id = :id")
    Optional<Student> findByIdWithEnrollments(@Param("id") Long id);

    @Query("SELECT s FROM Student s LEFT JOIN FETCH s.submissions WHERE s.id = :id")
    Optional<Student> findByIdWithSubmissions(@Param("id") Long id);

    @Query("SELECT s FROM Student s LEFT JOIN FETCH s.quizSubmissions WHERE s.id = :id")
    Optional<Student> findByIdWithQuizSubmissions(@Param("id") Long id);

    @Query("SELECT DISTINCT s FROM Student s JOIN s.enrollments e WHERE e.course.id = :courseId")
    List<Student> findByCourseId(@Param("courseId") Long courseId);
}
