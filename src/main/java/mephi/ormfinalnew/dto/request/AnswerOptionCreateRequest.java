package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AnswerOptionCreateRequest(
    @NotNull(message = "Question ID is required")
    Long questionId,

    @NotBlank(message = "Text is required")
    @Size(min = 1, max = 1000, message = "Text must be between 1 and 1000 characters")
    String text,

    Boolean isCorrect
) {}
