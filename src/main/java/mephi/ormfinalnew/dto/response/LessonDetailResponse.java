package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Lesson;

import java.time.LocalDateTime;
import java.util.List;

public record LessonDetailResponse(
    Long id,
    String title,
    String content,
    String videoUrl,
    Integer orderIndex,
    Integer durationMinutes,
    Long moduleId,
    String moduleTitle,
    Long courseId,
    List<AssignmentSummary> assignments,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public record AssignmentSummary(Long id, String title, Integer maxScore, LocalDateTime dueDate) {}

    public static LessonDetailResponse from(Lesson lesson) {
        Long courseId = null;
        if (lesson.getModule() != null && lesson.getModule().getCourse() != null) {
            courseId = lesson.getModule().getCourse().getId();
        }

        List<AssignmentSummary> assignmentSummaries = lesson.getAssignments().stream()
            .map(a -> new AssignmentSummary(
                a.getId(),
                a.getTitle(),
                a.getMaxScore(),
                a.getDueDate()
            ))
            .toList();

        return new LessonDetailResponse(
            lesson.getId(),
            lesson.getTitle(),
            lesson.getContent(),
            lesson.getVideoUrl(),
            lesson.getOrderIndex(),
            lesson.getDurationMinutes(),
            lesson.getModule() != null ? lesson.getModule().getId() : null,
            lesson.getModule() != null ? lesson.getModule().getTitle() : null,
            courseId,
            assignmentSummaries,
            lesson.getCreatedAt(),
            lesson.getUpdatedAt()
        );
    }
}
