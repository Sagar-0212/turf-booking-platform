package com.turfbooking.service;

import com.turfbooking.dto.request.SlotRequest;
import com.turfbooking.dto.request.SlotUpdateRequest;
import com.turfbooking.dto.response.SlotResponse;

import java.time.LocalDate;
import java.util.List;

public interface SlotService {

    SlotResponse createSlot(SlotRequest request);

    List<SlotResponse> getAvailableSlots(Long turfId, LocalDate date);

    List<SlotResponse> getAllSlotsByTurfAndDate(Long turfId, LocalDate date);

    SlotResponse updateSlot(Long id, SlotUpdateRequest request);

    void deleteSlot(Long id);
}
