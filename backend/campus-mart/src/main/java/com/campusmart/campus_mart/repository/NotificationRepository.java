package com.campusmart.campus_mart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.campusmart.campus_mart.model.Notification;
import com.campusmart.campus_mart.model.User;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    // Find all notifications for a user
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
    
    // Find unread notifications for a user
    List<Notification> findByUserAndIsReadFalseOrderByCreatedAtDesc(User user);
    
    // Count unread notifications for a user
    Long countByUserAndIsReadFalse(User user);
    
    // Mark notification as read
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.id = :id AND n.user = :user")
    void markAsRead(@Param("id") Long id, @Param("user") User user);
    
    // Mark all notifications as read for a user
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.user = :user AND n.isRead = false")
    void markAllAsRead(@Param("user") User user);
    
    // Delete old notifications (older than 30 days)
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM notification WHERE created_at < DATE_SUB(CURDATE(), INTERVAL 30 DAY)", nativeQuery = true)
    void deleteOldNotifications();
    
    // Find notifications by type
    List<Notification> findByUserAndType(User user, String type);
    
    // Delete all notifications for a user
    @Modifying
    @Transactional
    void deleteByUser(User user);
}