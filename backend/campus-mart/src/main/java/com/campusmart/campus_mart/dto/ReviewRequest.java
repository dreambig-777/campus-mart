package com.campusmart.campus_mart.dto;

import jakarta.validation.constraints.*;

public record ReviewRequest(
    @NotNull(message = "Listing ID is required")
    Long listingId,
    
    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    Integer rating,
    
    String comment
) {}