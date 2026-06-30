package com.turfbooking.service.impl;

import com.turfbooking.dto.request.SlotRequest;
import com.turfbooking.dto.request.SlotUpdateRequest;
import com.turfbooking.dto.response.SlotResponse;
import com.turfbooking.entity.Slot;
import com.turfbooking.entity.Turf;
import com.turfbooking.exception.BadRequestException;
import com.turfbooking.exception.ResourceNotFoundException;
import com.turfbooking.repository.SlotRepository;
import com.turfbooking.repository.TurfRepository;
import com.turfbooking.service.SlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SlotServiceImpl implements SlotService {

    private final SlotRepository slotRepository;
    private final TurfRepository turfRepository;

    @Override
    @Transactional
    public SlotResponse createSlot(SlotRequest request) {
        Turf turf = turfRepository.findById(request.getTurfId())
                .orElseThrow(() -> new ResourceNotFoundException("Turf not found with id: " + request.getTurfId()));

        if (Boolean.FALSE.equals(turf.getIsActive())) {
            throw new BadRequestException("Cannot create slot for inactive turf");
        }

        if (request.getStartTime().isAfter(request.getEndTime()) || request.getStartTime().equals(request.getEndTime())) {
            throw new BadRequestException("Start time must be before end time");
        }

        if (slotRepository.existsByTurfIdAndDateAndStartTime(request.getTurfId(), request.getDate(), request.getStartTime())) {
            throw new BadRequestException("Slot already exists for this turf at date " + request.getDate() + " and start time " + request.getStartTime());
        }

        Slot slot = Slot.builder()
                .turf(turf)
                .date(request.getDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .isBooked(false)
                .isActive(true)
                .build();

        Slot savedSlot = slotRepository.save(slot);
        return mapToSlotResponse(savedSlot);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SlotResponse> getAvailableSlots(Long turfId, LocalDate date) {
        if (!turfRepository.existsById(turfId)) {
            throw new ResourceNotFoundException("Turf not found with id: " + turfId);
        }
        LocalDate searchDate = date != null ? date : LocalDate.now();
        return slotRepository.findByTurfIdAndDateAndIsBookedFalse(turfId, searchDate)
                .stream()
                .map(this::mapToSlotResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SlotResponse> getAllSlotsByTurfAndDate(Long turfId, LocalDate date) {
        if (!turfRepository.existsById(turfId)) {
            throw new ResourceNotFoundException("Turf not found with id: " + turfId);
        }
        LocalDate searchDate = date != null ? date : LocalDate.now();
        return slotRepository.findByTurfIdAndDate(turfId, searchDate)
                .stream()
                .map(this::mapToSlotResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SlotResponse updateSlot(Long id, SlotUpdateRequest request) {
        Slot slot = slotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found with id: " + id));

        if (Boolean.TRUE.equals(slot.getIsBooked())) {
            throw new BadRequestException("Cannot update an already booked slot");
        }

        if (request.getDate() != null) {
            slot.setDate(request.getDate());
        }
        if (request.getStartTime() != null) {
            slot.setStartTime(request.getStartTime());
        }
        if (request.getEndTime() != null) {
            slot.setEndTime(request.getEndTime());
        }

        if (slot.getStartTime().isAfter(slot.getEndTime()) || slot.getStartTime().equals(slot.getEndTime())) {
            throw new BadRequestException("Start time must be before end time");
        }

        Slot updatedSlot = slotRepository.save(slot);
        return mapToSlotResponse(updatedSlot);
    }

    @Override
    @Transactional
    public void deleteSlot(Long id) {
        Slot slot = slotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found with id: " + id));
        slotRepository.delete(slot);
    }

    private SlotResponse mapToSlotResponse(Slot slot) {
        return SlotResponse.builder()
                .id(slot.getId())
                .turfId(slot.getTurf().getId())
                .turfName(slot.getTurf().getName())
                .date(slot.getDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .isBooked(slot.getIsBooked())
                .isActive(slot.getIsActive())
                .build();
    }
}
