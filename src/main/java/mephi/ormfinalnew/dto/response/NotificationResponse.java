package mephi.ormfinalnew.dto.response;

import mephi.ormfinalnew.entity.Notification;

import java.time.LocalDateTime;

public record NotificationResponse(
    Long id,
    Long userId,
    String userName,
    String title,
    String message,
    Boolean isRead,
    LocalDateTime readAt,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
            notification.getId(),
            notification.getUser() != null ? notification.getUser().getId() : null,
            notification.getUser() != null ? notification.getUser().getName() : null,
            notification.getTitle(),
            notification.getMessage(),
            notification.getIsRead(),
            notification.getReadAt(),
            notification.getCreatedAt(),
            notification.getUpdatedAt()
        );
    }
}
