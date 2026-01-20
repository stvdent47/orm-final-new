package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Quiz;
import mephi.ormfinalnew.entity.enums.QuestionType;

import java.time.LocalDateTime;
import java.util.List;

public record QuizDetailResponse(
    Long id,
    String title,
    String description,
    Integer timeLimitMinutes,
    Integer passingScore,
    Long moduleId,
    String moduleTitle,
    Long courseId,
    List<QuestionSummary> questions,
    int totalPoints,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public record QuestionSummary(
        Long id,
        String text,
        QuestionType type,
        Integer points,
        Integer orderIndex,
        List<OptionSummary> options
    ) {}

    public record OptionSummary(
        Long id,
        String text,
        Boolean isCorrect
    ) {}

    public static QuizDetailResponse from(Quiz quiz) {
        Long courseId = null;
        if (quiz.getModule() != null && quiz.getModule().getCourse() != null) {
            courseId = quiz.getModule().getCourse().getId();
        }

        List<QuestionSummary> questionSummaries = quiz.getQuestions().stream()
            .map(q -> new QuestionSummary(
                q.getId(),
                q.getText(),
                q.getType(),
                q.getPoints(),
                q.getOrderIndex(),
                q.getOptions().stream()
                    .map(o -> new OptionSummary(o.getId(), o.getText(), o.getIsCorrect()))
                    .toList()
            ))
            .toList();

        int totalPoints = quiz.getQuestions().stream()
            .mapToInt(q -> q.getPoints() != null ? q.getPoints() : 0)
            .sum();

        return new QuizDetailResponse(
            quiz.getId(),
            quiz.getTitle(),
            quiz.getDescription(),
            quiz.getTimeLimitMinutes(),
            quiz.getPassingScore(),
            quiz.getModule() != null ? quiz.getModule().getId() : null,
            quiz.getModule() != null ? quiz.getModule().getTitle() : null,
            courseId,
            questionSummaries,
            totalPoints,
            quiz.getCreatedAt(),
            quiz.getUpdatedAt()
        );
    }
}
