package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AssignmentUpdateRequest(
    @Size(min = 2, max = 200, message = "Title must be between 2 and 200 characters")
    String title,

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    String description,

    LocalDateTime dueDate,

    @Min(value = 1, message = "Max score must be at least 1")
    @Max(value = 1000, message = "Max score must not exceed 1000")
    Integer maxScore
) {}
