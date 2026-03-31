package com.campusmart.campus_mart.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ListingResponse(
    Long id,
    Long userId,
    String sellerName,
    Double sellerRating,
    String title,
    String description,
    String category,
    Double price,
    Boolean negotiable,
    String conditionStatus,
    List<String> images,
    String location,
    String status,
    Integer views,
    LocalDateTime createdAt
) {}