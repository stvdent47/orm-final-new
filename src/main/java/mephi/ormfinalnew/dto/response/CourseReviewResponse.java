package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.CourseReview;

import java.time.LocalDateTime;

public record CourseReviewResponse(
    Long id,
    Long studentId,
    String studentName,
    Long courseId,
    String courseTitle,
    Integer rating,
    String comment,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static CourseReviewResponse from(CourseReview review) {
        return new CourseReviewResponse(
            review.getId(),
            review.getStudent() != null ? review.getStudent().getId() : null,
            review.getStudent() != null ? review.getStudent().getName() : null,
            review.getCourse() != null ? review.getCourse().getId() : null,
            review.getCourse() != null ? review.getCourse().getTitle() : null,
            review.getRating(),
            review.getComment(),
            review.getCreatedAt(),
            review.getUpdatedAt()
        );
    }
}
