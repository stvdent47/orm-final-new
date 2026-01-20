package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Assignment;
import mephi.ormfinalnew.entity.enums.SubmissionStatus;

import java.time.LocalDateTime;
import java.util.List;

public record AssignmentDetailResponse(
    Long id,
    String title,
    String description,
    LocalDateTime dueDate,
    Integer maxScore,
    Long lessonId,
    String lessonTitle,
    Long moduleId,
    Long courseId,
    List<SubmissionSummary> submissions,
    int submissionCount,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public record SubmissionSummary(
        Long id,
        Long studentId,
        String studentName,
        SubmissionStatus status,
        Integer score,
        LocalDateTime submittedAt
    ) {}

    public static AssignmentDetailResponse from(Assignment assignment) {
        Long moduleId = null;
        Long courseId = null;
        if (assignment.getLesson() != null && assignment.getLesson().getModule() != null) {
            moduleId = assignment.getLesson().getModule().getId();
            if (assignment.getLesson().getModule().getCourse() != null) {
                courseId = assignment.getLesson().getModule().getCourse().getId();
            }
        }

        List<SubmissionSummary> submissionSummaries = assignment.getSubmissions().stream()
            .map(s -> new SubmissionSummary(
                s.getId(),
                s.getStudent() != null ? s.getStudent().getId() : null,
                s.getStudent() != null ? s.getStudent().getName() : null,
                s.getStatus(),
                s.getScore(),
                s.getSubmittedAt()
            ))
            .toList();

        return new AssignmentDetailResponse(
            assignment.getId(),
            assignment.getTitle(),
            assignment.getDescription(),
            assignment.getDueDate(),
            assignment.getMaxScore(),
            assignment.getLesson() != null ? assignment.getLesson().getId() : null,
            assignment.getLesson() != null ? assignment.getLesson().getTitle() : null,
            moduleId,
            courseId,
            submissionSummaries,
            submissionSummaries.size(),
            assignment.getCreatedAt(),
            assignment.getUpdatedAt()
        );
    }
}
