package com.turfbooking.service.impl;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.turfbooking.dto.request.CreateOrderRequest;
import com.turfbooking.dto.request.PaymentRequest;
import com.turfbooking.dto.request.PaymentVerifyRequest;
import com.turfbooking.dto.response.CreateOrderResponse;
import com.turfbooking.dto.response.PaymentResponse;
import com.turfbooking.entity.Booking;
import com.turfbooking.entity.Payment;
import com.turfbooking.entity.enums.BookingStatus;
import com.turfbooking.entity.enums.PaymentStatus;
import com.turfbooking.exception.BadRequestException;
import com.turfbooking.exception.ResourceNotFoundException;
import com.turfbooking.repository.BookingRepository;
import com.turfbooking.repository.PaymentRepository;
import com.turfbooking.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final RazorpayClient razorpayClient;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    @Value("${razorpay.webhook.secret}")
    private String razorpayWebhookSecret;

    @Override
    @Transactional

    public CreateOrderResponse createOrder(CreateOrderRequest request) {

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found with id: " + request.getBookingId()));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BadRequestException(
                    "Booking status must be PENDING to initiate payment");
        }

        // FAKE PAYMENT ORDER (Demo Mode)
        String fakeOrderId = "fake_order_" + System.currentTimeMillis();

        Payment payment = paymentRepository.findByBookingId(request.getBookingId())
                .orElse(Payment.builder().booking(booking).build());

        payment.setAmount(request.getAmount());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setPaymentMethod("FAKE_RAZORPAY");
        payment.setTransactionId(fakeOrderId);

        paymentRepository.save(payment);

        return CreateOrderResponse.builder()
                .orderId(fakeOrderId)
                .amount(request.getAmount())
                .currency("INR")
                .bookingId(request.getBookingId())
                .keyId("demo_key")
                .build();
    }


    @Override
    @Transactional
    public PaymentResponse verifyPayment(PaymentVerifyRequest request) {

        Payment payment = paymentRepository
                .findByTransactionId(request.getRazorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found"));

        // Fake payment success
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setPaidAt(LocalDateTime.now());

        Booking booking = payment.getBooking();

        if (booking != null) {
            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);
        }

        Payment updatedPayment = paymentRepository.save(payment);

        return mapToPaymentResponse(updatedPayment);
    }

    @Override
    @Transactional
    public void processWebhook(String payload, String signature) {
        try {
            if (signature != null && razorpayWebhookSecret != null && !razorpayWebhookSecret.equals("your_webhook_secret")) {
                String expectedSignature = calculateHmacSHA256(payload, razorpayWebhookSecret);
                if (!expectedSignature.equals(signature)) {
                    throw new BadRequestException("Invalid webhook signature");
                }
            }

            JSONObject json = new JSONObject(payload);
            String event = json.optString("event");

            if ("payment.captured".equals(event)) {
                JSONObject payloadObj = json.getJSONObject("payload").getJSONObject("payment").getJSONObject("entity");
                String razorpayPaymentId = payloadObj.getString("id");
                String orderId = payloadObj.getString("order_id");

                paymentRepository.findByTransactionId(orderId).ifPresent(payment -> {
                    payment.setPaymentStatus(PaymentStatus.SUCCESS);
                    payment.setTransactionId(razorpayPaymentId);
                    payment.setPaidAt(LocalDateTime.now());
                    Booking booking = payment.getBooking();
                    if (booking != null) {
                        booking.setStatus(BookingStatus.CONFIRMED);
                        bookingRepository.save(booking);
                    }
                    paymentRepository.save(payment);
                });
            } else if ("payment.failed".equals(event)) {
                JSONObject payloadObj = json.getJSONObject("payload").getJSONObject("payment").getJSONObject("entity");
                String orderId = payloadObj.getString("order_id");

                paymentRepository.findByTransactionId(orderId).ifPresent(payment -> {
                    payment.setPaymentStatus(PaymentStatus.FAILED);
                    paymentRepository.save(payment);
                });
            }
        } catch (Exception e) {
            // Silently complete as Razorpay requires 200 OK HTTP status
        }
    }

    @Override
    @Transactional
    public PaymentResponse initiatePayment(PaymentRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + request.getBookingId()));

        Payment payment = Payment.builder()
                .booking(booking)
                .amount(request.getAmount())
                .paymentStatus(PaymentStatus.PENDING)
                .paymentMethod(request.getPaymentMethod())
                .transactionId(request.getTransactionId())
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        return mapToPaymentResponse(savedPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByBookingId(Long bookingId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for booking id: " + bookingId));
        return mapToPaymentResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse updatePaymentStatus(String transactionId, String status) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with transaction id: " + transactionId));

        PaymentStatus paymentStatus = PaymentStatus.valueOf(status.toUpperCase());
        payment.setPaymentStatus(paymentStatus);
        if (paymentStatus == PaymentStatus.SUCCESS) {
            payment.setPaidAt(LocalDateTime.now());
            Booking booking = payment.getBooking();
            if (booking != null) {
                booking.setStatus(BookingStatus.CONFIRMED);
                bookingRepository.save(booking);
            }
        }
        Payment updated = paymentRepository.save(payment);
        return mapToPaymentResponse(updated);
    }

    private String calculateHmacSHA256(String data, String secret) throws Exception {
        SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(secretKeySpec);
        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    private PaymentResponse mapToPaymentResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .bookingId(payment.getBooking().getId())
                .amount(payment.getAmount())
                .paymentStatus(payment.getPaymentStatus())
                .paymentMethod(payment.getPaymentMethod())
                .transactionId(payment.getTransactionId())
                .paidAt(payment.getPaidAt())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}
