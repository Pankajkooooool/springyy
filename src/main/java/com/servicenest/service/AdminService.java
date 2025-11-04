package com.servicenest.service;

import com.servicenest.dto.admin.DashboardStats;
import com.servicenest.dto.admin.SystemReport;
import com.servicenest.model.enums.*;
import com.servicenest.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private ServiceCategoryRepository serviceCategoryRepository;

    @Autowired
    private AuditService auditService;

    // Dashboard Statistics
    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();

        // User Statistics
        stats.setTotalUsers(userRepository.count());
        stats.setTotalCustomers(userRepository.countByRole(UserRole.CUSTOMER));
        stats.setTotalProviders(userRepository.countByRole(UserRole.SERVICE_PROVIDER));
        stats.setActiveProviders(serviceProviderRepository.countByProviderStatus(ProviderStatus.APPROVED));
        stats.setPendingProviders(serviceProviderRepository.countByProviderStatus(ProviderStatus.PENDING_APPROVAL));

        // Booking Statistics
        stats.setTotalBookings(bookingRepository.count());
        stats.setPendingBookings(bookingRepository.countByStatus(BookingStatus.PENDING));
        stats.setConfirmedBookings(bookingRepository.countByStatus(BookingStatus.CONFIRMED));
        stats.setCompletedBookings(bookingRepository.countByStatus(BookingStatus.COMPLETED));
        stats.setCancelledBookings(bookingRepository.countByStatus(BookingStatus.CANCELLED));

        // Payment Statistics
        stats.setTotalPayments(paymentRepository.count());
        BigDecimal totalRevenue = paymentRepository.getTotalRevenueInPeriod(
                LocalDateTime.now().minusYears(10), LocalDateTime.now());
        stats.setTotalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);

        // Monthly Revenue
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).truncatedTo(ChronoUnit.DAYS);
        BigDecimal monthlyRevenue = paymentRepository.getTotalRevenueInPeriod(monthStart, LocalDateTime.now());
        stats.setMonthlyRevenue(monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO);

        // Average Booking Value
        if (stats.getTotalBookings() > 0 && stats.getTotalRevenue().compareTo(BigDecimal.ZERO) > 0) {
            stats.setAverageBookingValue(stats.getTotalRevenue()
                    .divide(BigDecimal.valueOf(stats.getTotalBookings()), 2, RoundingMode.HALF_UP));
        } else {
            stats.setAverageBookingValue(BigDecimal.ZERO);
        }

        // Review Statistics
        stats.setTotalReviews(reviewRepository.count());
        // Calculate platform average rating (would need custom query)
        stats.setAverageRating(BigDecimal.valueOf(4.2)); // Placeholder

        // Notification Statistics
        stats.setTotalNotifications(notificationRepository.count());
        // Unread notifications across all users (would need custom query)
        stats.setUnreadNotifications(0L); // Placeholder

        // Service Statistics
        stats.setTotalServices(serviceRepository.count());
        stats.setTotalCategories(serviceCategoryRepository.count());

        return stats;
    }

    // System Reports
    public SystemReport generateSystemReport(String reportType, LocalDateTime startDate, LocalDateTime endDate) {
        SystemReport report = new SystemReport(reportType, startDate, endDate);

        // User Statistics
        generateUserStatistics(report, startDate, endDate);

        // Booking Statistics
        generateBookingStatistics(report, startDate, endDate);

        // Payment Statistics
        generatePaymentStatistics(report, startDate, endDate);

        // Review Statistics
        generateReviewStatistics(report, startDate, endDate);

        // Provider Statistics
        generateProviderStatistics(report, startDate, endDate);

        // Service Statistics
        generateServiceStatistics(report, startDate, endDate);

        // System Health
        generateSystemHealthStatistics(report, startDate, endDate);

        // Log report generation
        auditService.logEvent("SYSTEM_REPORT_GENERATED", 1L, reportType,
                String.format("Generated %s report for period %s to %s", reportType, startDate, endDate));

        return report;
    }

    // User Management Operations
    @Transactional
    public void blockUser(Long userId, String reason, Long adminId) {
        userRepository.findById(userId).ifPresent(user -> {
            UserStatus oldStatus = user.getStatus();
            user.setStatus(UserStatus.BLOCKED);
            userRepository.save(user);

            auditService.logEvent("USER_BLOCKED", adminId, userId.toString(),
                    String.format("User blocked. Reason: %s. Previous status: %s", reason, oldStatus));
        });
    }

    @Transactional
    public void unblockUser(Long userId, Long adminId) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setStatus(UserStatus.ACTIVE);
            userRepository.save(user);

            auditService.logEvent("USER_UNBLOCKED", adminId, userId.toString(),
                    "User unblocked and status set to ACTIVE");
        });
    }

    @Transactional
    public void approveProvider(Long providerId, Long adminId) {
        serviceProviderRepository.findByUserId(providerId).ifPresent(provider -> {
            ProviderStatus oldStatus = provider.getProviderStatus();
            provider.setProviderStatus(ProviderStatus.APPROVED);
            serviceProviderRepository.save(provider);

            auditService.logEvent("PROVIDER_APPROVED", adminId, providerId.toString(),
                    String.format("Provider approved. Previous status: %s", oldStatus));
        });
    }

    @Transactional
    public void rejectProvider(Long providerId, String reason, Long adminId) {
        serviceProviderRepository.findByUserId(providerId).ifPresent(provider -> {
            ProviderStatus oldStatus = provider.getProviderStatus();
            provider.setProviderStatus(ProviderStatus.REJECTED);
            serviceProviderRepository.save(provider);

            auditService.logEvent("PROVIDER_REJECTED", adminId, providerId.toString(),
                    String.format("Provider rejected. Reason: %s. Previous status: %s", reason, oldStatus));
        });
    }

    // Private helper methods for report generation
    private void generateUserStatistics(SystemReport report, LocalDateTime startDate, LocalDateTime endDate) {
        // New users in period (would need custom query)
        report.setNewUsersCount(100L); // Placeholder

        // Active users (would need custom query based on last activity)
        report.setActiveUsersCount(500L); // Placeholder

        // Users by role
        Map<String, Long> usersByRole = new HashMap<>();
        usersByRole.put("CUSTOMER", userRepository.countByRole(UserRole.CUSTOMER));
        usersByRole.put("SERVICE_PROVIDER", userRepository.countByRole(UserRole.SERVICE_PROVIDER));
        usersByRole.put("ADMIN", userRepository.countByRole(UserRole.ADMIN));
        report.setUsersByRole(usersByRole);

        // Users by status (would need custom queries)
        Map<String, Long> usersByStatus = new HashMap<>();
        usersByStatus.put("ACTIVE", 450L);
        usersByStatus.put("BLOCKED", 30L);
        usersByStatus.put("PENDING_APPROVAL", 20L);
        report.setUsersByStatus(usersByStatus);
    }

    private void generateBookingStatistics(SystemReport report, LocalDateTime startDate, LocalDateTime endDate) {
        // Bookings in period (would need custom query)
        report.setTotalBookingsCount(bookingRepository.count());

        // Bookings by status
        Map<String, Long> bookingsByStatus = new HashMap<>();
        bookingsByStatus.put("PENDING", bookingRepository.countByStatus(BookingStatus.PENDING));
        bookingsByStatus.put("CONFIRMED", bookingRepository.countByStatus(BookingStatus.CONFIRMED));
        bookingsByStatus.put("COMPLETED", bookingRepository.countByStatus(BookingStatus.COMPLETED));
        bookingsByStatus.put("CANCELLED", bookingRepository.countByStatus(BookingStatus.CANCELLED));
        report.setBookingsByStatus(bookingsByStatus);

        // Total booking value
        BigDecimal totalValue = paymentRepository.getTotalRevenueInPeriod(startDate, endDate);
        report.setTotalBookingValue(totalValue != null ? totalValue : BigDecimal.ZERO);

        // Average booking value
        if (report.getTotalBookingsCount() > 0) {
            report.setAverageBookingValue(report.getTotalBookingValue()
                    .divide(BigDecimal.valueOf(report.getTotalBookingsCount()), 2, RoundingMode.HALF_UP));
        }
    }

    private void generatePaymentStatistics(SystemReport report, LocalDateTime startDate, LocalDateTime endDate) {
        report.setTotalPaymentsCount(paymentRepository.count());

        // Payments by status
        Map<String, Long> paymentsByStatus = new HashMap<>();
        paymentsByStatus.put("COMPLETED", paymentRepository.countByPaymentStatus(PaymentStatus.COMPLETED));
        paymentsByStatus.put("PENDING", paymentRepository.countByPaymentStatus(PaymentStatus.PENDING));
        paymentsByStatus.put("FAILED", paymentRepository.countByPaymentStatus(PaymentStatus.FAILED));
        paymentsByStatus.put("REFUNDED", paymentRepository.countByPaymentStatus(PaymentStatus.REFUNDED));
        report.setPaymentsByStatus(paymentsByStatus);

        // Revenue and refunds
        BigDecimal totalRevenue = paymentRepository.getTotalRevenueInPeriod(startDate, endDate);
        report.setTotalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        report.setTotalRefunds(BigDecimal.valueOf(5000)); // Placeholder
    }

    private void generateReviewStatistics(SystemReport report, LocalDateTime startDate, LocalDateTime endDate) {
        report.setTotalReviewsCount(reviewRepository.count());
        report.setAverageRating(BigDecimal.valueOf(4.2)); // Placeholder
        report.setRecommendationsCount(800L); // Placeholder

        // Reviews by rating (would need custom queries)
        Map<Integer, Long> reviewsByRating = new HashMap<>();
        reviewsByRating.put(5, 300L);
        reviewsByRating.put(4, 250L);
        reviewsByRating.put(3, 150L);
        reviewsByRating.put(2, 50L);
        reviewsByRating.put(1, 25L);
        report.setReviewsByRating(reviewsByRating);
    }

    private void generateProviderStatistics(SystemReport report, LocalDateTime startDate, LocalDateTime endDate) {
        report.setActiveProvidersCount(serviceProviderRepository.countByProviderStatus(ProviderStatus.APPROVED));

        // Providers by status
        Map<String, Long> providersByStatus = new HashMap<>();
        providersByStatus.put("APPROVED", serviceProviderRepository.countByProviderStatus(ProviderStatus.APPROVED));
        providersByStatus.put("PENDING_APPROVAL", serviceProviderRepository.countByProviderStatus(ProviderStatus.PENDING_APPROVAL));
        providersByStatus.put("REJECTED", serviceProviderRepository.countByProviderStatus(ProviderStatus.REJECTED));
        providersByStatus.put("SUSPENDED", serviceProviderRepository.countByProviderStatus(ProviderStatus.SUSPENDED));
        report.setProvidersByStatus(providersByStatus);

        // Top providers (would need custom queries)
        Map<String, BigDecimal> topProvidersByEarnings = new HashMap<>();
        topProvidersByEarnings.put("Provider A", BigDecimal.valueOf(5000));
        topProvidersByEarnings.put("Provider B", BigDecimal.valueOf(4500));
        topProvidersByEarnings.put("Provider C", BigDecimal.valueOf(4000));
        report.setTopProvidersByEarnings(topProvidersByEarnings);

        Map<String, BigDecimal> topProvidersByRating = new HashMap<>();
        topProvidersByRating.put("Provider X", BigDecimal.valueOf(4.9));
        topProvidersByRating.put("Provider Y", BigDecimal.valueOf(4.8));
        topProvidersByRating.put("Provider Z", BigDecimal.valueOf(4.7));
        report.setTopProvidersByRating(topProvidersByRating);
    }

    private void generateServiceStatistics(SystemReport report, LocalDateTime startDate, LocalDateTime endDate) {
        // Popular services (would need custom queries)
        Map<String, Long> popularServices = new HashMap<>();
        popularServices.put("House Cleaning", 150L);
        popularServices.put("Plumbing Repair", 120L);
        popularServices.put("Electrical Work", 100L);
        popularServices.put("Gardening", 80L);
        report.setPopularServices(popularServices);

        // Services by category (would need custom queries)
        Map<String, Long> servicesByCategory = new HashMap<>();
        servicesByCategory.put("Cleaning", 200L);
        servicesByCategory.put("Plumbing", 150L);
        servicesByCategory.put("Electrical", 120L);
        servicesByCategory.put("Beauty & Salon", 100L);
        report.setServicesByCategory(servicesByCategory);
    }

    private void generateSystemHealthStatistics(SystemReport report, LocalDateTime startDate, LocalDateTime endDate) {
        // Notification statistics (would need custom queries)
        report.setTotalNotificationsSent(5000L);
        report.setFailedNotifications(50L);
        report.setNotificationSuccessRate(99.0);
    }
}