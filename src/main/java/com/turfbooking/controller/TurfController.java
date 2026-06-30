package com.turfbooking.controller;

import com.turfbooking.dto.request.TurfRequest;
import com.turfbooking.dto.response.BaseResponse;
import com.turfbooking.dto.response.TurfResponse;
import com.turfbooking.service.TurfService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Turf Management", description = "Endpoints for viewing and managing turfs")
public class TurfController {

    private final TurfService turfService;

    // --- PUBLIC ENDPOINTS ---

    @GetMapping("/api/turfs")
    @Operation(summary = "Get all active turfs", description = "Retrieves a list of all active turfs in the system")
    public ResponseEntity<BaseResponse<List<TurfResponse>>> getAllActiveTurfs() {
        List<TurfResponse> turfs = turfService.getAllActiveTurfs();
        return ResponseEntity.ok(BaseResponse.success(turfs, "Active turfs retrieved successfully"));
    }

    @GetMapping("/api/turfs/{id}")
    @Operation(summary = "Get turf by ID", description = "Retrieves details of a specific turf by its ID")
    public ResponseEntity<BaseResponse<TurfResponse>> getTurfById(@PathVariable Long id) {
        TurfResponse turf = turfService.getTurfById(id);
        return ResponseEntity.ok(BaseResponse.success(turf, "Turf retrieved successfully"));
    }

    @GetMapping("/api/turfs/sport/{sport}")
    @Operation(summary = "Get turfs by sport", description = "Filters turfs by category of sport (e.g. CRICKET, FOOTBALL)")
    public ResponseEntity<BaseResponse<List<TurfResponse>>> getTurfsBySport(@PathVariable String sport) {
        List<TurfResponse> turfs = turfService.getTurfsBySport(sport);
        return ResponseEntity.ok(BaseResponse.success(turfs, "Turfs for sport retrieved successfully"));
    }

    @GetMapping("/api/turfs/search")
    @Operation(summary = "Search turfs by location", description = "Searches active turfs matching location keyword")
    public ResponseEntity<BaseResponse<List<TurfResponse>>> searchTurfsByLocation(@RequestParam String location) {
        List<TurfResponse> turfs = turfService.searchTurfsByLocation(location);
        return ResponseEntity.ok(BaseResponse.success(turfs, "Turfs search completed successfully"));
    }

    // --- ADMIN ONLY ENDPOINTS ---

    @PostMapping("/api/admin/turfs")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new turf (Admin)", description = "Creates a new turf entry in the catalog")
    public ResponseEntity<BaseResponse<TurfResponse>> createTurf(@Valid @RequestBody TurfRequest request) {
        TurfResponse created = turfService.createTurf(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(created, "Turf created successfully"));
    }

    @PutMapping("/api/admin/turfs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update turf (Admin)", description = "Updates fields of an existing turf")
    public ResponseEntity<BaseResponse<TurfResponse>> updateTurf(
            @PathVariable Long id,
            @RequestBody TurfRequest request
    ) {
        TurfResponse updated = turfService.updateTurf(id, request);
        return ResponseEntity.ok(BaseResponse.success(updated, "Turf updated successfully"));
    }

    @DeleteMapping("/api/admin/turfs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete turf (Admin)", description = "Soft deletes a turf by setting isActive to false")
    public ResponseEntity<BaseResponse<Void>> deleteTurf(@PathVariable Long id) {
        turfService.deleteTurf(id);
        return ResponseEntity.ok(BaseResponse.success(null, "Turf deleted successfully"));
    }
}
