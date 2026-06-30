package com.turfbooking.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SlotUpdateRequest {

    @FutureOrPresent(message = "Date must be today or in the future")
    private LocalDate date;

    private LocalTime startTime;
    private LocalTime endTime;
}
