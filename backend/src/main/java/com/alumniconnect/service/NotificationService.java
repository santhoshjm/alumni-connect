package com.alumniconnect.service;

import com.alumniconnect.entity.Notification;
import com.alumniconnect.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public List<Notification> getNotificationsForUser(Long userId, String role) {
        return notificationRepository.findByUserIdAndUserRoleOrderByCreatedAtDesc(userId, role);
    }

    public long getUnreadCount(Long userId, String role) {
        return notificationRepository.countByUserIdAndUserRoleAndIsReadFalse(userId, role);
    }

    public void markAllAsRead(Long userId, String role) {
        List<Notification> list = notificationRepository.findByUserIdAndUserRoleOrderByCreatedAtDesc(userId, role);
        list.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(list);
    }

    public Notification sendNotification(Long userId, String role, String title, String message, String type) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setUserRole(role);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        return notificationRepository.save(notification);
    }
}
