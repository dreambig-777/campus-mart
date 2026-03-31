package com.campusmart.campus_mart.dto;

import java.time.LocalDateTime;

public record WishlistResponse(
    Long id,
    Long listingId,
    String listingTitle,
    Double price,
    LocalDateTime addedAt
) {}