package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmissionCreateRequest(
    @NotNull(message = "Student ID is required")
    Long studentId,

    @NotNull(message = "Assignment ID is required")
    Long assignmentId,

    @Size(max = 50000, message = "Content must not exceed 50000 characters")
    String content,

    @Size(max = 500, message = "File URL must not exceed 500 characters")
    String fileUrl
) {}
