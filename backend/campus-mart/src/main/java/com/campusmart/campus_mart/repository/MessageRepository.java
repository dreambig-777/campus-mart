package com.campusmart.campus_mart.repository;

import com.campusmart.campus_mart.model.Message;
import com.campusmart.campus_mart.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    
    // Find all conversations between two users
    List<Message> findBySenderAndReceiverOrderByCreatedAtAsc(User sender, User receiver);
    
    // Find all messages for a user (where they are sender or receiver)
    @Query("SELECT m FROM Message m WHERE m.sender = :user OR m.receiver = :user ORDER BY m.createdAt DESC")
    List<Message> findAllMessagesForUser(@Param("user") User user);
    
    // Find unread messages for a user
    List<Message> findByReceiverAndIsReadFalse(User receiver);
    
    long countBySender(User sender);
    
    long countByReceiver(User receiver);
    
    // Count unread messages for a user
    @Query("SELECT COUNT(m) FROM Message m WHERE m.receiver = :user AND m.isRead = false")
    Long countUnreadMessages(@Param("user") User user);
    
    // Mark messages as read
    @Modifying
    @Transactional
    @Query("UPDATE Message m SET m.isRead = true WHERE m.receiver = :user AND m.sender = :sender")
    void markMessagesAsRead(@Param("user") User user, @Param("sender") User sender);
    
    // Find messages for a specific listing
    List<Message> findByListingIdOrderByCreatedAtAsc(Long listingId);
    
    // Get last message between two users
    @Query("SELECT m FROM Message m WHERE (m.sender = :user1 AND m.receiver = :user2) OR (m.sender = :user2 AND m.receiver = :user1) ORDER BY m.createdAt DESC")
    List<Message> findLastMessageBetweenUsers(@Param("user1") User user1, @Param("user2") User user2);
}