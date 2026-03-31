package com.campusmart.campus_mart.dto;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
    Long id,
    Long buyerId,
    String buyerName,
    Double totalAmount,
    String status,
    String paymentMethod,
    String meetingLocation,
    LocalDateTime meetingTime,
    LocalDateTime createdAt,
    List<OrderItemResponse> items
) {
    public record OrderItemResponse(
        Long id,
        Long listingId,
        String title,
        Double price,
        Integer quantity,
        String sellerName,
        String status
    ) {}
}
