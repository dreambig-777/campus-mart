package com.campusmart.campus_mart.dto;

import jakarta.validation.constraints.*;

public record MessageRequest(
    @NotNull(message = "Receiver ID is required")
    Long receiverId,
    
    Long listingId,
    
    @NotBlank(message = "Message content is required")
    String message
) {}