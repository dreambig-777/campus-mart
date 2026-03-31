package com.campusmart.campus_mart.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.campusmart.campus_mart.dto.NotificationResponse;
import com.campusmart.campus_mart.model.Notification;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.repository.NotificationRepository;
import com.campusmart.campus_mart.repository.UserRepository;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/{userId}")
    @SuppressWarnings("null")
    public ResponseEntity<NotificationResponse> createNotification(
            @PathVariable Long userId,
            @RequestParam String message,
            @RequestParam(required = false, defaultValue = "general") String type,
            @RequestParam(required = false) String title) {
        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) return ResponseEntity.notFound().build();

            Notification notification = new Notification();
            notification.setUser(user);
            notification.setTitle(title != null ? title : "Notification");
            notification.setMessage(message);
            notification.setType(type);
            notification.setIsRead(false);
            notification.setCreatedAt(LocalDateTime.now());

            Notification savedNotification = notificationRepository.save(notification);

            return ResponseEntity.ok(new NotificationResponse(
                savedNotification.getId(),
                savedNotification.getTitle(),
                savedNotification.getMessage(),
                savedNotification.getType(),
                savedNotification.getIsRead(),
                savedNotification.getCreatedAt()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/user/{userId}")
    @SuppressWarnings("null")
    public ResponseEntity<List<NotificationResponse>> getUserNotifications(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) return ResponseEntity.notFound().build();

            List<Notification> notifications = notificationRepository.findByUserOrderByCreatedAtDesc(user);
            List<NotificationResponse> responses = notifications.stream()
                .map(n -> new NotificationResponse(
                    n.getId(),
                    n.getTitle(),
                    n.getMessage(),
                    n.getType(),
                    n.getIsRead(),
                    n.getCreatedAt()
                ))
                .toList();
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/user/{userId}/unread")
    @SuppressWarnings("null")
    public ResponseEntity<List<NotificationResponse>> getUnreadNotifications(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) return ResponseEntity.notFound().build();

            List<Notification> notifications = notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
            List<NotificationResponse> responses = notifications.stream()
                .map(n -> new NotificationResponse(
                    n.getId(),
                    n.getTitle(),
                    n.getMessage(),
                    n.getType(),
                    n.getIsRead(),
                    n.getCreatedAt()
                ))
                .toList();
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/{id}/mark-read")
    @SuppressWarnings("null")
    public ResponseEntity<NotificationResponse> markAsRead(@PathVariable Long id) {
        try {
            Notification notification = notificationRepository.findById(id).orElse(null);
            if (notification == null) return ResponseEntity.notFound().build();

            notification.setIsRead(true);
            Notification updated = notificationRepository.save(notification);

            return ResponseEntity.ok(new NotificationResponse(
                updated.getId(),
                updated.getTitle(),
                updated.getMessage(),
                updated.getType(),
                updated.getIsRead(),
                updated.getCreatedAt()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/{id}/mark-unread")
    @SuppressWarnings("null")
    public ResponseEntity<NotificationResponse> markAsUnread(@PathVariable Long id) {
        try {
            Notification notification = notificationRepository.findById(id).orElse(null);
            if (notification == null) return ResponseEntity.notFound().build();

            notification.setIsRead(false);
            Notification updated = notificationRepository.save(notification);

            return ResponseEntity.ok(new NotificationResponse(
                updated.getId(),
                updated.getTitle(),
                updated.getMessage(),
                updated.getType(),
                updated.getIsRead(),
                updated.getCreatedAt()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @DeleteMapping("/{id}")
    @SuppressWarnings("null")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        try {
            notificationRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/user/{userId}/clear-all")
    @SuppressWarnings("null")
    public ResponseEntity<Void> clearAllNotifications(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) return ResponseEntity.notFound().build();

            notificationRepository.deleteByUser(user);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/{id}")
    @SuppressWarnings("null")
    public ResponseEntity<NotificationResponse> getNotification(@PathVariable Long id) {
        try {
            Notification notification = notificationRepository.findById(id).orElse(null);
            if (notification == null) return ResponseEntity.notFound().build();

            return ResponseEntity.ok(new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.getIsRead(),
                notification.getCreatedAt()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
}
