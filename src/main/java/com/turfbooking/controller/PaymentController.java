package com.turfbooking.controller;

import com.turfbooking.dto.request.CreateOrderRequest;
import com.turfbooking.dto.request.PaymentVerifyRequest;
import com.turfbooking.dto.response.BaseResponse;
import com.turfbooking.dto.response.CreateOrderResponse;
import com.turfbooking.dto.response.PaymentResponse;
import com.turfbooking.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@Tag(name = "Payment", description = "Endpoints for Razorpay payment processing and verification")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-order")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(
            summary = "Create Razorpay Order",
            description = "Initiates a Razorpay payment order for a booking"
    )
    public ResponseEntity<BaseResponse<CreateOrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        CreateOrderResponse orderResponse =
                paymentService.createOrder(request);

        return ResponseEntity.ok(
                BaseResponse.success(
                        orderResponse,
                        "Razorpay order created successfully"
                )
        );
    }

    @PostMapping("/verify")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(
            summary = "Verify Razorpay Payment",
            description = "Verifies payment signature and confirms booking"
    )
    public ResponseEntity<BaseResponse<PaymentResponse>> verifyPayment(
            @Valid @RequestBody PaymentVerifyRequest request) {

        PaymentResponse response =
                paymentService.verifyPayment(request);

        return ResponseEntity.ok(
                BaseResponse.success(
                        response,
                        "Payment verified and booking confirmed"
                )
        );
    }

    @PostMapping("/webhook")
    @Operation(
            summary = "Razorpay Webhook Handler",
            description = "Asynchronous webhook callback from Razorpay servers"
    )
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader(
                    value = "X-Razorpay-Signature",
                    required = false
            ) String signature
    ) {

        paymentService.processWebhook(payload, signature);

        return ResponseEntity.ok("OK");
    }

    @GetMapping("/booking/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(
            summary = "Get payment by booking ID",
            description = "Fetches payment transaction status for a given booking"
    )
    public ResponseEntity<BaseResponse<PaymentResponse>> getPaymentByBookingId(
            @PathVariable Long id) {

        PaymentResponse payment =
                paymentService.getPaymentByBookingId(id);

        return ResponseEntity.ok(
                BaseResponse.success(
                        payment,
                        "Payment details retrieved successfully"
                )
        );
    }
}