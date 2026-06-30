package com.turfbooking.service;

import com.turfbooking.dto.request.BookingRequest;
import com.turfbooking.dto.response.BookingResponse;

import java.util.List;

public interface BookingService {

    BookingResponse createBooking(BookingRequest request, String userEmail);

    BookingResponse getBookingById(Long id);

    List<BookingResponse> getMyBookings(String userEmail);

    List<BookingResponse> getBookingsByUser(Long userId);

    List<BookingResponse> getBookingsByTurf(Long turfId);

    List<BookingResponse> getAllBookings();

    BookingResponse cancelBooking(Long id, String userEmail);

    BookingResponse cancelBookingAdmin(Long id);

    BookingResponse confirmBooking(Long id);
}
