package com.turfbooking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TurfRequest {

    @NotBlank(message = "Turf name is required")
    private String name;

    @NotBlank(message = "Location is required")
    private String location;

    private String description;

    @NotNull(message = "Price per slot is required")
    @Positive(message = "Price must be positive")
    private BigDecimal pricePerSlot;

    @NotBlank(message = "Sport type is required")
    private String sport;

    private String amenities;

    private String imageUrl;

    private Boolean isActive;     // ← ADD THIS
}