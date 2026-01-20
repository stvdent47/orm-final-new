package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Assignment;

import java.time.LocalDateTime;

public record AssignmentResponse(
    Long id,
    String title,
    String description,
    LocalDateTime dueDate,
    Integer maxScore,
    Long lessonId,
    String lessonTitle,
    Long moduleId,
    Long courseId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static AssignmentResponse from(Assignment assignment) {
        Long moduleId = null;
        Long courseId = null;
        if (assignment.getLesson() != null && assignment.getLesson().getModule() != null) {
            moduleId = assignment.getLesson().getModule().getId();
            if (assignment.getLesson().getModule().getCourse() != null) {
                courseId = assignment.getLesson().getModule().getCourse().getId();
            }
        }

        return new AssignmentResponse(
            assignment.getId(),
            assignment.getTitle(),
            assignment.getDescription(),
            assignment.getDueDate(),
            assignment.getMaxScore(),
            assignment.getLesson() != null ? assignment.getLesson().getId() : null,
            assignment.getLesson() != null ? assignment.getLesson().getTitle() : null,
            moduleId,
            courseId,
            assignment.getCreatedAt(),
            assignment.getUpdatedAt()
        );
    }
}
