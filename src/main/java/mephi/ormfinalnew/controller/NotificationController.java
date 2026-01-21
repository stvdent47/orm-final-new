package mephi.ormfinalnew.controller;

import jakarta.validation.Valid;
import mephi.ormfinalnew.dto.request.NotificationBulkRequest;
import mephi.ormfinalnew.dto.request.NotificationCreateRequest;
import mephi.ormfinalnew.dto.response.NotificationResponse;
import mephi.ormfinalnew.entity.Notification;
import mephi.ormfinalnew.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAllNotifications() {
        List<NotificationResponse> notifications = notificationService.findAll().stream()
            .map(NotificationResponse::from)
            .toList();

        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotificationById(@PathVariable Long id) {
        Notification notification = notificationService.findByIdWithUser(id);
        return ResponseEntity.ok(NotificationResponse.from(notification));
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByUserId(@PathVariable Long userId) {
        List<NotificationResponse> notifications = notificationService.findByUserId(userId).stream()
            .map(NotificationResponse::from)
            .toList();

        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/by-user/{userId}/unread")
    public ResponseEntity<List<NotificationResponse>> getUnreadNotificationsByUserId(@PathVariable Long userId) {
        List<NotificationResponse> notifications = notificationService.findUnreadByUserId(userId).stream()
            .map(NotificationResponse::from)
            .toList();

        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/by-user/{userId}/recent")
    public ResponseEntity<List<NotificationResponse>> getRecentNotificationsByUserId(
        @PathVariable Long userId,
        @RequestParam(defaultValue = "10") int limit
    ) {
        List<NotificationResponse> notifications = notificationService.findRecentByUserId(userId, limit).stream()
            .map(NotificationResponse::from)
            .toList();

        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/by-user/{userId}/unread/count")
    public ResponseEntity<Long> countUnreadNotificationsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.countUnreadByUserId(userId));
    }

    @GetMapping("/by-user/{userId}/has-unread")
    public ResponseEntity<Boolean> hasUnreadNotifications(@PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.hasUnreadNotifications(userId));
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> createNotification(@Valid @RequestBody NotificationCreateRequest request) {
        Notification notification = notificationService.create(
            request.userId(),
            request.title(),
            request.message()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(NotificationResponse.from(notification));
    }

    @PostMapping("/send")
    public ResponseEntity<NotificationResponse> sendNotification(
        @RequestParam Long userId,
        @RequestParam String title,
        @RequestParam(required = false) String message
    ) {
        Notification notification = notificationService.create(userId, title, message);
        return ResponseEntity.status(HttpStatus.CREATED).body(NotificationResponse.from(notification));
    }

    @PostMapping("/send-bulk")
    public ResponseEntity<Void> sendBulkNotifications(@Valid @RequestBody NotificationBulkRequest request) {
        notificationService.sendNotificationToUsers(
            request.userIds(),
            request.title(),
            request.message()
        );

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PatchMapping("/{id}/mark-read")
    public ResponseEntity<NotificationResponse> markAsRead(@PathVariable Long id) {
        Notification notification = notificationService.markAsRead(id);
        return ResponseEntity.ok(NotificationResponse.from(notification));
    }

    @PatchMapping("/{id}/mark-unread")
    public ResponseEntity<NotificationResponse> markAsUnread(@PathVariable Long id) {
        Notification notification = notificationService.markAsUnread(id);
        return ResponseEntity.ok(NotificationResponse.from(notification));
    }

    @PatchMapping("/by-user/{userId}/mark-all-read")
    public ResponseEntity<Void> markAllAsReadByUserId(@PathVariable Long userId) {
        notificationService.markAllAsReadByUserId(userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        notificationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-user/{userId}")
    public ResponseEntity<Void> deleteAllNotificationsByUserId(@PathVariable Long userId) {
        notificationService.deleteAllByUserId(userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-user/{userId}/read")
    public ResponseEntity<Void> deleteReadNotificationsByUserId(@PathVariable Long userId) {
        notificationService.deleteReadByUserId(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countNotifications() {
        return ResponseEntity.ok(notificationService.count());
    }
}
