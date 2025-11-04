package com.servicenest.service;

import com.servicenest.dto.admin.DashboardStats;
import com.servicenest.model.enums.BookingStatus;
import com.servicenest.model.enums.PaymentStatus;
import com.servicenest.model.enums.ProviderStatus;
import com.servicenest.model.enums.UserRole;
import com.servicenest.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ServiceProviderRepository serviceProviderRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private ServiceCategoryRepository serviceCategoryRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AdminService adminService;

    @BeforeEach
    void setUp() {
        // Setup mock responses for dashboard stats
        when(userRepository.count()).thenReturn(1000L);
        when(userRepository.countByRole(UserRole.CUSTOMER)).thenReturn(800L);
        when(userRepository.countByRole(UserRole.SERVICE_PROVIDER)).thenReturn(150L);
        when(serviceProviderRepository.countByProviderStatus(ProviderStatus.APPROVED)).thenReturn(120L);
        when(serviceProviderRepository.countByProviderStatus(ProviderStatus.PENDING_APPROVAL)).thenReturn(30L);

        when(bookingRepository.count()).thenReturn(5000L);
        when(bookingRepository.countByStatus(BookingStatus.PENDING)).thenReturn(100L);
        when(bookingRepository.countByStatus(BookingStatus.CONFIRMED)).thenReturn(200L);
        when(bookingRepository.countByStatus(BookingStatus.COMPLETED)).thenReturn(4500L);
        when(bookingRepository.countByStatus(BookingStatus.CANCELLED)).thenReturn(200L);

        when(paymentRepository.count()).thenReturn(4500L);
        when(paymentRepository.getTotalRevenueInPeriod(any(), any())).thenReturn(BigDecimal.valueOf(250000));

        when(reviewRepository.count()).thenReturn(3000L);
        when(notificationRepository.count()).thenReturn(15000L);
        when(serviceRepository.count()).thenReturn(50L);
        when(serviceCategoryRepository.count()).thenReturn(8L);
    }

    @Test
    void testGetDashboardStats() {
        // Act
        DashboardStats stats = adminService.getDashboardStats();

        // Assert
        assertNotNull(stats);
        assertEquals(1000L, stats.getTotalUsers());
        assertEquals(800L, stats.getTotalCustomers());
        assertEquals(150L, stats.getTotalProviders());
        assertEquals(120L, stats.getActiveProviders());
        assertEquals(30L, stats.getPendingProviders());

        assertEquals(5000L, stats.getTotalBookings());
        assertEquals(100L, stats.getPendingBookings());
        assertEquals(200L, stats.getConfirmedBookings());
        assertEquals(4500L, stats.getCompletedBookings());
        assertEquals(200L, stats.getCancelledBookings());

        assertEquals(4500L, stats.getTotalPayments());
        assertEquals(BigDecimal.valueOf(250000), stats.getTotalRevenue());

        assertEquals(3000L, stats.getTotalReviews());
        assertEquals(15000L, stats.getTotalNotifications());
        assertEquals(50L, stats.getTotalServices());
        assertEquals(8L, stats.getTotalCategories());

        assertNotNull(stats.getLastUpdated());
    }

    @Test
    void testGetDashboardStats_CalculatesAverageBookingValue() {
        // Act
        DashboardStats stats = adminService.getDashboardStats();

        // Assert
        // Average = 250000 / 5000 = 50.00
        assertEquals(BigDecimal.valueOf(50.00), stats.getAverageBookingValue());
    }

    @Test
    void testGetDashboardStats_HandlesZeroBookings() {
        // Arrange
        when(bookingRepository.count()).thenReturn(0L);
        when(paymentRepository.getTotalRevenueInPeriod(any(), any())).thenReturn(BigDecimal.ZERO);

        // Act
        DashboardStats stats = adminService.getDashboardStats();

        // Assert
        assertEquals(BigDecimal.ZERO, stats.getAverageBookingValue());
    }

    @Test
    void testBlockUser() {
        // Arrange
        com.servicenest.model.User user = new com.servicenest.model.User();
        user.setId(1L);
        user.setStatus(com.servicenest.model.enums.UserStatus.ACTIVE);
        
        when(userRepository.findById(1L)).thenReturn(java.util.Optional.of(user));
        when(userRepository.save(any())).thenReturn(user);
        doNothing().when(auditService).logEvent(anyString(), any(), anyString(), anyString());

        // Act
        adminService.blockUser(1L, "Violation of terms", 2L);

        // Assert
        verify(userRepository).save(user);
        assertEquals(com.servicenest.model.enums.UserStatus.BLOCKED, user.getStatus());
        verify(auditService).logEvent(eq("USER_BLOCKED"), eq(2L), eq("1"), contains("Violation of terms"));
    }

    @Test
    void testApproveProvider() {
        // Arrange
        com.servicenest.model.ServiceProvider provider = new com.servicenest.model.ServiceProvider();
        provider.setUserId(1L);
        provider.setProviderStatus(ProviderStatus.PENDING_APPROVAL);
        
        when(serviceProviderRepository.findByUserId(1L)).thenReturn(java.util.Optional.of(provider));
        when(serviceProviderRepository.save(any())).thenReturn(provider);
        doNothing().when(auditService).logEvent(anyString(), any(), anyString(), anyString());

        // Act
        adminService.approveProvider(1L, 2L);

        // Assert
        verify(serviceProviderRepository).save(provider);
        assertEquals(ProviderStatus.APPROVED, provider.getProviderStatus());
        verify(auditService).logEvent(eq("PROVIDER_APPROVED"), eq(2L), eq("1"), contains("PENDING_APPROVAL"));
    }

    @Test
    void testRejectProvider() {
        // Arrange
        com.servicenest.model.ServiceProvider provider = new com.servicenest.model.ServiceProvider();
        provider.setUserId(1L);
        provider.setProviderStatus(ProviderStatus.PENDING_APPROVAL);
        
        when(serviceProviderRepository.findByUserId(1L)).thenReturn(java.util.Optional.of(provider));
        when(serviceProviderRepository.save(any())).thenReturn(provider);
        doNothing().when(auditService).logEvent(anyString(), any(), anyString(), anyString());

        // Act
        adminService.rejectProvider(1L, "Insufficient qualifications", 2L);

        // Assert
        verify(serviceProviderRepository).save(provider);
        assertEquals(ProviderStatus.REJECTED, provider.getProviderStatus());
        verify(auditService).logEvent(eq("PROVIDER_REJECTED"), eq(2L), eq("1"), 
            allOf(contains("Insufficient qualifications"), contains("PENDING_APPROVAL")));
    }
}