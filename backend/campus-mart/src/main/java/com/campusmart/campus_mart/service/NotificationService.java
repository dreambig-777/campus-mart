package com.campusmart.campus_mart.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.campusmart.campus_mart.model.Notification;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.repository.NotificationRepository;
import com.campusmart.campus_mart.repository.UserRepository;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    public Notification createNotification(Long userId, String message) {
        @SuppressWarnings("null")
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            return null;
        }

        Notification notification = new Notification();
        notification.setUser(user.get());
        notification.setTitle("Notification");
        notification.setMessage(message);
        notification.setType("general");
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        return notificationRepository.save(notification);
    }

    public List<Notification> getUserNotifications(Long userId) {
        @SuppressWarnings("null")
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            return List.of();
        }
        return notificationRepository.findByUserOrderByCreatedAtDesc(user.get());
    }

    public List<Notification> getUnreadNotifications(Long userId) {
        @SuppressWarnings("null")
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            return List.of();
        }
        return notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user.get());
    }

    public Notification markAsRead(Long id) {
        @SuppressWarnings("null")
        Optional<Notification> notification = notificationRepository.findById(id);
        if (notification.isEmpty()) {
            return null;
        }

        Notification notif = notification.get();
        notif.setIsRead(true);
        return notificationRepository.save(notif);
    }

    public Notification markAsUnread(Long id) {
        @SuppressWarnings("null")
        Optional<Notification> notification = notificationRepository.findById(id);
        if (notification.isEmpty()) {
            return null;
        }

        Notification notif = notification.get();
        notif.setIsRead(false);
        return notificationRepository.save(notif);
    }

    public Optional<Notification> getNotification(Long id) {
        @SuppressWarnings("null")
        Optional<Notification> result = notificationRepository.findById(id);
        return result;
    }

    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }

    public void clearAllNotifications(Long userId) {
        @SuppressWarnings("null")
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) {
            notificationRepository.deleteByUser(user.get());
        }
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public int getUnreadCount(Long userId) {
        @SuppressWarnings("null")
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            return 0;
        }
        return (int) notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user.get()).stream().count();
    }
}
