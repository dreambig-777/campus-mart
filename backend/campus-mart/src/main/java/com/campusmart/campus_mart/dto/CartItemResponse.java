package com.campusmart.campus_mart.dto;

public record CartItemResponse(
    Long id,
    Long listingId,
    String title,
    Double price,
    Integer quantity,
    String imagesJson,
    String sellerName,
    String status
) {}
