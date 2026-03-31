package com.campusmart.campus_mart.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record ListingRequest(
    @NotBlank(message = "Title is required")
    String title,
    
    @NotBlank(message = "Description is required")
    String description,
    
    @NotBlank(message = "Category is required")
    String category,
    
    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    Double price,
    
    Boolean negotiable,
    String conditionStatus,
    List<String> images,
    String location,
    Double latitude,
    Double longitude
) {}