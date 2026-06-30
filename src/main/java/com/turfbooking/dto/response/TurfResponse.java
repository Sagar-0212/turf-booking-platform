package com.turfbooking.dto.response;

import com.turfbooking.entity.enums.Sport;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TurfResponse {

    private Long id;
    private String name;
    private String location;
    private String description;
    private BigDecimal pricePerSlot;
    private Sport sport;
    private String amenities;
    private String imageUrl;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
