package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import mephi.ormfinalnew.entity.enums.EnrollmentStatus;

public record EnrollmentUpdateRequest(
    EnrollmentStatus status,

    @Min(value = 0, message = "Progress must be at least 0")
    @Max(value = 100, message = "Progress must not exceed 100")
    Integer progress
) {}
