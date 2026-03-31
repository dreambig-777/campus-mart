package com.campusmart.campus_mart.dto;

import java.time.LocalDateTime;

public record MessageResponse(
    Long id,
    Long senderId,
    String senderName,
    Long receiverId,
    String receiverName,
    Long listingId,
    String listingTitle,
    String message,
    Boolean isRead,
    LocalDateTime createdAt
) {}
