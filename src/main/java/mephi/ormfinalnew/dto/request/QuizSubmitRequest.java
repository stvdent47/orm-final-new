package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.*;

import java.util.Map;

public record QuizSubmitRequest(
    @NotNull(message = "Student ID is required")
    Long studentId,

    @NotNull(message = "Quiz ID is required")
    Long quizId,

    @NotNull(message = "Answers are required")
    Map<Long, Long> answers,

    @Min(value = 0, message = "Time spent must be non-negative")
    Integer timeSpentSeconds
) {}
