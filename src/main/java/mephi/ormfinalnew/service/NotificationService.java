package mephi.ormfinalnew.service;

import mephi.ormfinalnew.entity.Notification;
import mephi.ormfinalnew.entity.User;
import mephi.ormfinalnew.exception.EntityNotFoundException;
import mephi.ormfinalnew.repository.NotificationRepository;
import mephi.ormfinalnew.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
        NotificationRepository notificationRepository,
        UserRepository userRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public Notification findById(Long id) {
        return notificationRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Notification", id));
    }

    public Notification findByIdWithUser(Long id) {
        return notificationRepository.findByIdWithUser(id)
            .orElseThrow(() -> new EntityNotFoundException("Notification", id));
    }

    public List<Notification> findAll() {
        return notificationRepository.findAll();
    }

    public List<Notification> findByUserId(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Notification> findUnreadByUserId(Long userId) {
        return notificationRepository.findUnreadByUserId(userId);
    }

    public List<Notification> findRecentByUserId(Long userId, int limit) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
            .limit(limit)
            .toList();
    }

    public long countUnreadByUserId(Long userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }

    @Transactional
    public Notification create(Long userId, String title, String message) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User", userId));

        Notification notification = Notification.builder()
            .user(user)
            .title(title)
            .message(message)
            .isRead(false)
            .build();

        return notificationRepository.save(notification);
    }

    @Transactional
    public Notification save(Notification notification) {
        return notificationRepository.save(notification);
    }

    @Transactional
    public Notification markAsRead(Long notificationId) {
        Notification notification = findById(notificationId);
        notification.setIsRead(true);
        notification.setReadAt(LocalDateTime.now());

        return notificationRepository.save(notification);
    }

    @Transactional
    public Notification markAsUnread(Long notificationId) {
        Notification notification = findById(notificationId);
        notification.setIsRead(false);
        notification.setReadAt(null);

        return notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsReadByUserId(Long userId) {
        List<Notification> unread = notificationRepository.findUnreadByUserId(userId);
        LocalDateTime now = LocalDateTime.now();

        for (Notification notification : unread) {
            notification.setIsRead(true);
            notification.setReadAt(now);
            notificationRepository.save(notification);
        }
    }

    @Transactional
    public void delete(Long id) {
        if (!notificationRepository.existsById(id)) {
            throw new EntityNotFoundException("Notification", id);
        }

        notificationRepository.deleteById(id);
    }

    @Transactional
    public void deleteAllByUserId(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        notificationRepository.deleteAll(notifications);
    }

    @Transactional
    public void deleteReadByUserId(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<Notification> readNotifications = notifications.stream()
            .filter(Notification::getIsRead)
            .toList();

        notificationRepository.deleteAll(readNotifications);
    }

    public long count() {
        return notificationRepository.count();
    }

    public boolean hasUnreadNotifications(Long userId) {
        return notificationRepository.countUnreadByUserId(userId) > 0;
    }

    @Transactional
    public void sendNotificationToUser(Long userId, String title, String message) {
        create(userId, title, message);
    }

    @Transactional
    public void sendNotificationToUsers(List<Long> userIds, String title, String message) {
        for (Long userId : userIds) {
            try {
                create(userId, title, message);
            }
            catch (EntityNotFoundException e) {
                // Skip users that don't exist
            }
        }
    }
}
