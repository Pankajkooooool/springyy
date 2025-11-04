package com.servicenest.service;

import com.servicenest.dto.notification.NotificationResponse;
import com.servicenest.model.*;
import com.servicenest.model.enums.NotificationStatus;
import com.servicenest.model.enums.NotificationType;
import com.servicenest.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private NotificationRepository notificationRepository;

    // Booking-related notifications
    @Async
    public void sendBookingConfirmationNotification(User customer, Booking booking) {
        String title = "Booking Confirmed";
        String message = String.format("Your booking for %s on %s has been confirmed. Booking ID: %d",
                booking.getServiceProviderService().getService().getName(),
                booking.getBookingDateTime().toString(),
                booking.getId());

        sendNotification(customer, title, message, NotificationType.EMAIL, 
                booking.getId().toString(), "BOOKING");
    }

    @Async
    public void sendBookingReminderNotification(User customer, Booking booking) {
        String title = "Booking Reminder";
        String message = String.format("Reminder: Your %s service is scheduled for %s. Address: %s",
                booking.getServiceProviderService().getService().getName(),
                booking.getBookingDateTime().toString(),
                booking.getServiceAddress());

        sendNotification(customer, title, message, NotificationType.EMAIL, 
                booking.getId().toString(), "BOOKING");
    }

    @Async
    public void sendBookingStatusUpdateNotification(User user, Booking booking, String oldStatus, String newStatus) {
        String title = "Booking Status Updated";
        String message = String.format("Your booking #%d status has been updated from %s to %s",
                booking.getId(), oldStatus, newStatus);

        sendNotification(user, title, message, NotificationType.EMAIL, 
                booking.getId().toString(), "BOOKING");
    }

    @Async
    public void sendNewBookingNotification(User serviceProvider, Booking booking) {
        String title = "New Booking Request";
        String message = String.format("You have a new booking request for %s on %s. Please confirm or reject.",
                booking.getServiceProviderService().getService().getName(),
                booking.getBookingDateTime().toString());

        sendNotification(serviceProvider, title, message, NotificationType.EMAIL, 
                booking.getId().toString(), "BOOKING");
    }

    // Payment-related notifications
    @Async
    public void sendPaymentSuccessNotification(User customer, Payment payment) {
        String title = "Payment Successful";
        String message = String.format("Your payment of $%.2f has been processed successfully. Transaction ID: %s",
                payment.getAmount(), payment.getTransactionId());

        sendNotification(customer, title, message, NotificationType.EMAIL, 
                payment.getId().toString(), "PAYMENT");
    }

    @Async
    public void sendPaymentFailedNotification(User customer, Payment payment) {
        String title = "Payment Failed";
        String message = String.format("Your payment of $%.2f could not be processed. Reason: %s",
                payment.getAmount(), payment.getFailureReason());

        sendNotification(customer, title, message, NotificationType.EMAIL, 
                payment.getId().toString(), "PAYMENT");
    }

    @Async
    public void sendPaymentReceivedNotification(User serviceProvider, Payment payment) {
        String title = "Payment Received";
        String message = String.format("You have received a payment of $%.2f for your service. Transaction ID: %s",
                payment.getAmount(), payment.getTransactionId());

        sendNotification(serviceProvider, title, message, NotificationType.EMAIL, 
                payment.getId().toString(), "PAYMENT");
    }

    @Async
    public void sendRefundProcessedNotification(User customer, Payment payment) {
        String title = "Refund Processed";
        String message = String.format("Your refund of $%.2f has been processed. Reason: %s",
                payment.getRefundAmount(), payment.getRefundReason());

        sendNotification(customer, title, message, NotificationType.EMAIL, 
                payment.getId().toString(), "PAYMENT");
    }

    // Review-related notifications
    @Async
    public void sendNewReviewNotification(User serviceProvider, Review review) {
        String title = "New Review Received";
        String message = String.format("You have received a new %d-star review for your service. Check it out!",
                review.getRating());

        sendNotification(serviceProvider, title, message, NotificationType.EMAIL, 
                review.getId().toString(), "REVIEW");
    }

    @Async
    public void sendReviewResponseNotification(User customer, Review review) {
        String title = "Service Provider Responded";
        String message = String.format("The service provider has responded to your review. Check their response!");

        sendNotification(customer, title, message, NotificationType.EMAIL, 
                review.getId().toString(), "REVIEW");
    }

    // General notification methods
    public NotificationResponse sendNotification(User user, String title, String message, 
                                               NotificationType type, String referenceId, String referenceType) {
        Notification notification = new Notification(user, title, message, type);
        notification.setReferenceId(referenceId);
        notification.setReferenceType(referenceType);
        
        notification = notificationRepository.save(notification);

        // Simulate sending notification
        simulateNotificationSending(notification);

        return convertToNotificationResponse(notification);
    }

    public NotificationResponse scheduleNotification(User user, String title, String message, 
                                                   NotificationType type, LocalDateTime scheduledAt,
                                                   String referenceId, String referenceType) {
        Notification notification = new Notification(user, title, message, type);
        notification.setScheduledAt(scheduledAt);
        notification.setReferenceId(referenceId);
        notification.setReferenceType(referenceType);
        
        notification = notificationRepository.save(notification);

        return convertToNotificationResponse(notification);
    }

    // Notification retrieval
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUserNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserId(userId, pageable)
                .map(this::convertToNotificationResponse);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findUnreadNotificationsByUser(userId, pageable)
                .stream()
                .map(this::convertToNotificationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long getUnreadNotificationCount(Long userId) {
        return notificationRepository.countUnreadNotifications(userId);
    }

    // Mark notifications as read
    public void markNotificationAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied to this notification");
        }

        if (notification.getReadAt() == null) {
            notification.setReadAt(LocalDateTime.now());
            notification.setNotificationStatus(NotificationStatus.READ);
            notificationRepository.save(notification);
        }
    }

    public void markAllNotificationsAsRead(Long userId) {
        List<Notification> unreadNotifications = notificationRepository
                .findUnreadNotificationsByUser(userId, Pageable.unpaged());

        LocalDateTime now = LocalDateTime.now();
        for (Notification notification : unreadNotifications) {
            notification.setReadAt(now);
            notification.setNotificationStatus(NotificationStatus.READ);
        }

        notificationRepository.saveAll(unreadNotifications);
    }

    // Simulate notification sending (Email/SMS simulation via logs)
    @Async
    private void simulateNotificationSending(Notification notification) {
        try {
            // Simulate processing delay
            Thread.sleep(500);

            switch (notification.getNotificationType()) {
                case EMAIL:
                    simulateEmailSending(notification);
                    break;
                case SMS:
                    simulateSmsSending(notification);
                    break;
                case PUSH_NOTIFICATION:
                    simulatePushNotificationSending(notification);
                    break;
                case IN_APP:
                    // In-app notifications are immediately available
                    notification.setNotificationStatus(NotificationStatus.DELIVERED);
                    break;
            }

            notification.setSentAt(LocalDateTime.now());
            notification.setDeliveredAt(LocalDateTime.now());
            notificationRepository.save(notification);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            notification.setNotificationStatus(NotificationStatus.FAILED);
            notification.setFailureReason("Processing interrupted");
            notificationRepository.save(notification);
        } catch (Exception e) {
            notification.setNotificationStatus(NotificationStatus.FAILED);
            notification.setFailureReason(e.getMessage());
            notificationRepository.save(notification);
        }
    }

    private void simulateEmailSending(Notification notification) {
        logger.info("📧 EMAIL SENT TO: {} | SUBJECT: {} | MESSAGE: {}", 
                notification.getRecipientEmail(), 
                notification.getTitle(), 
                notification.getMessage());
        
        notification.setNotificationStatus(NotificationStatus.SENT);
    }

    private void simulateSmsSending(Notification notification) {
        logger.info("📱 SMS SENT TO: {} | MESSAGE: {} - {}", 
                notification.getRecipientPhone(), 
                notification.getTitle(), 
                notification.getMessage());
        
        notification.setNotificationStatus(NotificationStatus.SENT);
    }

    private void simulatePushNotificationSending(Notification notification) {
        logger.info("🔔 PUSH NOTIFICATION SENT TO USER: {} | TITLE: {} | MESSAGE: {}", 
                notification.getUser().getId(), 
                notification.getTitle(), 
                notification.getMessage());
        
        notification.setNotificationStatus(NotificationStatus.SENT);
    }

    // Helper methods
    private NotificationResponse convertToNotificationResponse(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setTitle(notification.getTitle());
        response.setMessage(notification.getMessage());
        response.setNotificationType(notification.getNotificationType());
        response.setNotificationStatus(notification.getNotificationStatus());
        response.setReferenceId(notification.getReferenceId());
        response.setReferenceType(notification.getReferenceType());
        response.setSentAt(notification.getSentAt());
        response.setReadAt(notification.getReadAt());
        response.setScheduledAt(notification.getScheduledAt());
        response.setCreatedAt(notification.getCreatedAt());
        return response;
    }
}