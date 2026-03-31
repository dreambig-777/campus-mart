package com.campusmart.campus_mart.dto;

import java.time.LocalDateTime;

public record UserResponse(
    Long id,
    String name,
    String email,
    String phone,
    String profilePic,
    String role,
    Double rating,
    Integer totalSales,
    Boolean emailVerified,
    LocalDateTime createdAt
) {}