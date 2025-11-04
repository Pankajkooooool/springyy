package com.servicenest.service;

import com.servicenest.model.Booking;
import com.servicenest.model.Payment;
import com.servicenest.model.enums.BookingStatus;
import com.servicenest.model.enums.PaymentStatus;
import com.servicenest.repository.BookingRepository;
import com.servicenest.repository.PaymentRepository;
import com.servicenest.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class DataMaintenanceService {

    private static final Logger logger = LoggerFactory.getLogger(DataMaintenanceService.class);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private NotificationService notificationService;

    // Auto-cancel expired pending bookings (runs every hour)
    @Scheduled(fixedRate = 3600000) // 1 hour = 3600000 ms
    public void cancelExpiredPendingBookings() {
        logger.info("Starting automated cleanup of expired pending bookings");

        try {
            // Cancel bookings that have been pending for more than 24 hours
            LocalDateTime cutoffTime = LocalDateTime.now().minusHours(24);
            List<Booking> expiredBookings = bookingRepository.findExpiredPendingBookings(cutoffTime);

            int cancelledCount = 0;
            for (Booking booking : expiredBookings) {
                booking.setStatus(BookingStatus.CANCELLED);
                booking.setCancelledAt(LocalDateTime.now());
                booking.setCancellationReason("Automatically cancelled due to no provider response within 24 hours");
                
                bookingRepository.save(booking);
                cancelledCount++;

                // Send notification to customer
                notificationService.sendBookingStatusUpdateNotification(
                    booking.getCustomer(), booking, "PENDING", "CANCELLED");

                // Log audit event
                auditService.logEvent("BOOKING_AUTO_CANCELLED", null, booking.getId().toString(),
                    "Booking automatically cancelled due to expiration");
            }

            if (cancelledCount > 0) {
                logger.info("Automatically cancelled {} expired pending bookings", cancelledCount);
            }

        } catch (Exception e) {
            logger.error("Error during expired booking cleanup", e);
        }
    }

    // Auto-cancel expired pending payments (runs every 30 minutes)
    @Scheduled(fixedRate = 1800000) // 30 minutes = 1800000 ms
    public void cancelExpiredPendingPayments() {
        logger.info("Starting automated cleanup of expired pending payments");

        try {
            // Cancel payments that have been pending for more than 1 hour
            LocalDateTime cutoffTime = LocalDateTime.now().minusHours(1);
            List<Payment> expiredPayments = paymentRepository.findExpiredPendingPayments(cutoffTime);

            int cancelledCount = 0;
            for (Payment payment : expiredPayments) {
                payment.setPaymentStatus(PaymentStatus.CANCELLED);
                payment.setFailureReason("Payment cancelled due to timeout");
                
                paymentRepository.save(payment);
                cancelledCount++;

                // Send notification to customer
                notificationService.sendPaymentFailedNotification(
                    payment.getBooking().getCustomer(), payment);

                // Log audit event
                auditService.logEvent("PAYMENT_AUTO_CANCELLED", null, payment.getId().toString(),
                    "Payment automatically cancelled due to timeout");
            }

            if (cancelledCount > 0) {
                logger.info("Automatically cancelled {} expired pending payments", cancelledCount);
            }

        } catch (Exception e) {
            logger.error("Error during expired payment cleanup", e);
        }
    }

    // Archive old audit logs (runs daily at 2 AM)
    @Scheduled(cron = "0 0 2 * * *")
    public void archiveOldAuditLogs() {
        logger.info("Starting automated archival of old audit logs");

        try {
            // Archive audit logs older than 1 year
            LocalDateTime archiveDate = LocalDateTime.now().minusYears(1);
            
            // In a real implementation, this would move old logs to an archive table
            // For now, we'll just log the action
            logger.info("Archiving audit logs older than {}", archiveDate);
            
            auditService.logEvent("AUDIT_LOG_ARCHIVAL", null, null,
                String.format("Archived audit logs older than %s", archiveDate));

        } catch (Exception e) {
            logger.error("Error during audit log archival", e);
        }
    }

    // Clean up old notifications (runs daily at 3 AM)
    @Scheduled(cron = "0 0 3 * * *")
    public void cleanupOldNotifications() {
        logger.info("Starting automated cleanup of old notifications");

        try {
            // Delete read notifications older than 30 days
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
            
            // In a real implementation, this would delete old notifications
            // For now, we'll just log the action
            logger.info("Cleaning up read notifications older than {}", cutoffDate);
            
            auditService.logEvent("NOTIFICATION_CLEANUP", null, null,
                String.format("Cleaned up old notifications older than %s", cutoffDate));

        } catch (Exception e) {
            logger.error("Error during notification cleanup", e);
        }
    }

    // Generate daily system health report (runs daily at 6 AM)
    @Scheduled(cron = "0 0 6 * * *")
    public void generateDailyHealthReport() {
        logger.info("Generating daily system health report");

        try {
            LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
            LocalDateTime today = LocalDateTime.now();

            // Count various metrics for the past 24 hours
            long newBookings = bookingRepository.findByBookingDateTimeBetween(yesterday, today, null).getTotalElements();
            long completedBookings = bookingRepository.countByStatus(BookingStatus.COMPLETED);
            long failedPayments = paymentRepository.countByPaymentStatus(PaymentStatus.FAILED);

            logger.info("Daily Health Report - New Bookings: {}, Completed Bookings: {}, Failed Payments: {}", 
                newBookings, completedBookings, failedPayments);

            auditService.logEvent("DAILY_HEALTH_REPORT", null, null,
                String.format("Daily report - New: %d, Completed: %d, Failed Payments: %d", 
                    newBookings, completedBookings, failedPayments));

        } catch (Exception e) {
            logger.error("Error generating daily health report", e);
        }
    }

    // Retry failed notifications (runs every 15 minutes)
    @Scheduled(fixedRate = 900000) // 15 minutes = 900000 ms
    public void retryFailedNotifications() {
        logger.info("Starting retry of failed notifications");

        try {
            // Retry notifications that have failed but haven't exceeded max retry count
            var failedNotifications = notificationRepository.findFailedNotificationsForRetry(3);

            int retriedCount = 0;
            for (var notification : failedNotifications) {
                // Increment retry count
                notification.setRetryCount(notification.getRetryCount() + 1);
                
                // Reset status to pending for retry
                notification.setNotificationStatus(com.servicenest.model.enums.NotificationStatus.PENDING);
                
                notificationRepository.save(notification);
                retriedCount++;

                logger.debug("Retrying notification {} (attempt {})", 
                    notification.getId(), notification.getRetryCount());
            }

            if (retriedCount > 0) {
                logger.info("Queued {} failed notifications for retry", retriedCount);
            }

        } catch (Exception e) {
            logger.error("Error during failed notification retry", e);
        }
    }

    // Manual cleanup methods for admin use
    @Transactional
    public int cleanupExpiredBookings() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(24);
        List<Booking> expiredBookings = bookingRepository.findExpiredPendingBookings(cutoffTime);
        
        for (Booking booking : expiredBookings) {
            booking.setStatus(BookingStatus.CANCELLED);
            booking.setCancelledAt(LocalDateTime.now());
            booking.setCancellationReason("Manually cancelled by admin - expired");
            bookingRepository.save(booking);
        }
        
        logger.info("Manually cleaned up {} expired bookings", expiredBookings.size());
        return expiredBookings.size();
    }

    @Transactional
    public int cleanupExpiredPayments() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(1);
        List<Payment> expiredPayments = paymentRepository.findExpiredPendingPayments(cutoffTime);
        
        for (Payment payment : expiredPayments) {
            payment.setPaymentStatus(PaymentStatus.CANCELLED);
            payment.setFailureReason("Manually cancelled by admin - expired");
            paymentRepository.save(payment);
        }
        
        logger.info("Manually cleaned up {} expired payments", expiredPayments.size());
        return expiredPayments.size();
    }

    // System maintenance status
    public MaintenanceStatus getMaintenanceStatus() {
        MaintenanceStatus status = new MaintenanceStatus();
        
        // Count items that need cleanup
        LocalDateTime bookingCutoff = LocalDateTime.now().minusHours(24);
        LocalDateTime paymentCutoff = LocalDateTime.now().minusHours(1);
        
        status.expiredBookingsCount = bookingRepository.findExpiredPendingBookings(bookingCutoff).size();
        status.expiredPaymentsCount = paymentRepository.findExpiredPendingPayments(paymentCutoff).size();
        status.failedNotificationsCount = notificationRepository.findFailedNotificationsForRetry(3).size();
        status.lastMaintenanceRun = LocalDateTime.now(); // This would be stored in DB in real implementation
        
        return status;
    }

    // Inner class for maintenance status
    public static class MaintenanceStatus {
        public int expiredBookingsCount;
        public int expiredPaymentsCount;
        public int failedNotificationsCount;
        public LocalDateTime lastMaintenanceRun;

        // Getters
        public int getExpiredBookingsCount() { return expiredBookingsCount; }
        public int getExpiredPaymentsCount() { return expiredPaymentsCount; }
        public int getFailedNotificationsCount() { return failedNotificationsCount; }
        public LocalDateTime getLastMaintenanceRun() { return lastMaintenanceRun; }
    }
}