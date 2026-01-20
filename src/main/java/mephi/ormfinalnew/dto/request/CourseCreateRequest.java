package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

public record CourseCreateRequest(
    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
    String title,

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    String description,

    @NotNull(message = "Teacher ID is required")
    Long teacherId,

    Long categoryId,

    @Min(value = 1, message = "Duration must be at least 1 hour")
    Integer durationHours,

    LocalDate startDate,

    LocalDate endDate,

    Set<Long> tagIds
) {}
