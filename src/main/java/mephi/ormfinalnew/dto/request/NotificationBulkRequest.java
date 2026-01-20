package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record NotificationBulkRequest(
    @NotEmpty(message = "At least one user ID is required")
    List<Long> userIds,

    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    String title,

    @Size(max = 2000, message = "Message must not exceed 2000 characters")
    String message
) {}
