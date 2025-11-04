package com.servicenest.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.servicenest.dto.admin.SystemReport;
import com.servicenest.model.enums.BookingStatus;
import com.servicenest.model.enums.PaymentStatus;
import com.servicenest.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ReportingService {

    private static final Logger logger = LoggerFactory.getLogger(ReportingService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private AuditService auditService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final CsvMapper csvMapper = new CsvMapper();

    // Generate comprehensive business report
    public BusinessReport generateBusinessReport(LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Generating business report for period: {} to {}", startDate, endDate);

        BusinessReport report = new BusinessReport();
        report.reportPeriod = String.format("%s to %s", 
            startDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
            endDate.format(DateTimeFormatter.ISO_LOCAL_DATE));
        report.generatedAt = LocalDateTime.now();

        // Revenue metrics
        report.totalRevenue = paymentRepository.getTotalRevenueInPeriod(startDate, endDate);
        if (report.totalRevenue == null) report.totalRevenue = BigDecimal.ZERO;

        // Booking metrics
        report.totalBookings = bookingRepository.findByBookingDateTimeBetween(startDate, endDate, null).getTotalElements();
        report.completedBookings = bookingRepository.countByStatus(BookingStatus.COMPLETED);
        report.cancelledBookings = bookingRepository.countByStatus(BookingStatus.CANCELLED);

        // Calculate completion rate
        if (report.totalBookings > 0) {
            report.completionRate = (double) report.completedBookings / report.totalBookings * 100;
        }

        // Average booking value
        if (report.totalBookings > 0 && report.totalRevenue.compareTo(BigDecimal.ZERO) > 0) {
            report.averageBookingValue = report.totalRevenue.divide(
                BigDecimal.valueOf(report.totalBookings), 2, BigDecimal.ROUND_HALF_UP);
        } else {
            report.averageBookingValue = BigDecimal.ZERO;
        }

        // Customer metrics
        report.totalCustomers = userRepository.countByRole(com.servicenest.model.enums.UserRole.CUSTOMER);
        report.activeProviders = serviceProviderRepository.countByProviderStatus(
            com.servicenest.model.enums.ProviderStatus.APPROVED);

        // Review metrics
        report.totalReviews = reviewRepository.count();
        report.averageRating = BigDecimal.valueOf(4.2); // Placeholder - would calculate from actual data

        // Top performing services (placeholder data)
        report.topServices = Arrays.asList(
            new ServicePerformance("House Cleaning", 150L, BigDecimal.valueOf(7500)),
            new ServicePerformance("Plumbing Repair", 120L, BigDecimal.valueOf(6000)),
            new ServicePerformance("Electrical Work", 100L, BigDecimal.valueOf(5000))
        );

        logger.info("Business report generated successfully");
        return report;
    }

    // Generate financial report
    public FinancialReport generateFinancialReport(LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Generating financial report for period: {} to {}", startDate, endDate);

        FinancialReport report = new FinancialReport();
        report.reportPeriod = String.format("%s to %s", 
            startDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
            endDate.format(DateTimeFormatter.ISO_LOCAL_DATE));
        report.generatedAt = LocalDateTime.now();

        // Revenue breakdown
        report.totalRevenue = paymentRepository.getTotalRevenueInPeriod(startDate, endDate);
        if (report.totalRevenue == null) report.totalRevenue = BigDecimal.ZERO;

        // Payment method breakdown (placeholder data)
        report.paymentMethodBreakdown = Map.of(
            "CREDIT_CARD", BigDecimal.valueOf(15000),
            "DEBIT_CARD", BigDecimal.valueOf(8000),
            "DIGITAL_WALLET", BigDecimal.valueOf(5000),
            "BANK_TRANSFER", BigDecimal.valueOf(2000)
        );

        // Payment status breakdown
        report.completedPayments = paymentRepository.countByPaymentStatus(PaymentStatus.COMPLETED);
        report.failedPayments = paymentRepository.countByPaymentStatus(PaymentStatus.FAILED);
        report.refundedPayments = paymentRepository.countByPaymentStatus(PaymentStatus.REFUNDED);

        // Calculate success rate
        long totalPaymentAttempts = report.completedPayments + report.failedPayments;
        if (totalPaymentAttempts > 0) {
            report.paymentSuccessRate = (double) report.completedPayments / totalPaymentAttempts * 100;
        }

        // Platform fees (assuming 5% platform fee)
        report.platformFees = report.totalRevenue.multiply(BigDecimal.valueOf(0.05));
        report.providerEarnings = report.totalRevenue.subtract(report.platformFees);

        logger.info("Financial report generated successfully");
        return report;
    }

    // Export report as JSON
    public byte[] exportReportAsJson(Object report) throws IOException {
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(report);
    }

    // Export report as CSV
    public byte[] exportReportAsCsv(List<?> data, Class<?> type) throws IOException {
        CsvSchema schema = csvMapper.schemaFor(type).withHeader();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        csvMapper.writer(schema).writeValue(outputStream, data);
        return outputStream.toByteArray();
    }

    // Generate user activity report
    public UserActivityReport generateUserActivityReport(LocalDateTime startDate, LocalDateTime endDate) {
        UserActivityReport report = new UserActivityReport();
        report.reportPeriod = String.format("%s to %s", 
            startDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
            endDate.format(DateTimeFormatter.ISO_LOCAL_DATE));
        report.generatedAt = LocalDateTime.now();

        // User registration trends (placeholder data)
        report.newUserRegistrations = 150L;
        report.activeUsers = 1200L;
        report.userRetentionRate = 85.5;

        // Booking activity
        report.averageBookingsPerUser = 2.5;
        report.repeatCustomerRate = 65.0;

        // Geographic distribution (placeholder data)
        report.topCities = Arrays.asList(
            new CityStats("New York", 450L),
            new CityStats("Los Angeles", 380L),
            new CityStats("Chicago", 320L)
        );

        return report;
    }

    // Generate provider performance report
    public ProviderPerformanceReport generateProviderPerformanceReport(LocalDateTime startDate, LocalDateTime endDate) {
        ProviderPerformanceReport report = new ProviderPerformanceReport();
        report.reportPeriod = String.format("%s to %s", 
            startDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
            endDate.format(DateTimeFormatter.ISO_LOCAL_DATE));
        report.generatedAt = LocalDateTime.now();

        // Provider metrics
        report.totalProviders = serviceProviderRepository.count();
        report.activeProviders = serviceProviderRepository.countByProviderStatus(
            com.servicenest.model.enums.ProviderStatus.APPROVED);
        report.averageProviderRating = BigDecimal.valueOf(4.2);

        // Top performers (placeholder data)
        report.topProvidersByEarnings = Arrays.asList(
            new ProviderPerformance("Provider A", BigDecimal.valueOf(5000), BigDecimal.valueOf(4.8), 45L),
            new ProviderPerformance("Provider B", BigDecimal.valueOf(4500), BigDecimal.valueOf(4.7), 42L),
            new ProviderPerformance("Provider C", BigDecimal.valueOf(4000), BigDecimal.valueOf(4.9), 38L)
        );

        report.topProvidersByRating = Arrays.asList(
            new ProviderPerformance("Provider X", BigDecimal.valueOf(3500), BigDecimal.valueOf(4.9), 35L),
            new ProviderPerformance("Provider Y", BigDecimal.valueOf(3800), BigDecimal.valueOf(4.8), 40L),
            new ProviderPerformance("Provider Z", BigDecimal.valueOf(3200), BigDecimal.valueOf(4.8), 32L)
        );

        return report;
    }

    // Inner classes for different report types
    public static class BusinessReport {
        public String reportPeriod;
        public LocalDateTime generatedAt;
        public BigDecimal totalRevenue;
        public long totalBookings;
        public long completedBookings;
        public long cancelledBookings;
        public double completionRate;
        public BigDecimal averageBookingValue;
        public long totalCustomers;
        public long activeProviders;
        public long totalReviews;
        public BigDecimal averageRating;
        public List<ServicePerformance> topServices;
    }

    public static class FinancialReport {
        public String reportPeriod;
        public LocalDateTime generatedAt;
        public BigDecimal totalRevenue;
        public Map<String, BigDecimal> paymentMethodBreakdown;
        public long completedPayments;
        public long failedPayments;
        public long refundedPayments;
        public double paymentSuccessRate;
        public BigDecimal platformFees;
        public BigDecimal providerEarnings;
    }

    public static class UserActivityReport {
        public String reportPeriod;
        public LocalDateTime generatedAt;
        public long newUserRegistrations;
        public long activeUsers;
        public double userRetentionRate;
        public double averageBookingsPerUser;
        public double repeatCustomerRate;
        public List<CityStats> topCities;
    }

    public static class ProviderPerformanceReport {
        public String reportPeriod;
        public LocalDateTime generatedAt;
        public long totalProviders;
        public long activeProviders;
        public BigDecimal averageProviderRating;
        public List<ProviderPerformance> topProvidersByEarnings;
        public List<ProviderPerformance> topProvidersByRating;
    }

    public static class ServicePerformance {
        public String serviceName;
        public Long bookingCount;
        public BigDecimal revenue;

        public ServicePerformance(String serviceName, Long bookingCount, BigDecimal revenue) {
            this.serviceName = serviceName;
            this.bookingCount = bookingCount;
            this.revenue = revenue;
        }
    }

    public static class CityStats {
        public String cityName;
        public Long userCount;

        public CityStats(String cityName, Long userCount) {
            this.cityName = cityName;
            this.userCount = userCount;
        }
    }

    public static class ProviderPerformance {
        public String providerName;
        public BigDecimal earnings;
        public BigDecimal rating;
        public Long completedBookings;

        public ProviderPerformance(String providerName, BigDecimal earnings, BigDecimal rating, Long completedBookings) {
            this.providerName = providerName;
            this.earnings = earnings;
            this.rating = rating;
            this.completedBookings = completedBookings;
        }
    }
}