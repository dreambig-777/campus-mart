package com.campusmart.campus_mart.dto;

import java.time.LocalDateTime;

public record ReviewResponse(
    Long id,
    Long userId,
    String userName,
    Long listingId,
    String listingTitle,
    Integer rating,
    String comment,
    LocalDateTime createdAt
) {}