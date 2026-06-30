package com.turfbooking.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminDashboardResponse {

    private long totalUsers;
    private long totalTurfs;
    private long totalBookings;
    private BigDecimal totalRevenue;
    private long pendingBookings;
    private long confirmedBookings;
    private long cancelledBookings;
    private long totalPaymentsSuccess;
    private BigDecimal revenueThisMonth;
    private long newUsersThisMonth;
}
