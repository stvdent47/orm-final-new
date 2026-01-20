package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.*;
import mephi.ormfinalnew.entity.enums.QuestionType;

public record QuestionCreateRequest(
    @NotNull(message = "Quiz ID is required")
    Long quizId,

    @NotBlank(message = "Text is required")
    @Size(min = 5, max = 2000, message = "Text must be between 5 and 2000 characters")
    String text,

    QuestionType type,

    @Min(value = 1, message = "Points must be at least 1")
    Integer points,

    @Min(value = 0, message = "Order index must be non-negative")
    Integer orderIndex
) {}
