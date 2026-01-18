package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.entity.AnswerOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnswerOptionRepository extends JpaRepository<AnswerOption, Long> {
    List<AnswerOption> findByQuestionId(Long questionId);

    List<AnswerOption> findByQuestionIdAndIsCorrect(Long questionId, Boolean isCorrect);

    @Query("SELECT a FROM AnswerOption a JOIN FETCH a.question WHERE a.id = :id")
    Optional<AnswerOption> findByIdWithQuestion(@Param("id") Long id);

    @Query("SELECT a FROM AnswerOption a WHERE a.question.id = :questionId AND a.isCorrect = true")
    List<AnswerOption> findCorrectByQuestionId(@Param("questionId") Long questionId);

    @Query("SELECT COUNT(a) FROM AnswerOption a WHERE a.question.id = :questionId")
    long countByQuestionId(@Param("questionId") Long questionId);

    @Query("SELECT COUNT(a) FROM AnswerOption a WHERE a.question.id = :questionId AND a.isCorrect = true")
    long countCorrectByQuestionId(@Param("questionId") Long questionId);
}
