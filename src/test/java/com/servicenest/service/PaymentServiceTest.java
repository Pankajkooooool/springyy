package com.servicenest.service;

import com.servicenest.dto.payment.PaymentRequest;
import com.servicenest.dto.payment.PaymentResponse;
import com.servicenest.model.*;
import com.servicenest.model.enums.BookingStatus;
import com.servicenest.model.enums.PaymentMethod;
import com.servicenest.model.enums.PaymentStatus;
import com.servicenest.repository.BookingRepository;
import com.servicenest.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private AuditService auditService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private PaymentService paymentService;

    private PaymentRequest paymentRequest;
    private Booking booking;
    private User customer;
    private Payment payment;

    @BeforeEach
    void setUp() {
        customer = new User();
        customer.setId(1L);
        customer.setName("Test Customer");
        customer.setEmail("customer@test.com");

        booking = new Booking();
        booking.setId(1L);
        booking.setCustomer(customer);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setTotalAmount(new BigDecimal("100.00"));

        paymentRequest = new PaymentRequest(1L, PaymentMethod.CREDIT_CARD);

        payment = new Payment(booking, booking.getTotalAmount(), PaymentMethod.CREDIT_CARD);
        payment.setId(1L);
        payment.setPaymentStatus(PaymentStatus.COMPLETED);
    }

    @Test
    void testProcessPayment_Success() {
        // Arrange
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(paymentRepository.findByBookingId(1L)).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);
        doNothing().when(auditService).logEvent(anyString(), any(Long.class), anyString(), anyString());
        doNothing().when(notificationService).sendPaymentSuccessNotification(any(User.class), any(Payment.class));

        // Act
        PaymentResponse response = paymentService.processPayment(1L, paymentRequest);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(new BigDecimal("100.00"), response.getAmount());
        assertEquals(PaymentMethod.CREDIT_CARD, response.getPaymentMethod());
        verify(paymentRepository, times(2)).save(any(Payment.class)); // Once for creation, once after processing
        verify(auditService).logEvent(eq("PAYMENT_INITIATED"), eq(1L), anyString(), anyString());
    }

    @Test
    void testProcessPayment_BookingNotFound() {
        // Arrange
        when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, 
            () -> paymentService.processPayment(1L, paymentRequest));
        
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void testProcessPayment_BookingNotConfirmed() {
        // Arrange
        booking.setStatus(BookingStatus.PENDING);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> paymentService.processPayment(1L, paymentRequest));
        
        assertTrue(exception.getMessage().contains("confirmed bookings"));
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void testProcessPayment_PaymentAlreadyExists() {
        // Arrange
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(paymentRepository.findByBookingId(1L)).thenReturn(Optional.of(payment));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> paymentService.processPayment(1L, paymentRequest));
        
        assertTrue(exception.getMessage().contains("already exists"));
    }

    @Test
    void testGetPaymentById_Success() {
        // Arrange
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));

        // Act
        PaymentResponse response = paymentService.getPaymentById(1L, 1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(PaymentStatus.COMPLETED, response.getPaymentStatus());
    }

    @Test
    void testGetPaymentById_NotFound() {
        // Arrange
        when(paymentRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, 
            () -> paymentService.getPaymentById(1L, 1L));
    }
}