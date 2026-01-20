package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ModuleCreateRequest(
    @NotNull(message = "Course ID is required")
    Long courseId,

    @NotBlank(message = "Title is required")
    @Size(min = 2, max = 200, message = "Title must be between 2 and 200 characters")
    String title,

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    String description,

    @Min(value = 0, message = "Order index must be non-negative")
    Integer orderIndex
) {}
