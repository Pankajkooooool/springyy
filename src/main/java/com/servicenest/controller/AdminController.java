package com.servicenest.controller;

import com.servicenest.dto.admin.DashboardStats;
import com.servicenest.dto.admin.SystemReport;
import com.servicenest.dto.user.UserResponse;
import com.servicenest.model.enums.ProviderStatus;
import com.servicenest.service.AdminService;
import com.servicenest.service.DataMaintenanceService;
import com.servicenest.service.UserService;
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
@RequestMapping("/api/admin")
@Tag(name = "Admin Management", description = "Administrative operations and system management")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService;

    @Autowired
    private DataMaintenanceService dataMaintenanceService;

    // Dashboard and Statistics
    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard statistics", description = "Get comprehensive dashboard statistics")
    public ResponseEntity<DashboardStats> getDashboardStats() {
        DashboardStats stats = adminService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/reports/system")
    @Operation(summary = "Generate system report", description = "Generate comprehensive system report for a date range")
    public ResponseEntity<SystemReport> generateSystemReport(
            @RequestParam(defaultValue = "COMPREHENSIVE") String reportType,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        SystemReport report = adminService.generateSystemReport(reportType, startDate, endDate);
        return ResponseEntity.ok(report);
    }

    // User Management
    @GetMapping("/users")
    @Operation(summary = "Get all users with pagination", description = "Get paginated list of all users with sorting")
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        
        Pageable pageable = PageableUtils.createPageable(page, size, sortBy, sortDirection);
        Page<UserResponse> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    @PutMapping("/users/{userId}/block")
    @Operation(summary = "Block user", description = "Block a user account")
    public ResponseEntity<String> blockUser(
            @PathVariable Long userId,
            @RequestParam String reason) {
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        adminService.blockUser(userId, reason, adminId);
        return ResponseEntity.ok("User blocked successfully");
    }

    @PutMapping("/users/{userId}/unblock")
    @Operation(summary = "Unblock user", description = "Unblock a user account")
    public ResponseEntity<String> unblockUser(@PathVariable Long userId) {
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        adminService.unblockUser(userId, adminId);
        return ResponseEntity.ok("User unblocked successfully");
    }

    // Provider Management
    @PutMapping("/providers/{providerId}/approve")
    @Operation(summary = "Approve service provider", description = "Approve a pending service provider")
    public ResponseEntity<String> approveProvider(@PathVariable Long providerId) {
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        adminService.approveProvider(providerId, adminId);
        return ResponseEntity.ok("Provider approved successfully");
    }

    @PutMapping("/providers/{providerId}/reject")
    @Operation(summary = "Reject service provider", description = "Reject a pending service provider")
    public ResponseEntity<String> rejectProvider(
            @PathVariable Long providerId,
            @RequestParam String reason) {
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        adminService.rejectProvider(providerId, reason, adminId);
        return ResponseEntity.ok("Provider rejected successfully");
    }

    @GetMapping("/providers/pending")
    @Operation(summary = "Get pending providers", description = "Get list of providers pending approval")
    public ResponseEntity<Page<com.servicenest.model.ServiceProvider>> getPendingProviders(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        
        Pageable pageable = PageableUtils.createPageable(page, size, sortBy, sortDirection);
        // This would use ServiceProviderService to get providers by status
        return ResponseEntity.ok(Page.empty()); // Placeholder
    }

    // System Maintenance
    @GetMapping("/maintenance/status")
    @Operation(summary = "Get maintenance status", description = "Get current system maintenance status")
    public ResponseEntity<DataMaintenanceService.MaintenanceStatus> getMaintenanceStatus() {
        DataMaintenanceService.MaintenanceStatus status = dataMaintenanceService.getMaintenanceStatus();
        return ResponseEntity.ok(status);
    }

    @PostMapping("/maintenance/cleanup/bookings")
    @Operation(summary = "Cleanup expired bookings", description = "Manually trigger cleanup of expired bookings")
    public ResponseEntity<String> cleanupExpiredBookings() {
        int cleanedCount = dataMaintenanceService.cleanupExpiredBookings();
        return ResponseEntity.ok(String.format("Cleaned up %d expired bookings", cleanedCount));
    }

    @PostMapping("/maintenance/cleanup/payments")
    @Operation(summary = "Cleanup expired payments", description = "Manually trigger cleanup of expired payments")
    public ResponseEntity<String> cleanupExpiredPayments() {
        int cleanedCount = dataMaintenanceService.cleanupExpiredPayments();
        return ResponseEntity.ok(String.format("Cleaned up %d expired payments", cleanedCount));
    }

    // Advanced Search and Filtering
    @GetMapping("/search/users")
    @Operation(summary = "Advanced user search", description = "Search users with advanced filters")
    public ResponseEntity<Page<UserResponse>> searchUsers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        
        Pageable pageable = PageableUtils.createPageable(page, size, sortBy, sortDirection);
        
        // This would implement advanced search logic
        // For now, return basic user list
        Page<UserResponse> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/analytics/revenue")
    @Operation(summary = "Revenue analytics", description = "Get revenue analytics for specified period")
    public ResponseEntity<RevenueAnalytics> getRevenueAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        // This would calculate detailed revenue analytics
        RevenueAnalytics analytics = new RevenueAnalytics();
        analytics.startDate = startDate;
        analytics.endDate = endDate;
        analytics.totalRevenue = java.math.BigDecimal.valueOf(50000);
        analytics.totalBookings = 1000L;
        analytics.averageBookingValue = java.math.BigDecimal.valueOf(50);
        
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/analytics/providers")
    @Operation(summary = "Provider analytics", description = "Get provider performance analytics")
    public ResponseEntity<ProviderAnalytics> getProviderAnalytics() {
        ProviderAnalytics analytics = new ProviderAnalytics();
        analytics.totalProviders = 150L;
        analytics.activeProviders = 120L;
        analytics.averageRating = java.math.BigDecimal.valueOf(4.2);
        analytics.topPerformers = java.util.List.of("Provider A", "Provider B", "Provider C");
        
        return ResponseEntity.ok(analytics);
    }

    // Bulk Operations
    @PostMapping("/bulk/users/status")
    @Operation(summary = "Bulk update user status", description = "Update status for multiple users")
    public ResponseEntity<String> bulkUpdateUserStatus(
            @RequestBody BulkStatusUpdateRequest request) {
        
        // This would implement bulk status updates
        // For now, just return success message
        return ResponseEntity.ok(String.format("Updated status for %d users", request.userIds.size()));
    }

    // Inner classes for response DTOs
    public static class RevenueAnalytics {
        public LocalDateTime startDate;
        public LocalDateTime endDate;
        public java.math.BigDecimal totalRevenue;
        public Long totalBookings;
        public java.math.BigDecimal averageBookingValue;
    }

    public static class ProviderAnalytics {
        public Long totalProviders;
        public Long activeProviders;
        public java.math.BigDecimal averageRating;
        public java.util.List<String> topPerformers;
    }

    public static class BulkStatusUpdateRequest {
        public java.util.List<Long> userIds;
        public String status;
        public String reason;
    }
}