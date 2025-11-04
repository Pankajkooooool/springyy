package com.servicenest.service;

import com.servicenest.dto.payment.PaymentRequest;
import com.servicenest.dto.payment.PaymentResponse;
import com.servicenest.exception.ResourceNotFoundException;
import com.servicenest.model.Booking;
import com.servicenest.model.Payment;
import com.servicenest.model.enums.BookingStatus;
import com.servicenest.model.enums.PaymentStatus;
import com.servicenest.repository.BookingRepository;
import com.servicenest.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
@Transactional
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private NotificationService notificationService;

    // Payment Processing
    public PaymentResponse processPayment(Long customerId, PaymentRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + request.getBookingId()));

        // Validate customer owns the booking
        if (!booking.getCustomer().getId().equals(customerId)) {
            throw new RuntimeException("Customer can only pay for their own bookings");
        }

        // Check if booking is confirmed
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("Payment can only be made for confirmed bookings");
        }

        // Check if payment already exists
        Optional<Payment> existingPayment = paymentRepository.findByBookingId(request.getBookingId());
        if (existingPayment.isPresent()) {
            throw new RuntimeException("Payment already exists for this booking");
        }

        // Create payment record
        Payment payment = new Payment(booking, booking.getTotalAmount(), request.getPaymentMethod());
        payment = paymentRepository.save(payment);

        // Simulate payment processing
        PaymentResponse response = simulatePaymentProcessing(payment);

        // Log audit event
        auditService.logEvent("PAYMENT_INITIATED", customerId, payment.getId().toString(),
                String.format("Payment initiated for booking %d, amount: %s", booking.getId(), payment.getAmount()));

        // Send notification
        if (response.getPaymentStatus() == PaymentStatus.COMPLETED) {
            notificationService.sendPaymentSuccessNotification(booking.getCustomer(), payment);
            notificationService.sendPaymentReceivedNotification(
                    booking.getServiceProviderService().getServiceProvider().getUser(), payment);
        } else if (response.getPaymentStatus() == PaymentStatus.FAILED) {
            notificationService.sendPaymentFailedNotification(booking.getCustomer(), payment);
        }

        return response;
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long paymentId, Long userId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        // Check if user has access to this payment
        boolean isCustomer = payment.getBooking().getCustomer().getId().equals(userId);
        boolean isProvider = payment.getBooking().getServiceProviderService().getServiceProvider().getUserId().equals(userId);

        if (!isCustomer && !isProvider) {
            throw new RuntimeException("Access denied to this payment");
        }

        return convertToPaymentResponse(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByBookingId(Long bookingId, Long userId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for booking id: " + bookingId));

        // Check if user has access to this payment
        boolean isCustomer = payment.getBooking().getCustomer().getId().equals(userId);
        boolean isProvider = payment.getBooking().getServiceProviderService().getServiceProvider().getUserId().equals(userId);

        if (!isCustomer && !isProvider) {
            throw new RuntimeException("Access denied to this payment");
        }

        return convertToPaymentResponse(payment);
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponse> getCustomerPayments(Long customerId, Pageable pageable) {
        return paymentRepository.findByCustomerId(customerId, pageable)
                .map(this::convertToPaymentResponse);
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponse> getProviderPayments(Long providerId, Pageable pageable) {
        return paymentRepository.findByServiceProviderId(providerId, pageable)
                .map(this::convertToPaymentResponse);
    }

    // Refund Processing
    public PaymentResponse processRefund(Long paymentId, String refundReason, Long adminId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        if (payment.getPaymentStatus() != PaymentStatus.COMPLETED) {
            throw new RuntimeException("Only completed payments can be refunded");
        }

        if (payment.getRefundedAt() != null) {
            throw new RuntimeException("Payment has already been refunded");
        }

        // Simulate refund processing
        boolean refundSuccess = simulateRefundProcessing();

        if (refundSuccess) {
            payment.setPaymentStatus(PaymentStatus.REFUNDED);
            payment.setRefundedAt(LocalDateTime.now());
            payment.setRefundAmount(payment.getAmount());
            payment.setRefundReason(refundReason);
        } else {
            throw new RuntimeException("Refund processing failed");
        }

        payment = paymentRepository.save(payment);

        auditService.logEvent("PAYMENT_REFUNDED", adminId, payment.getId().toString(),
                String.format("Payment refunded: %s, reason: %s", payment.getAmount(), refundReason));

        // Send refund notification
        notificationService.sendRefundProcessedNotification(payment.getBooking().getCustomer(), payment);

        return convertToPaymentResponse(payment);
    }

    // Analytics and Reporting
    @Transactional(readOnly = true)
    public BigDecimal getTotalEarningsByProvider(Long providerId) {
        BigDecimal earnings = paymentRepository.getTotalEarningsByProvider(providerId);
        return earnings != null ? earnings : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalRevenueInPeriod(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal revenue = paymentRepository.getTotalRevenueInPeriod(startDate, endDate);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    // Simulated Payment Processing
    private PaymentResponse simulatePaymentProcessing(Payment payment) {
        try {
            // Simulate processing delay
            Thread.sleep(1000);

            // Simulate success/failure (90% success rate)
            Random random = new Random();
            boolean isSuccess = random.nextDouble() < 0.9;

            if (isSuccess) {
                payment.setPaymentStatus(PaymentStatus.COMPLETED);
                payment.setProcessedAt(LocalDateTime.now());
                payment.setPaymentGatewayResponse("Payment processed successfully");
                logger.info("Payment processed successfully: {}", payment.getTransactionId());
            } else {
                payment.setPaymentStatus(PaymentStatus.FAILED);
                payment.setFailureReason("Insufficient funds or card declined");
                payment.setPaymentGatewayResponse("Payment failed - card declined");
                logger.warn("Payment failed: {}", payment.getTransactionId());
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Processing interrupted");
        }

        payment = paymentRepository.save(payment);
        return convertToPaymentResponse(payment);
    }

    private boolean simulateRefundProcessing() {
        try {
            Thread.sleep(500);
            // Simulate 95% success rate for refunds
            return new Random().nextDouble() < 0.95;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    // Helper methods
    private PaymentResponse convertToPaymentResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setBookingId(payment.getBooking().getId());
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setTransactionId(payment.getTransactionId());
        response.setFailureReason(payment.getFailureReason());
        response.setProcessedAt(payment.getProcessedAt());
        response.setRefundedAt(payment.getRefundedAt());
        response.setRefundAmount(payment.getRefundAmount());
        response.setRefundReason(payment.getRefundReason());
        response.setCreatedAt(payment.getCreatedAt());
        response.setUpdatedAt(payment.getUpdatedAt());
        return response;
    }
}