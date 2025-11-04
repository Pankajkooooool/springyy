package com.servicenest.controller;

import com.servicenest.dto.user.UserResponse;
import com.servicenest.model.enums.UserRole;
import com.servicenest.model.enums.UserStatus;
import com.servicenest.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "User management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all users", description = "Get paginated list of all users (Admin only)")
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<UserResponse> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get users by role", description = "Get paginated list of users by role (Admin only)")
    public ResponseEntity<Page<UserResponse>> getUsersByRole(
            @PathVariable UserRole role,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<UserResponse> users = userService.getUsersByRole(role, pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.userId")
    @Operation(summary = "Get user by ID", description = "Get user details by ID")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update user status", description = "Update user status (Admin only)")
    public ResponseEntity<String> updateUserStatus(
            @PathVariable Long id,
            @RequestParam UserStatus status,
            Authentication authentication) {
        
        // Extract admin ID from authentication (this would need proper implementation)
        Long adminId = 1L; // Placeholder - should extract from JWT
        
        userService.updateUserStatus(id, status, adminId);
        return ResponseEntity.ok("User status updated successfully");
    }

    @GetMapping("/stats/count")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get user count by role", description = "Get user statistics by role (Admin only)")
    public ResponseEntity<UserStats> getUserStats() {
        long customerCount = userService.getUserCountByRole(UserRole.CUSTOMER);
        long providerCount = userService.getUserCountByRole(UserRole.SERVICE_PROVIDER);
        long adminCount = userService.getUserCountByRole(UserRole.ADMIN);
        
        UserStats stats = new UserStats(customerCount, providerCount, adminCount);
        return ResponseEntity.ok(stats);
    }

    public static class UserStats {
        private long customerCount;
        private long providerCount;
        private long adminCount;

        public UserStats(long customerCount, long providerCount, long adminCount) {
            this.customerCount = customerCount;
            this.providerCount = providerCount;
            this.adminCount = adminCount;
        }

        // Getters
        public long getCustomerCount() { return customerCount; }
        public long getProviderCount() { return providerCount; }
        public long getAdminCount() { return adminCount; }
        public long getTotalCount() { return customerCount + providerCount + adminCount; }
    }
}