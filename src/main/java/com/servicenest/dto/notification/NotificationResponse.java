package com.servicenest.dto.notification;

import com.servicenest.model.enums.NotificationStatus;
import com.servicenest.model.enums.NotificationType;

import java.time.LocalDateTime;

public class NotificationResponse {
    
    private Long id;
    private String title;
    private String message;
    private NotificationType notificationType;
    private NotificationStatus notificationStatus;
    private String referenceId;
    private String referenceType;
    private LocalDateTime sentAt;
    private LocalDateTime readAt;
    private LocalDateTime scheduledAt;
    private LocalDateTime createdAt;

    // Constructors
    public NotificationResponse() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public NotificationType getNotificationType() { return notificationType; }
    public void setNotificationType(NotificationType notificationType) { this.notificationType = notificationType; }

    public NotificationStatus getNotificationStatus() { return notificationStatus; }
    public void setNotificationStatus(NotificationStatus notificationStatus) { this.notificationStatus = notificationStatus; }

    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }

    public String getReferenceType() { return referenceType; }
    public void setReferenceType(String referenceType) { this.referenceType = referenceType; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }

    public LocalDateTime getReadAt() { return readAt; }
    public void setReadAt(LocalDateTime readAt) { this.readAt = readAt; }

    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}