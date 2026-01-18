package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.entity.Submission;
import mephi.ormfinalnew.entity.enums.SubmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByStudentId(Long studentId);

    List<Submission> findByAssignmentId(Long assignmentId);

    Optional<Submission> findByStudentIdAndAssignmentId(Long studentId, Long assignmentId);

    boolean existsByStudentIdAndAssignmentId(Long studentId, Long assignmentId);

    List<Submission> findByStatus(SubmissionStatus status);

    @Query("SELECT s FROM Submission s JOIN FETCH s.student JOIN FETCH s.assignment WHERE s.id = :id")
    Optional<Submission> findByIdWithStudentAndAssignment(@Param("id") Long id);

    @Query("SELECT s FROM Submission s JOIN FETCH s.assignment WHERE s.student.id = :studentId")
    List<Submission> findByStudentIdWithAssignment(@Param("studentId") Long studentId);

    @Query("SELECT s FROM Submission s JOIN FETCH s.student WHERE s.assignment.id = :assignmentId")
    List<Submission> findByAssignmentIdWithStudent(@Param("assignmentId") Long assignmentId);

    @Query("SELECT s FROM Submission s WHERE s.status = 'SUBMITTED' ORDER BY s.submittedAt ASC")
    List<Submission> findPendingReview();

    @Query("SELECT AVG(s.score) FROM Submission s WHERE s.assignment.id = :assignmentId AND s.score IS NOT NULL")
    Optional<Double> findAverageScoreByAssignmentId(@Param("assignmentId") Long assignmentId);

    @Query("SELECT COUNT(s) FROM Submission s WHERE s.student.id = :studentId AND s.status = 'GRADED'")
    long countGradedByStudentId(@Param("studentId") Long studentId);
}
