package com.turfbooking.service;

import com.turfbooking.dto.request.CreateOrderRequest;
import com.turfbooking.dto.request.PaymentRequest;
import com.turfbooking.dto.request.PaymentVerifyRequest;
import com.turfbooking.dto.response.CreateOrderResponse;
import com.turfbooking.dto.response.PaymentResponse;

public interface PaymentService {

    CreateOrderResponse createOrder(CreateOrderRequest request);

    PaymentResponse verifyPayment(PaymentVerifyRequest request);

    void processWebhook(String payload, String signature);

    PaymentResponse initiatePayment(PaymentRequest request);

    PaymentResponse getPaymentByBookingId(Long bookingId);

    PaymentResponse updatePaymentStatus(String transactionId, String status);
}
