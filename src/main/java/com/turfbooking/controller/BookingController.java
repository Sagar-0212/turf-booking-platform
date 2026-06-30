package com.turfbooking.controller;

import com.turfbooking.dto.request.BookingRequest;
import com.turfbooking.dto.response.BaseResponse;
import com.turfbooking.dto.response.BookingResponse;
import com.turfbooking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(
        name = "Booking Engine",
        description = "Endpoints for creating and managing turf slot bookings"
)
public class BookingController {

    private final BookingService bookingService;

    private String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : null;
    }

    // ================= USER BOOKING APIs =================

    @PostMapping("/api/bookings/create")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(
            summary = "Create booking",
            description = "Reserves a slot for authenticated user"
    )
    public ResponseEntity<BaseResponse<BookingResponse>> createBooking(
            @Valid @RequestBody BookingRequest request
    ) {
        BookingResponse booking =
                bookingService.createBooking(request, getCurrentUserEmail());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        BaseResponse.success(
                                booking,
                                "Booking created successfully"
                        )
                );
    }

    @GetMapping("/api/bookings/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(
            summary = "Get booking by ID",
            description = "Fetch booking details"
    )
    public ResponseEntity<BaseResponse<BookingResponse>> getBookingById(
            @PathVariable Long id
    ) {
        BookingResponse booking =
                bookingService.getBookingById(id);

        return ResponseEntity.ok(
                BaseResponse.success(
                        booking,
                        "Booking details retrieved successfully"
                )
        );
    }

    @GetMapping("/api/bookings/my")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(
            summary = "Get my bookings",
            description = "Fetch all bookings of logged-in user"
    )
    public ResponseEntity<BaseResponse<List<BookingResponse>>> getMyBookings() {

        List<BookingResponse> bookings =
                bookingService.getMyBookings(getCurrentUserEmail());

        return ResponseEntity.ok(
                BaseResponse.success(
                        bookings,
                        "My bookings retrieved successfully"
                )
        );
    }

    @PutMapping("/api/bookings/{id}/cancel")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(
            summary = "Cancel booking",
            description = "User cancels own booking"
    )
    public ResponseEntity<BaseResponse<BookingResponse>> cancelBooking(
            @PathVariable Long id
    ) {
        BookingResponse cancelled =
                bookingService.cancelBooking(id, getCurrentUserEmail());

        return ResponseEntity.ok(
                BaseResponse.success(
                        cancelled,
                        "Booking cancelled successfully"
                )
        );
    }
}