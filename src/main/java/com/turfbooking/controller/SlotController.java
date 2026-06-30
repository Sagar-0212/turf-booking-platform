package com.turfbooking.controller;

import com.turfbooking.dto.request.SlotRequest;
import com.turfbooking.dto.request.SlotUpdateRequest;
import com.turfbooking.dto.response.BaseResponse;
import com.turfbooking.dto.response.SlotResponse;
import com.turfbooking.service.SlotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Slot Management", description = "Endpoints for viewing and managing turf time slots")
public class SlotController {

    private final SlotService slotService;

    // --- PUBLIC ENDPOINTS ---

    @GetMapping("/api/slots/{turfId}")
    @Operation(summary = "Get available slots", description = "Retrieves unbooked slots for a specific turf on a given date")
    public ResponseEntity<BaseResponse<List<SlotResponse>>> getAvailableSlots(
            @PathVariable Long turfId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        List<SlotResponse> slots = slotService.getAvailableSlots(turfId, date);
        return ResponseEntity.ok(BaseResponse.success(slots, "Available slots retrieved successfully"));
    }

    @GetMapping("/api/slots/{turfId}/all")
    @Operation(summary = "Get all slots for turf and date", description = "Retrieves all slots (booked and available) for a turf on a date")
    public ResponseEntity<BaseResponse<List<SlotResponse>>> getAllSlotsByTurfAndDate(
            @PathVariable Long turfId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        List<SlotResponse> slots = slotService.getAllSlotsByTurfAndDate(turfId, date);
        return ResponseEntity.ok(BaseResponse.success(slots, "All slots retrieved successfully"));
    }

    // --- ADMIN ONLY ENDPOINTS ---

    @PostMapping("/api/admin/slots")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create slot (Admin)", description = "Creates a new time slot for a turf")
    public ResponseEntity<BaseResponse<SlotResponse>> createSlot(@Valid @RequestBody SlotRequest request) {
        SlotResponse created = slotService.createSlot(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(created, "Slot created successfully"));
    }

    @PutMapping("/api/admin/slots/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update slot (Admin)", description = "Updates date or timing of an unbooked slot")
    public ResponseEntity<BaseResponse<SlotResponse>> updateSlot(
            @PathVariable Long id,
            @RequestBody SlotUpdateRequest request
    ) {
        SlotResponse updated = slotService.updateSlot(id, request);
        return ResponseEntity.ok(BaseResponse.success(updated, "Slot updated successfully"));
    }

    @DeleteMapping("/api/admin/slots/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete slot (Admin)", description = "Removes a slot from the system")
    public ResponseEntity<BaseResponse<Void>> deleteSlot(@PathVariable Long id) {
        slotService.deleteSlot(id);
        return ResponseEntity.ok(BaseResponse.success(null, "Slot deleted successfully"));
    }
}
