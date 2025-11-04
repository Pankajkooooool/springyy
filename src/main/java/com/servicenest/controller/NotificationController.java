package com.servicenest.controller;

import com.servicenest.dto.notification.NotificationResponse;
import com.servicenest.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notification Management", description = "Notification management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // Notification Retrieval
    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('SERVICE_PROVIDER') or hasRole('ADMIN')")
    @Operation(summary = "Get my notifications", description = "Get current user's notifications")
    public ResponseEntity<Page<NotificationResponse>> getMyNotifications(
            @PageableDefault(size = 20) Pageable pageable) {
        // TODO: Extract user ID from JWT token
        Long userId = 1L; // Placeholder
        Page<NotificationResponse> notifications = notificationService.getUserNotifications(userId, pageable);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('SERVICE_PROVIDER') or hasRole('ADMIN')")
    @Operation(summary = "Get unread notifications", description = "Get current user's unread notifications")
    public ResponseEntity<List<NotificationResponse>> getUnreadNotifications(
            @PageableDefault(size = 50) Pageable pageable) {
        // TODO: Extract user ID from JWT token
        Long userId = 1L; // Placeholder
        List<NotificationResponse> notifications = notificationService.getUnreadNotifications(userId, pageable);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread/count")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('SERVICE_PROVIDER') or hasRole('ADMIN')")
    @Operation(summary = "Get unread notification count", description = "Get count of unread notifications")
    public ResponseEntity<Long> getUnreadNotificationCount() {
        // TODO: Extract user ID from JWT token
        Long userId = 1L; // Placeholder
        long count = notificationService.getUnreadNotificationCount(userId);
        return ResponseEntity.ok(count);
    }

    // Notification Actions
    @PutMapping("/{notificationId}/read")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('SERVICE_PROVIDER') or hasRole('ADMIN')")
    @Operation(summary = "Mark notification as read", description = "Mark a specific notification as read")
    public ResponseEntity<String> markNotificationAsRead(@PathVariable Long notificationId) {
        // TODO: Extract user ID from JWT token
        Long userId = 1L; // Placeholder
        notificationService.markNotificationAsRead(notificationId, userId);
        return ResponseEntity.ok("Notification marked as read");
    }

    @PutMapping("/read-all")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('SERVICE_PROVIDER') or hasRole('ADMIN')")
    @Operation(summary = "Mark all notifications as read", description = "Mark all user's notifications as read")
    public ResponseEntity<String> markAllNotificationsAsRead() {
        // TODO: Extract user ID from JWT token
        Long userId = 1L; // Placeholder
        notificationService.markAllNotificationsAsRead(userId);
        return ResponseEntity.ok("All notifications marked as read");
    }
}