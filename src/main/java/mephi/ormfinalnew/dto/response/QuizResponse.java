package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Quiz;

import java.time.LocalDateTime;

public record QuizResponse(
    Long id,
    String title,
    String description,
    Integer timeLimitMinutes,
    Integer passingScore,
    Long moduleId,
    String moduleTitle,
    Long courseId,
    int questionCount,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static QuizResponse from(Quiz quiz) {
        Long courseId = null;
        if (quiz.getModule() != null && quiz.getModule().getCourse() != null) {
            courseId = quiz.getModule().getCourse().getId();
        }

        return new QuizResponse(
            quiz.getId(),
            quiz.getTitle(),
            quiz.getDescription(),
            quiz.getTimeLimitMinutes(),
            quiz.getPassingScore(),
            quiz.getModule() != null ? quiz.getModule().getId() : null,
            quiz.getModule() != null ? quiz.getModule().getTitle() : null,
            courseId,
            quiz.getQuestions() != null ? quiz.getQuestions().size() : 0,
            quiz.getCreatedAt(),
            quiz.getUpdatedAt()
        );
    }
}
