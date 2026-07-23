package vrms.project.service;



import vrms.project.ApiResponse.*;
import vrms.project.Dto.*;
import vrms.project.entity.*;
import org.springframework.data.domain.Page;

public interface NotificationService {

    // Internal use – create a single notification
    Notification createNotification(User user, String title, String message,
                                    NotificationType type, Long referenceId);

    // Customer: get paginated notifications
    Page<NotificationResponse> getMyNotifications(Long userId, int page, int size);

    // Customer: unread count
    long getUnreadCount(Long userId);

    // Customer: mark one as read
    void markAsRead(Long notificationId, Long userId);

    // Customer: mark all as read
    void markAllAsRead(Long userId);

    // Admin: broadcast
    void broadcast(BroadcastNotificationRequest request);
}