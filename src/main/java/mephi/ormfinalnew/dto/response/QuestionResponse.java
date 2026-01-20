package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Question;
import mephi.ormfinalnew.entity.enums.QuestionType;

import java.time.LocalDateTime;

public record QuestionResponse(
    Long id,
    String text,
    QuestionType type,
    Integer points,
    Integer orderIndex,
    Long quizId,
    String quizTitle,
    int optionCount,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static QuestionResponse from(Question question) {
        return new QuestionResponse(
            question.getId(),
            question.getText(),
            question.getType(),
            question.getPoints(),
            question.getOrderIndex(),
            question.getQuiz() != null ? question.getQuiz().getId() : null,
            question.getQuiz() != null ? question.getQuiz().getTitle() : null,
            question.getOptions() != null ? question.getOptions().size() : 0,
            question.getCreatedAt(),
            question.getUpdatedAt()
        );
    }
}
