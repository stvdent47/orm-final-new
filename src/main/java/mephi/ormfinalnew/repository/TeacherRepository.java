package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Teacher> findByDepartment(String department);

    List<Teacher> findBySpecialization(String specialization);

    @Query("SELECT t FROM Teacher t LEFT JOIN FETCH t.courses WHERE t.id = :id")
    Optional<Teacher> findByIdWithCourses(@Param("id") Long id);

    @Query("SELECT DISTINCT t FROM Teacher t JOIN t.courses c WHERE c.category.id = :categoryId")
    List<Teacher> findByCategoryId(@Param("categoryId") Long categoryId);
}
