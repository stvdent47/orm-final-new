package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LessonCreateRequest(
    @NotNull(message = "Module ID is required")
    Long moduleId,

    @NotBlank(message = "Title is required")
    @Size(min = 2, max = 200, message = "Title must be between 2 and 200 characters")
    String title,

    @Size(max = 50000, message = "Content must not exceed 50000 characters")
    String content,

    @Size(max = 500, message = "Video URL must not exceed 500 characters")
    String videoUrl,

    @Min(value = 0, message = "Order index must be non-negative")
    Integer orderIndex,

    @Min(value = 1, message = "Duration must be at least 1 minute")
    Integer durationMinutes
) {}
