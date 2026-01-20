package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.NotNull;

public record EnrollmentCreateRequest(
    @NotNull(message = "Student ID is required")
    Long studentId,

    @NotNull(message = "Course ID is required")
    Long courseId
) {}
