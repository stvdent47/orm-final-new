package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmissionGradeRequest(
    @NotNull(message = "Score is required")
    @Min(value = 0, message = "Score must be non-negative")
    Integer score,

    @Size(max = 2000, message = "Feedback must not exceed 2000 characters")
    String feedback
) {}
