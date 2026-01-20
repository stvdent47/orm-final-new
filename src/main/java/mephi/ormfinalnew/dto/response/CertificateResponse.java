package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Certificate;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CertificateResponse(
    Long id,
    Long studentId,
    String studentName,
    String studentEmail,
    Long courseId,
    String courseTitle,
    String certificateNumber,
    LocalDate issueDate,
    Double finalGrade,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static CertificateResponse from(Certificate certificate) {
        return new CertificateResponse(
            certificate.getId(),
            certificate.getStudent() != null ? certificate.getStudent().getId() : null,
            certificate.getStudent() != null ? certificate.getStudent().getName() : null,
            certificate.getStudent() != null ? certificate.getStudent().getEmail() : null,
            certificate.getCourse() != null ? certificate.getCourse().getId() : null,
            certificate.getCourse() != null ? certificate.getCourse().getTitle() : null,
            certificate.getCertificateNumber(),
            certificate.getIssueDate(),
            certificate.getFinalGrade(),
            certificate.getCreatedAt(),
            certificate.getUpdatedAt()
        );
    }
}
