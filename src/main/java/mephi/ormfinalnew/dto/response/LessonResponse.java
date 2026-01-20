package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Lesson;

import java.time.LocalDateTime;

public record LessonResponse(
    Long id,
    String title,
    String content,
    String videoUrl,
    Integer orderIndex,
    Integer durationMinutes,
    Long moduleId,
    String moduleTitle,
    Long courseId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static LessonResponse from(Lesson lesson) {
        Long courseId = null;
        if (lesson.getModule() != null && lesson.getModule().getCourse() != null) {
            courseId = lesson.getModule().getCourse().getId();
        }

        return new LessonResponse(
            lesson.getId(),
            lesson.getTitle(),
            lesson.getContent(),
            lesson.getVideoUrl(),
            lesson.getOrderIndex(),
            lesson.getDurationMinutes(),
            lesson.getModule() != null ? lesson.getModule().getId() : null,
            lesson.getModule() != null ? lesson.getModule().getTitle() : null,
            courseId,
            lesson.getCreatedAt(),
            lesson.getUpdatedAt()
        );
    }
}
