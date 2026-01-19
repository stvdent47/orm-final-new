package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    List<Certificate> findByStudentId(Long studentId);

    List<Certificate> findByCourseId(Long courseId);

    Optional<Certificate> findByStudentIdAndCourseId(Long studentId, Long courseId);

    Optional<Certificate> findByCertificateNumber(String certificateNumber);

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    boolean existsByCertificateNumber(String certificateNumber);

    @Query("SELECT c FROM Certificate c JOIN FETCH c.student JOIN FETCH c.course WHERE c.id = :id")
    Optional<Certificate> findByIdWithStudentAndCourse(@Param("id") Long id);

    @Query("SELECT c FROM Certificate c JOIN FETCH c.course WHERE c.student.id = :studentId")
    List<Certificate> findByStudentIdWithCourse(@Param("studentId") Long studentId);

    @Query("SELECT COUNT(c) FROM Certificate c WHERE c.course.id = :courseId")
    long countByCourseId(@Param("courseId") Long courseId);

    long countByStudentId(Long studentId);
}
