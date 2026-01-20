package mephi.ormfinalnew.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

public record CertificateUpdateRequest(
    @DecimalMin(value = "0.0", message = "Final grade must be at least 0")
    @DecimalMax(value = "100.0", message = "Final grade must not exceed 100")
    Double finalGrade
) {}
