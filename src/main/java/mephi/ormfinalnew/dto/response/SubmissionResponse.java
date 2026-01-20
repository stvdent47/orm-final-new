package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Submission;
import mephi.ormfinalnew.entity.enums.SubmissionStatus;

import java.time.LocalDateTime;

public record SubmissionResponse(
    Long id,
    Long studentId,
    String studentName,
    Long assignmentId,
    String assignmentTitle,
    String content,
    String fileUrl,
    SubmissionStatus status,
    Integer score,
    Integer maxScore,
    String feedback,
    LocalDateTime submittedAt,
    LocalDateTime gradedAt,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static SubmissionResponse from(Submission submission) {
        return new SubmissionResponse(
            submission.getId(),
            submission.getStudent() != null ? submission.getStudent().getId() : null,
            submission.getStudent() != null ? submission.getStudent().getName() : null,
            submission.getAssignment() != null ? submission.getAssignment().getId() : null,
            submission.getAssignment() != null ? submission.getAssignment().getTitle() : null,
            submission.getContent(),
            submission.getFileUrl(),
            submission.getStatus(),
            submission.getScore(),
            submission.getAssignment() != null ? submission.getAssignment().getMaxScore() : null,
            submission.getFeedback(),
            submission.getSubmittedAt(),
            submission.getGradedAt(),
            submission.getCreatedAt(),
            submission.getUpdatedAt()
        );
    }
}
