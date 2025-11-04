package com.servicenest.controller;

import com.servicenest.dto.audit.AuditLogResponse;
import com.servicenest.model.AuditLog;
import com.servicenest.service.AuditService;
import com.servicenest.util.PageableUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/audit")
@Tag(name = "Audit Management", description = "System audit trail and logging")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")
public class AuditController {

    @Autowired
    private AuditService auditService;

    @GetMapping
    @Operation(summary = "Get audit logs", description = "Get paginated audit logs with sorting")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogs(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        
        Pageable pageable = PageableUtils.createPageable(page, size, sortBy, sortDirection);
        Page<AuditLog> auditLogs = auditService.getAuditLogs(pageable);
        Page<AuditLogResponse> response = auditLogs.map(this::convertToAuditLogResponse);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get audit logs by user", description = "Get audit logs for a specific user")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        
        Pageable pageable = PageableUtils.createPageable(page, size, sortBy, sortDirection);
        Page<AuditLog> auditLogs = auditService.getAuditLogsByUser(userId, pageable);
        Page<AuditLogResponse> response = auditLogs.map(this::convertToAuditLogResponse);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/action/{action}")
    @Operation(summary = "Get audit logs by action", description = "Get audit logs for a specific action type")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByAction(
            @PathVariable String action,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        
        Pageable pageable = PageableUtils.createPageable(page, size, sortBy, sortDirection);
        Page<AuditLog> auditLogs = auditService.getAuditLogsByAction(action, pageable);
        Page<AuditLogResponse> response = auditLogs.map(this::convertToAuditLogResponse);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/date-range")
    @Operation(summary = "Get audit logs by date range", description = "Get audit logs within a specific date range")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        
        Pageable pageable = PageableUtils.createPageable(page, size, sortBy, sortDirection);
        Page<AuditLog> auditLogs = auditService.getAuditLogsByDateRange(startDate, endDate, pageable);
        Page<AuditLogResponse> response = auditLogs.map(this::convertToAuditLogResponse);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search audit logs", description = "Search audit logs with multiple filters")
    public ResponseEntity<Page<AuditLogResponse>> searchAuditLogs(
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        
        Pageable pageable = PageableUtils.createPageable(page, size, sortBy, sortDirection);
        Page<AuditLog> auditLogs = auditService.searchAuditLogs(action, userId, startDate, endDate, pageable);
        Page<AuditLogResponse> response = auditLogs.map(this::convertToAuditLogResponse);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/actions")
    @Operation(summary = "Get available audit actions", description = "Get list of all available audit action types")
    public ResponseEntity<java.util.List<String>> getAvailableActions() {
        // This would return all distinct action types from the database
        java.util.List<String> actions = java.util.Arrays.asList(
            "USER_REGISTRATION", "USER_LOGIN", "USER_BLOCKED", "USER_UNBLOCKED",
            "BOOKING_CREATED", "BOOKING_CONFIRMED", "BOOKING_CANCELLED", "BOOKING_COMPLETED",
            "PAYMENT_INITIATED", "PAYMENT_COMPLETED", "PAYMENT_FAILED", "PAYMENT_REFUNDED",
            "REVIEW_CREATED", "REVIEW_RESPONSE_ADDED",
            "SERVICE_CATEGORY_CREATED", "SERVICE_CREATED", "SERVICE_UPDATED", "SERVICE_DELETED",
            "PROVIDER_APPROVED", "PROVIDER_REJECTED", "PROVIDER_STATUS_CHANGED",
            "SYSTEM_REPORT_GENERATED", "AUDIT_LOG_ARCHIVAL", "NOTIFICATION_CLEANUP"
        );
        
        return ResponseEntity.ok(actions);
    }

    @GetMapping("/stats")
    @Operation(summary = "Get audit statistics", description = "Get audit log statistics and metrics")
    public ResponseEntity<AuditStats> getAuditStats() {
        AuditStats stats = new AuditStats();
        
        // These would be calculated from actual data
        stats.totalLogs = 10000L;
        stats.logsToday = 150L;
        stats.logsThisWeek = 1200L;
        stats.logsThisMonth = 5000L;
        stats.mostCommonAction = "USER_LOGIN";
        stats.mostActiveUser = "admin@servicenest.com";
        
        return ResponseEntity.ok(stats);
    }

    // Helper method to convert AuditLog to AuditLogResponse
    private AuditLogResponse convertToAuditLogResponse(AuditLog auditLog) {
        return new AuditLogResponse(
            auditLog.getId(),
            auditLog.getAction(),
            auditLog.getUserId(),
            "User " + auditLog.getUserId(), // In real implementation, would fetch actual user name
            auditLog.getTargetId(),
            auditLog.getDetails(),
            auditLog.getIpAddress(),
            auditLog.getCreatedAt()
        );
    }

    // Inner class for audit statistics
    public static class AuditStats {
        public Long totalLogs;
        public Long logsToday;
        public Long logsThisWeek;
        public Long logsThisMonth;
        public String mostCommonAction;
        public String mostActiveUser;

        // Getters
        public Long getTotalLogs() { return totalLogs; }
        public Long getLogsToday() { return logsToday; }
        public Long getLogsThisWeek() { return logsThisWeek; }
        public Long getLogsThisMonth() { return logsThisMonth; }
        public String getMostCommonAction() { return mostCommonAction; }
        public String getMostActiveUser() { return mostActiveUser; }
    }
}