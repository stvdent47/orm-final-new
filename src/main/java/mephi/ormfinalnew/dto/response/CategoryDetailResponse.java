package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Category;

import java.time.LocalDateTime;
import java.util.List;

public record CategoryDetailResponse(
    Long id,
    String name,
    String description,
    List<CourseResponse> courses,
    int courseCount,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static CategoryDetailResponse from(Category category) {
        List<CourseResponse> courseResponses = category.getCourses() != null
            ? category.getCourses().stream().map(CourseResponse::from).toList()
            : List.of();

        return new CategoryDetailResponse(
            category.getId(),
            category.getName(),
            category.getDescription(),
            courseResponses,
            courseResponses.size(),
            category.getCreatedAt(),
            category.getUpdatedAt()
        );
    }
}
