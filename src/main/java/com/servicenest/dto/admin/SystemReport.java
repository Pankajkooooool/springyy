package com.servicenest.dto.admin;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public class SystemReport {
    
    private String reportType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime generatedAt;
    
    // User Statistics
    private long newUsersCount;
    private long activeUsersCount;
    private Map<String, Long> usersByRole;
    private Map<String, Long> usersByStatus;
    
    // Booking Statistics
    private long totalBookingsCount;
    private Map<String, Long> bookingsByStatus;
    private Map<String, Long> bookingsByService;
    private BigDecimal totalBookingValue;
    private BigDecimal averageBookingValue;
    
    // Payment Statistics
    private long totalPaymentsCount;
    private Map<String, Long> paymentsByStatus;
    private Map<String, Long> paymentsByMethod;
    private BigDecimal totalRevenue;
    private BigDecimal totalRefunds;
    
    // Review Statistics
    private long totalReviewsCount;
    private Map<Integer, Long> reviewsByRating;
    private BigDecimal averageRating;
    private long recommendationsCount;
    
    // Provider Statistics
    private long activeProvidersCount;
    private Map<String, Long> providersByStatus;
    private Map<String, BigDecimal> topProvidersByEarnings;
    private Map<String, BigDecimal> topProvidersByRating;
    
    // Service Statistics
    private Map<String, Long> popularServices;
    private Map<String, Long> servicesByCategory;
    
    // System Health
    private long totalNotificationsSent;
    private long failedNotifications;
    private double notificationSuccessRate;

    // Constructors
    public SystemReport() {
        this.generatedAt = LocalDateTime.now();
    }

    public SystemReport(String reportType, LocalDateTime startDate, LocalDateTime endDate) {
        this.reportType = reportType;
        this.startDate = startDate;
        this.endDate = endDate;
        this.generatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }

    public long getNewUsersCount() { return newUsersCount; }
    public void setNewUsersCount(long newUsersCount) { this.newUsersCount = newUsersCount; }

    public long getActiveUsersCount() { return activeUsersCount; }
    public void setActiveUsersCount(long activeUsersCount) { this.activeUsersCount = activeUsersCount; }

    public Map<String, Long> getUsersByRole() { return usersByRole; }
    public void setUsersByRole(Map<String, Long> usersByRole) { this.usersByRole = usersByRole; }

    public Map<String, Long> getUsersByStatus() { return usersByStatus; }
    public void setUsersByStatus(Map<String, Long> usersByStatus) { this.usersByStatus = usersByStatus; }

    public long getTotalBookingsCount() { return totalBookingsCount; }
    public void setTotalBookingsCount(long totalBookingsCount) { this.totalBookingsCount = totalBookingsCount; }

    public Map<String, Long> getBookingsByStatus() { return bookingsByStatus; }
    public void setBookingsByStatus(Map<String, Long> bookingsByStatus) { this.bookingsByStatus = bookingsByStatus; }

    public Map<String, Long> getBookingsByService() { return bookingsByService; }
    public void setBookingsByService(Map<String, Long> bookingsByService) { this.bookingsByService = bookingsByService; }

    public BigDecimal getTotalBookingValue() { return totalBookingValue; }
    public void setTotalBookingValue(BigDecimal totalBookingValue) { this.totalBookingValue = totalBookingValue; }

    public BigDecimal getAverageBookingValue() { return averageBookingValue; }
    public void setAverageBookingValue(BigDecimal averageBookingValue) { this.averageBookingValue = averageBookingValue; }

    public long getTotalPaymentsCount() { return totalPaymentsCount; }
    public void setTotalPaymentsCount(long totalPaymentsCount) { this.totalPaymentsCount = totalPaymentsCount; }

    public Map<String, Long> getPaymentsByStatus() { return paymentsByStatus; }
    public void setPaymentsByStatus(Map<String, Long> paymentsByStatus) { this.paymentsByStatus = paymentsByStatus; }

    public Map<String, Long> getPaymentsByMethod() { return paymentsByMethod; }
    public void setPaymentsByMethod(Map<String, Long> paymentsByMethod) { this.paymentsByMethod = paymentsByMethod; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public BigDecimal getTotalRefunds() { return totalRefunds; }
    public void setTotalRefunds(BigDecimal totalRefunds) { this.totalRefunds = totalRefunds; }

    public long getTotalReviewsCount() { return totalReviewsCount; }
    public void setTotalReviewsCount(long totalReviewsCount) { this.totalReviewsCount = totalReviewsCount; }

    public Map<Integer, Long> getReviewsByRating() { return reviewsByRating; }
    public void setReviewsByRating(Map<Integer, Long> reviewsByRating) { this.reviewsByRating = reviewsByRating; }

    public BigDecimal getAverageRating() { return averageRating; }
    public void setAverageRating(BigDecimal averageRating) { this.averageRating = averageRating; }

    public long getRecommendationsCount() { return recommendationsCount; }
    public void setRecommendationsCount(long recommendationsCount) { this.recommendationsCount = recommendationsCount; }

    public long getActiveProvidersCount() { return activeProvidersCount; }
    public void setActiveProvidersCount(long activeProvidersCount) { this.activeProvidersCount = activeProvidersCount; }

    public Map<String, Long> getProvidersByStatus() { return providersByStatus; }
    public void setProvidersByStatus(Map<String, Long> providersByStatus) { this.providersByStatus = providersByStatus; }

    public Map<String, BigDecimal> getTopProvidersByEarnings() { return topProvidersByEarnings; }
    public void setTopProvidersByEarnings(Map<String, BigDecimal> topProvidersByEarnings) { this.topProvidersByEarnings = topProvidersByEarnings; }

    public Map<String, BigDecimal> getTopProvidersByRating() { return topProvidersByRating; }
    public void setTopProvidersByRating(Map<String, BigDecimal> topProvidersByRating) { this.topProvidersByRating = topProvidersByRating; }

    public Map<String, Long> getPopularServices() { return popularServices; }
    public void setPopularServices(Map<String, Long> popularServices) { this.popularServices = popularServices; }

    public Map<String, Long> getServicesByCategory() { return servicesByCategory; }
    public void setServicesByCategory(Map<String, Long> servicesByCategory) { this.servicesByCategory = servicesByCategory; }

    public long getTotalNotificationsSent() { return totalNotificationsSent; }
    public void setTotalNotificationsSent(long totalNotificationsSent) { this.totalNotificationsSent = totalNotificationsSent; }

    public long getFailedNotifications() { return failedNotifications; }
    public void setFailedNotifications(long failedNotifications) { this.failedNotifications = failedNotifications; }

    public double getNotificationSuccessRate() { return notificationSuccessRate; }
    public void setNotificationSuccessRate(double notificationSuccessRate) { this.notificationSuccessRate = notificationSuccessRate; }
}