package com.turfbooking.repository;

import com.turfbooking.entity.Payment;
import com.turfbooking.entity.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByBookingId(Long bookingId);

    Optional<Payment> findByTransactionId(String transactionId);

    List<Payment> findByPaymentStatus(PaymentStatus status);

    Page<Payment> findAll(Pageable pageable);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.paymentStatus = 'SUCCESS'")
    BigDecimal findTotalRevenue();

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.paymentStatus = 'SUCCESS' AND EXTRACT(YEAR FROM p.paidAt) = :year AND EXTRACT(MONTH FROM p.paidAt) = :month")
    BigDecimal findMonthlyRevenue(@Param("year") int year, @Param("month") int month);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.paymentStatus = 'SUCCESS' AND p.booking.turf.id = :turfId")
    BigDecimal findRevenueByTurf(@Param("turfId") Long turfId);

    long countByPaymentStatus(PaymentStatus status);
}
