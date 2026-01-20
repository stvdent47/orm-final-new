package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Admin;
import mephi.ormfinalnew.entity.enums.UserRole;

import java.time.LocalDateTime;

public record AdminResponse(
    Long id,
    String name,
    String email,
    UserRole role,
    Integer adminLevel,
    String department,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static AdminResponse from(Admin admin) {
        return new AdminResponse(
            admin.getId(),
            admin.getName(),
            admin.getEmail(),
            admin.getRole(),
            admin.getAdminLevel(),
            admin.getDepartment(),
            admin.getCreatedAt(),
            admin.getUpdatedAt()
        );
    }
}
