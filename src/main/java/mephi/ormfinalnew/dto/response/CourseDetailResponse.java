package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Course;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public record CourseDetailResponse(
    Long id,
    String title,
    String description,
    Integer durationHours,
    LocalDate startDate,
    LocalDate endDate,
    Boolean isPublished,
    TeacherSummary teacher,
    CategorySummary category,
    List<ModuleSummary> modules,
    Set<TagSummary> tags,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public record TeacherSummary(Long id, String name, String email, String department) {}
    public record CategorySummary(Long id, String name) {}
    public record ModuleSummary(Long id, String title, Integer orderIndex, int lessonCount) {}
    public record TagSummary(Long id, String name) {}

    public static CourseDetailResponse from(Course course) {
        TeacherSummary teacherSummary = null;
        if (course.getTeacher() != null) {
            teacherSummary = new TeacherSummary(
                course.getTeacher().getId(),
                course.getTeacher().getName(),
                course.getTeacher().getEmail(),
                course.getTeacher().getDepartment()
            );
        }

        CategorySummary categorySummary = null;
        if (course.getCategory() != null) {
            categorySummary = new CategorySummary(
                course.getCategory().getId(),
                course.getCategory().getName()
            );
        }

        List<ModuleSummary> moduleSummaries = course.getModules().stream()
            .map(m -> new ModuleSummary(
                m.getId(),
                m.getTitle(),
                m.getOrderIndex(),
                m.getLessons() != null ? m.getLessons().size() : 0
            ))
            .toList();

        Set<TagSummary> tagSummaries = course.getTags().stream()
            .map(t -> new TagSummary(t.getId(), t.getName()))
            .collect(Collectors.toSet());

        return new CourseDetailResponse(
            course.getId(),
            course.getTitle(),
            course.getDescription(),
            course.getDurationHours(),
            course.getStartDate(),
            course.getEndDate(),
            course.getIsPublished(),
            teacherSummary,
            categorySummary,
            moduleSummaries,
            tagSummaries,
            course.getCreatedAt(),
            course.getUpdatedAt()
        );
    }
}
