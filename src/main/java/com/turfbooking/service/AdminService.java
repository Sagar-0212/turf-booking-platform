package com.turfbooking.service;

import com.turfbooking.dto.response.*;
import com.turfbooking.entity.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface AdminService {

    Page<UserResponse> getAllUsers(Pageable pageable);

    UserResponse updateUserRole(Long id, String role);

    Page<BookingResponse> getAllBookings(BookingStatus status, Pageable pageable);

    Page<PaymentResponse> getAllPayments(Pageable pageable);

    BigDecimal getTotalRevenue();

    BigDecimal getMonthlyRevenue(int year, int month);

    BigDecimal getRevenueByTurf(Long turfId);

    AdminDashboardResponse getDashboardStats();
}
