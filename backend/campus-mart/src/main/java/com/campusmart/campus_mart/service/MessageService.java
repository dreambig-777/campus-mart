package com.campusmart.campus_mart.service;

import com.campusmart.campus_mart.dto.*;
import com.campusmart.campus_mart.exception.ResourceNotFoundException;
import com.campusmart.campus_mart.model.Message;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.repository.MessageRepository;
import com.campusmart.campus_mart.repository.UserRepository;
import com.campusmart.campus_mart.repository.ListingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageService {
    
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ListingRepository listingRepository;

    public MessageService(MessageRepository messageRepository, 
                          UserRepository userRepository, 
                          ListingRepository listingRepository) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
    }
    
    // Send a message
    @Transactional
    public MessageResponse sendMessage(Long senderId, MessageRequest request) {
        if (senderId == null) {
            throw new IllegalArgumentException("Sender ID cannot be null");
        }
        
        Long receiverId = request.receiverId();
        if (receiverId == null) {
            throw new IllegalArgumentException("Receiver ID cannot be null");
        }

        User sender = userRepository.findById(senderId)
            .orElseThrow(() -> new ResourceNotFoundException("Sender not found with id: " + senderId));
        
        User receiver = userRepository.findById(receiverId)
            .orElseThrow(() -> new ResourceNotFoundException("Receiver not found with id: " + receiverId));

        Listing listing = null;
        Long listingId = request.listingId();
        if (listingId != null) {
            listing = listingRepository.findById(listingId)
                .orElse(null);
        }
        
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setListing(listing);
        message.setMessage(request.message());
        message.setIsRead(false);
        message.setCreatedAt(LocalDateTime.now());
        
        Message savedMessage = messageRepository.save(message);
        return mapToMessageResponse(savedMessage);
    }
    
    // Get all messages for a user
    public List<MessageResponse> getMessagesForUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        return messageRepository.findAllMessagesForUser(user).stream()
            .map(this::mapToMessageResponse)
            .collect(Collectors.toList());
    }
    
    // Get conversation between two users
    public List<MessageResponse> getConversation(Long userId1, Long userId2) {
        if (userId1 == null || userId2 == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }
        
        User user1 = userRepository.findById(userId1)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId1));
        User user2 = userRepository.findById(userId2)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId2));
        
        return messageRepository.findBySenderAndReceiverOrderByCreatedAtAsc(user1, user2).stream()
            .map(this::mapToMessageResponse)
            .collect(Collectors.toList());
    }
    
    // Get unread messages count
    public Long getUnreadCount(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        return messageRepository.countUnreadMessages(user);
    }
    
    // Mark messages as read
    @Transactional
    public void markMessagesAsRead(Long userId, Long senderId) {
        if (userId == null || senderId == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        User sender = userRepository.findById(senderId)
            .orElseThrow(() -> new ResourceNotFoundException("Sender not found with id: " + senderId));
        
        messageRepository.markMessagesAsRead(user, sender);
    }
    
    // Helper method to convert Message to MessageResponse
    private MessageResponse mapToMessageResponse(Message message) {
        if (message == null) return null;
        
        Long senderId = null;
        String senderName = null;
        User sender = message.getSender();
        if (sender != null) {
            senderId = sender.getId();
            senderName = sender.getName();
        }
        
        Long receiverId = null;
        String receiverName = null;
        User receiver = message.getReceiver();
        if (receiver != null) {
            receiverId = receiver.getId();
            receiverName = receiver.getName();
        }
        
        Long listingId = null;
        String listingTitle = null;
        Listing listing = message.getListing();
        if (listing != null) {
            listingId = listing.getId();
            listingTitle = listing.getTitle();
        }
        
        return new MessageResponse(
            message.getId(),
            senderId,
            senderName,
            receiverId,
            receiverName,
            listingId,
            listingTitle,
            message.getMessage(),
            message.getIsRead(),
            message.getCreatedAt()
        );
    }
}