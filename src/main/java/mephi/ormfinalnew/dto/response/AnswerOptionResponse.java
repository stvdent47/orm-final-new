package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.AnswerOption;

import java.time.LocalDateTime;

public record AnswerOptionResponse(
    Long id,
    String text,
    Boolean isCorrect,
    Long questionId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static AnswerOptionResponse from(AnswerOption option) {
        return new AnswerOptionResponse(
            option.getId(),
            option.getText(),
            option.getIsCorrect(),
            option.getQuestion() != null ? option.getQuestion().getId() : null,
            option.getCreatedAt(),
            option.getUpdatedAt()
        );
    }
}
