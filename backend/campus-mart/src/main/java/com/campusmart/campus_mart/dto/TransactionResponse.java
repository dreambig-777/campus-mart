package com.campusmart.campus_mart.dto;

import java.time.LocalDateTime;

public record TransactionResponse(
    Long id,
    Long listingId,
    String listingTitle,
    Long buyerId,
    String buyerName,
    Long sellerId,
    String sellerName,
    Double amount,
    String status,
    String paymentMethod,
    LocalDateTime createdAt
) {}