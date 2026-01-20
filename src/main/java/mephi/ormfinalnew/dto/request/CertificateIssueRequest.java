package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CertificateIssueRequest(
    @NotNull(message = "Student ID is required")
    Long studentId,

    @NotNull(message = "Course ID is required")
    Long courseId,

    @DecimalMin(value = "0.0", message = "Final grade must be at least 0")
    @DecimalMax(value = "100.0", message = "Final grade must not exceed 100")
    Double finalGrade
) {}
