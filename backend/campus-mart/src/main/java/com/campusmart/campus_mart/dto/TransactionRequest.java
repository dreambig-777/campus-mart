package com.campusmart.campus_mart.dto;

import jakarta.validation.constraints.*;

public record TransactionRequest(
    @NotNull(message = "Listing ID is required")
    Long listingId,
    
    @NotBlank(message = "Payment method is required")
    String paymentMethod
) {}