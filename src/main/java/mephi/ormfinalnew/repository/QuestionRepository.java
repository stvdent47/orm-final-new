package mephi.ormfinalnew.repository;

import mephi.ormfinalnew.entity.Question;
import mephi.ormfinalnew.entity.enums.QuestionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByQuizIdOrderByOrderIndexAsc(Long quizId);

    List<Question> findByQuizIdAndType(Long quizId, QuestionType type);

    @Query("SELECT q FROM Question q LEFT JOIN FETCH q.options WHERE q.id = :id")
    Optional<Question> findByIdWithOptions(@Param("id") Long id);

    @Query("SELECT q FROM Question q JOIN FETCH q.quiz WHERE q.id = :id")
    Optional<Question> findByIdWithQuiz(@Param("id") Long id);

    @Query("SELECT MAX(q.orderIndex) FROM Question q WHERE q.quiz.id = :quizId")
    Optional<Integer> findMaxOrderIndexByQuizId(@Param("quizId") Long quizId);

    @Query("SELECT COUNT(q) FROM Question q WHERE q.quiz.id = :quizId")
    long countByQuizId(@Param("quizId") Long quizId);

    @Query("SELECT SUM(q.points) FROM Question q WHERE q.quiz.id = :quizId")
    Optional<Integer> sumPointsByQuizId(@Param("quizId") Long quizId);
}
