package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Course;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CourseResponse(
    Long id,
    String title,
    String description,
    Integer durationHours,
    LocalDate startDate,
    LocalDate endDate,
    Boolean isPublished,
    Long teacherId,
    String teacherName,
    Long categoryId,
    String categoryName,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static CourseResponse from(Course course) {
        return new CourseResponse(
            course.getId(),
            course.getTitle(),
            course.getDescription(),
            course.getDurationHours(),
            course.getStartDate(),
            course.getEndDate(),
            course.getIsPublished(),
            course.getTeacher() != null ? course.getTeacher().getId() : null,
            course.getTeacher() != null ? course.getTeacher().getName() : null,
            course.getCategory() != null ? course.getCategory().getId() : null,
            course.getCategory() != null ? course.getCategory().getName() : null,
            course.getCreatedAt(),
            course.getUpdatedAt()
        );
    }
}
