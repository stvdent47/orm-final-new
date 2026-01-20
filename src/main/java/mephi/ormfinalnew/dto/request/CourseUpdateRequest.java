package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

public record CourseUpdateRequest(
    @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
    String title,

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    String description,

    Long teacherId,

    Long categoryId,

    @Min(value = 1, message = "Duration must be at least 1 hour")
    Integer durationHours,

    LocalDate startDate,

    LocalDate endDate,

    Boolean isPublished,

    Set<Long> tagIds
) {}
