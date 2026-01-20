package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Teacher;
import mephi.ormfinalnew.entity.enums.UserRole;

import java.time.LocalDateTime;

public record TeacherResponse(
    Long id,
    String name,
    String email,
    UserRole role,
    String department,
    String specialization,
    String bio,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static TeacherResponse from(Teacher teacher) {
        return new TeacherResponse(
            teacher.getId(),
            teacher.getName(),
            teacher.getEmail(),
            teacher.getRole(),
            teacher.getDepartment(),
            teacher.getSpecialization(),
            teacher.getBio(),
            teacher.getCreatedAt(),
            teacher.getUpdatedAt()
        );
    }
}
