package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Module;

import java.time.LocalDateTime;
import java.util.List;

public record ModuleDetailResponse(
    Long id,
    String title,
    String description,
    Integer orderIndex,
    Long courseId,
    String courseTitle,
    List<LessonSummary> lessons,
    QuizSummary quiz,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public record LessonSummary(Long id, String title, Integer orderIndex, Integer durationMinutes) {}
    public record QuizSummary(Long id, String title, Integer passingScore) {}

    public static ModuleDetailResponse from(Module module) {
        List<LessonSummary> lessonSummaries = module.getLessons().stream()
            .map(l -> new LessonSummary(
                l.getId(),
                l.getTitle(),
                l.getOrderIndex(),
                l.getDurationMinutes()
            ))
            .toList();

        QuizSummary quizSummary = null;
        if (module.getQuiz() != null) {
            quizSummary = new QuizSummary(
                module.getQuiz().getId(),
                module.getQuiz().getTitle(),
                module.getQuiz().getPassingScore()
            );
        }

        return new ModuleDetailResponse(
            module.getId(),
            module.getTitle(),
            module.getDescription(),
            module.getOrderIndex(),
            module.getCourse() != null ? module.getCourse().getId() : null,
            module.getCourse() != null ? module.getCourse().getTitle() : null,
            lessonSummaries,
            quizSummary,
            module.getCreatedAt(),
            module.getUpdatedAt()
        );
    }
}
