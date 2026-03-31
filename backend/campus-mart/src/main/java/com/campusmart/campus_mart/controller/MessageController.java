package com.campusmart.campus_mart.controller;

import com.campusmart.campus_mart.dto.MessageRequest;
import com.campusmart.campus_mart.dto.MessageResponse;
import com.campusmart.campus_mart.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    // Send message
    @PostMapping("/{senderId}")
    public ResponseEntity<MessageResponse> sendMessage(@PathVariable Long senderId, @Valid @RequestBody MessageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(messageService.sendMessage(senderId, request));
    }

    // Get all messages for user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<MessageResponse>> getMessages(@PathVariable Long userId) {
        return ResponseEntity.ok(messageService.getMessagesForUser(userId));
    }

    // Get conversation
    @GetMapping("/conversation/{userId1}/{userId2}")
    public ResponseEntity<List<MessageResponse>> getConversation(@PathVariable Long userId1, @PathVariable Long userId2) {
        return ResponseEntity.ok(messageService.getConversation(userId1, userId2));
    }

    // Get unread count
    @GetMapping("/unread/{userId}")
    public ResponseEntity<Long> getUnreadCount(@PathVariable Long userId) {
        return ResponseEntity.ok(messageService.getUnreadCount(userId));
    }

    // Mark as read
    @PostMapping("/read/{userId}/{senderId}")
    public ResponseEntity<Void> markAsRead(@PathVariable Long userId, @PathVariable Long senderId) {
        messageService.markMessagesAsRead(userId, senderId);
        return ResponseEntity.ok().build();
    }
}