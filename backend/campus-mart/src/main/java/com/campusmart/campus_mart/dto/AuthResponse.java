package com.campusmart.campus_mart.dto;

public record AuthResponse(
    String token,
    UserResponse user
) {}