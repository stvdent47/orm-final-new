package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Module;

import java.time.LocalDateTime;

public record ModuleResponse(
    Long id,
    String title,
    String description,
    Integer orderIndex,
    Long courseId,
    String courseTitle,
    boolean hasQuiz,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static ModuleResponse from(Module module) {
        return new ModuleResponse(
            module.getId(),
            module.getTitle(),
            module.getDescription(),
            module.getOrderIndex(),
            module.getCourse() != null ? module.getCourse().getId() : null,
            module.getCourse() != null ? module.getCourse().getTitle() : null,
            module.getQuiz() != null,
            module.getCreatedAt(),
            module.getUpdatedAt()
        );
    }
}
