package com.campusmart.campus_mart.dto;

public record DashboardStatsResponse(
    Long totalListings,
    Long activeListings,
    Long totalMessages,
    Long unreadMessages,
    Long totalSales,
    Double totalEarnings,
    Long wishlistCount
) {}