package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.Size;

public record AnswerOptionUpdateRequest(
    @Size(min = 1, max = 1000, message = "Text must be between 1 and 1000 characters")
    String text,

    Boolean isCorrect
) {}
