package com.campusmart.campus_mart.dto;

public record UpdateProfileRequest(
    String name,
    String phone,
    String profilePic
) {}