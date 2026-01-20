package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Enrollment;
import mephi.ormfinalnew.entity.enums.EnrollmentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EnrollmentResponse(
    Long id,
    Long studentId,
    String studentName,
    String studentEmail,
    Long courseId,
    String courseTitle,
    LocalDate enrollmentDate,
    EnrollmentStatus status,
    LocalDate completionDate,
    Integer progress,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static EnrollmentResponse from(Enrollment enrollment) {
        return new EnrollmentResponse(
            enrollment.getId(),
            enrollment.getStudent() != null ? enrollment.getStudent().getId() : null,
            enrollment.getStudent() != null ? enrollment.getStudent().getName() : null,
            enrollment.getStudent() != null ? enrollment.getStudent().getEmail() : null,
            enrollment.getCourse() != null ? enrollment.getCourse().getId() : null,
            enrollment.getCourse() != null ? enrollment.getCourse().getTitle() : null,
            enrollment.getEnrollmentDate(),
            enrollment.getStatus(),
            enrollment.getCompletionDate(),
            enrollment.getProgress(),
            enrollment.getCreatedAt(),
            enrollment.getUpdatedAt()
        );
    }
}
