package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Question;
import mephi.ormfinalnew.entity.enums.QuestionType;

import java.time.LocalDateTime;
import java.util.List;

public record QuestionDetailResponse(
    Long id,
    String text,
    QuestionType type,
    Integer points,
    Integer orderIndex,
    Long quizId,
    String quizTitle,
    List<OptionResponse> options,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public record OptionResponse(
        Long id,
        String text,
        Boolean isCorrect
    ) {}

    public static QuestionDetailResponse from(Question question) {
        List<OptionResponse> optionResponses = question.getOptions().stream()
            .map(o -> new OptionResponse(o.getId(), o.getText(), o.getIsCorrect()))
            .toList();

        return new QuestionDetailResponse(
            question.getId(),
            question.getText(),
            question.getType(),
            question.getPoints(),
            question.getOrderIndex(),
            question.getQuiz() != null ? question.getQuiz().getId() : null,
            question.getQuiz() != null ? question.getQuiz().getTitle() : null,
            optionResponses,
            question.getCreatedAt(),
            question.getUpdatedAt()
        );
    }
}
