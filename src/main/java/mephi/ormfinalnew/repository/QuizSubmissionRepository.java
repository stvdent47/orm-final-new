package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.entity.QuizSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
    List<QuizSubmission> findByStudentId(Long studentId);

    List<QuizSubmission> findByQuizId(Long quizId);

    Optional<QuizSubmission> findByStudentIdAndQuizId(Long studentId, Long quizId);

    boolean existsByStudentIdAndQuizId(Long studentId, Long quizId);

    @Query("SELECT qs FROM QuizSubmission qs JOIN FETCH qs.student JOIN FETCH qs.quiz WHERE qs.id = :id")
    Optional<QuizSubmission> findByIdWithStudentAndQuiz(@Param("id") Long id);

    @Query("SELECT qs FROM QuizSubmission qs JOIN FETCH qs.quiz WHERE qs.student.id = :studentId")
    List<QuizSubmission> findByStudentIdWithQuiz(@Param("studentId") Long studentId);

    @Query("SELECT qs FROM QuizSubmission qs JOIN FETCH qs.student WHERE qs.quiz.id = :quizId")
    List<QuizSubmission> findByQuizIdWithStudent(@Param("quizId") Long quizId);

    @Query("SELECT AVG(qs.percentage) FROM QuizSubmission qs WHERE qs.quiz.id = :quizId")
    Optional<Double> findAveragePercentageByQuizId(@Param("quizId") Long quizId);

    @Query("SELECT COUNT(qs) FROM QuizSubmission qs WHERE qs.quiz.id = :quizId AND qs.passed = true")
    long countPassedByQuizId(@Param("quizId") Long quizId);

    List<QuizSubmission> findByStudentIdAndPassed(Long studentId, Boolean passed);

    @Query("SELECT qs FROM QuizSubmission qs WHERE qs.student.id = :studentId AND qs.quiz.id = :quizId ORDER BY qs.percentage DESC LIMIT 1")
    Optional<QuizSubmission> findBestByStudentIdAndQuizId(@Param("studentId") Long studentId, @Param("quizId") Long quizId);

    long countByStudentId(Long studentId);
}
