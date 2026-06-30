package com.turfbooking.controller;

import com.turfbooking.dto.response.*;
import com.turfbooking.service.AdminService;
import com.turfbooking.service.BookingService;
import com.turfbooking.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(
        name = "Admin Dashboard",
        description = "Administrative endpoints for users, bookings and analytics"
)
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final BookingService bookingService;

    // ================= USER MANAGEMENT =================

    @GetMapping("/users")
    @Operation(
            summary = "Get all users (Paginated)",
            description = "Retrieves paginated users"
    )
    public ResponseEntity<BaseResponse<Page<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);

        return ResponseEntity.ok(
                BaseResponse.success(
                        adminService.getAllUsers(pageable),
                        "Users retrieved successfully"
                )
        );
    }

    @GetMapping("/users/{id}")
    @Operation(
            summary = "Get user by ID",
            description = "Retrieves user details"
    )
    public ResponseEntity<BaseResponse<UserResponse>> getUserById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                BaseResponse.success(
                        userService.getUserById(id),
                        "User retrieved successfully"
                )
        );
    }

    @DeleteMapping("/users/{id}")
    @Operation(
            summary = "Delete user",
            description = "Soft delete user account"
    )
    public ResponseEntity<BaseResponse<Void>> deleteUser(
            @PathVariable Long id
    ) {
        userService.deleteUser(id);

        return ResponseEntity.ok(
                BaseResponse.success(
                        null,
                        "User deleted successfully"
                )
        );
    }

    @PutMapping("/users/{id}/role")
    @Operation(
            summary = "Update user role",
            description = "Promote or demote USER/ADMIN"
    )
    public ResponseEntity<BaseResponse<UserResponse>> updateUserRole(
            @PathVariable Long id,
            @RequestParam String role
    ) {
        return ResponseEntity.ok(
                BaseResponse.success(
                        adminService.updateUserRole(id, role),
                        "User role updated successfully"
                )
        );
    }

    // ================= BOOKING MANAGEMENT =================

    @GetMapping("/bookings")
    @Operation(
            summary = "Get all bookings",
            description = "Admin retrieves all bookings"
    )
    public ResponseEntity<BaseResponse<java.util.List<BookingResponse>>> getAllBookings() {
        return ResponseEntity.ok(
                BaseResponse.success(
                        bookingService.getAllBookings(),
                        "All bookings retrieved successfully"
                )
        );
    }

    @PutMapping("/bookings/{id}/confirm")
    @Operation(
            summary = "Confirm booking",
            description = "Admin confirms a pending booking"
    )
    public ResponseEntity<BaseResponse<BookingResponse>> confirmBooking(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                BaseResponse.success(
                        bookingService.confirmBooking(id),
                        "Booking confirmed successfully"
                )
        );
    }

    @PutMapping("/bookings/{id}/cancel")
    @Operation(
            summary = "Cancel booking by admin",
            description = "Admin cancels any booking"
    )
    public ResponseEntity<BaseResponse<BookingResponse>> cancelBookingAdmin(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                BaseResponse.success(
                        bookingService.cancelBookingAdmin(id),
                        "Booking cancelled by admin"
                )
        );
    }

    // ================= REVENUE ANALYTICS =================

    @GetMapping("/revenue/total")
    @Operation(
            summary = "Get total revenue",
            description = "Calculates total successful payment revenue"
    )
    public ResponseEntity<BaseResponse<BigDecimal>> getTotalRevenue() {
        return ResponseEntity.ok(
                BaseResponse.success(
                        adminService.getTotalRevenue(),
                        "Total revenue calculated successfully"
                )
        );
    }

    @GetMapping("/revenue/monthly")
    @Operation(
            summary = "Get monthly revenue",
            description = "Revenue for specific year/month"
    )
    public ResponseEntity<BaseResponse<BigDecimal>> getMonthlyRevenue(
            @RequestParam int year,
            @RequestParam int month
    ) {
        return ResponseEntity.ok(
                BaseResponse.success(
                        adminService.getMonthlyRevenue(year, month),
                        "Monthly revenue calculated successfully"
                )
        );
    }

    @GetMapping("/revenue/turf/{turfId}")
    @Operation(
            summary = "Get turf revenue",
            description = "Revenue generated by specific turf"
    )
    public ResponseEntity<BaseResponse<BigDecimal>> getRevenueByTurf(
            @PathVariable Long turfId
    ) {
        return ResponseEntity.ok(
                BaseResponse.success(
                        adminService.getRevenueByTurf(turfId),
                        "Turf revenue calculated successfully"
                )
        );
    }

    // ================= DASHBOARD =================

    @GetMapping("/dashboard")
    @Operation(
            summary = "Admin dashboard",
            description = "Platform metrics and analytics"
    )
    public ResponseEntity<BaseResponse<AdminDashboardResponse>> getDashboardStats() {
        return ResponseEntity.ok(
                BaseResponse.success(
                        adminService.getDashboardStats(),
                        "Dashboard metrics retrieved successfully"
                )
        );
    }
}