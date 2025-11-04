package com.servicenest.controller;

import com.servicenest.dto.payment.PaymentRequest;
import com.servicenest.dto.payment.PaymentResponse;
import com.servicenest.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payment Management", description = "Payment processing and management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    // Payment Processing
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Process payment", description = "Process payment for a booking (Customer only)")
    public ResponseEntity<PaymentResponse> processPayment(@Valid @RequestBody PaymentRequest request) {
        // TODO: Extract customer ID from JWT token
        Long customerId = 1L; // Placeholder
        PaymentResponse response = paymentService.processPayment(customerId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Payment Retrieval
    @GetMapping("/{paymentId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Get payment by ID", description = "Get payment details by ID")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable Long paymentId) {
        // TODO: Extract user ID from JWT token
        Long userId = 1L; // Placeholder
        PaymentResponse response = paymentService.getPaymentById(paymentId, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/booking/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Get payment by booking ID", description = "Get payment details by booking ID")
    public ResponseEntity<PaymentResponse> getPaymentByBookingId(@PathVariable Long bookingId) {
        // TODO: Extract user ID from JWT token
        Long userId = 1L; // Placeholder
        PaymentResponse response = paymentService.getPaymentByBookingId(bookingId, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get customer payments", description = "Get current customer's payment history")
    public ResponseEntity<Page<PaymentResponse>> getCustomerPayments(
            @PageableDefault(size = 20) Pageable pageable) {
        // TODO: Extract customer ID from JWT token
        Long customerId = 1L; // Placeholder
        Page<PaymentResponse> payments = paymentService.getCustomerPayments(customerId, pageable);
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/provider")
    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Get provider payments", description = "Get current provider's payment history")
    public ResponseEntity<Page<PaymentResponse>> getProviderPayments(
            @PageableDefault(size = 20) Pageable pageable) {
        // TODO: Extract provider ID from JWT token
        Long providerId = 1L; // Placeholder
        Page<PaymentResponse> payments = paymentService.getProviderPayments(providerId, pageable);
        return ResponseEntity.ok(payments);
    }

    // Refund Processing
    @PostMapping("/{paymentId}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Process refund", description = "Process refund for a payment (Admin only)")
    public ResponseEntity<PaymentResponse> processRefund(
            @PathVariable Long paymentId,
            @RequestParam String refundReason) {
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        PaymentResponse response = paymentService.processRefund(paymentId, refundReason, adminId);
        return ResponseEntity.ok(response);
    }

    // Analytics and Reporting
    @GetMapping("/provider/{providerId}/earnings")
    @PreAuthorize("hasRole('SERVICE_PROVIDER') or hasRole('ADMIN')")
    @Operation(summary = "Get provider earnings", description = "Get total earnings for a provider")
    public ResponseEntity<BigDecimal> getProviderEarnings(@PathVariable Long providerId) {
        BigDecimal earnings = paymentService.getTotalEarningsByProvider(providerId);
        return ResponseEntity.ok(earnings);
    }

    @GetMapping("/revenue")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get revenue in period", description = "Get total revenue in a time period (Admin only)")
    public ResponseEntity<BigDecimal> getRevenueInPeriod(
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate) {
        BigDecimal revenue = paymentService.getTotalRevenueInPeriod(startDate, endDate);
        return ResponseEntity.ok(revenue);
    }
}