package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.QuizSubmission;

import java.time.LocalDateTime;

public record QuizSubmissionResponse(
    Long id,
    Long studentId,
    String studentName,
    Long quizId,
    String quizTitle,
    Integer score,
    Integer maxScore,
    Double percentage,
    Boolean passed,
    Integer timeSpentSeconds,
    LocalDateTime takenAt,
    LocalDateTime createdAt
) {
    public static QuizSubmissionResponse from(QuizSubmission submission) {
        return new QuizSubmissionResponse(
            submission.getId(),
            submission.getStudent() != null ? submission.getStudent().getId() : null,
            submission.getStudent() != null ? submission.getStudent().getName() : null,
            submission.getQuiz() != null ? submission.getQuiz().getId() : null,
            submission.getQuiz() != null ? submission.getQuiz().getTitle() : null,
            submission.getScore(),
            submission.getMaxScore(),
            submission.getPercentage(),
            submission.getPassed(),
            submission.getTimeSpentSeconds(),
            submission.getTakenAt(),
            submission.getCreatedAt()
        );
    }
}
