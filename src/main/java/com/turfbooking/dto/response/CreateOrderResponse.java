package com.turfbooking.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderResponse {

    private String orderId;
    private BigDecimal amount;
    private String currency;
    private Long bookingId;
    private String keyId;
}
