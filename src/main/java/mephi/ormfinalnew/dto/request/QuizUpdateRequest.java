package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record QuizUpdateRequest(
    @Size(min = 2, max = 200, message = "Title must be between 2 and 200 characters")
    String title,

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    String description,

    @Min(value = 0, message = "Passing score must be non-negative")
    @Max(value = 100, message = "Passing score must not exceed 100")
    Integer passingScore,

    @Min(value = 1, message = "Time limit must be at least 1 minute")
    Integer timeLimitMinutes
) {}
