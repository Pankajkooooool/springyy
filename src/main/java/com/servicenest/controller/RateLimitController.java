package com.servicenest.controller;

import com.servicenest.service.RateLimitingService;
import com.servicenest.util.ClientIdentificationUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rate-limit")
@Tag(name = "Rate Limiting", description = "Rate limiting management and monitoring")
@SecurityRequirement(name = "Bearer Authentication")
public class RateLimitController {

    @Autowired
    private RateLimitingService rateLimitingService;

    @GetMapping("/status")
    @Operation(summary = "Get rate limit status", description = "Get current rate limit status for the client")
    public ResponseEntity<RateLimitingService.RateLimitStats> getRateLimitStatus(HttpServletRequest request) {
        String clientId = ClientIdentificationUtils.getClientIdentifier(request);
        RateLimitingService.RateLimitStats stats = rateLimitingService.getRateLimitStats(clientId);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/status/{clientId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get rate limit status for client", description = "Get rate limit status for specific client (Admin only)")
    public ResponseEntity<RateLimitingService.RateLimitStats> getRateLimitStatusForClient(@PathVariable String clientId) {
        RateLimitingService.RateLimitStats stats = rateLimitingService.getRateLimitStats(clientId);
        return ResponseEntity.ok(stats);
    }

    @PostMapping("/reset/{clientId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Reset rate limit", description = "Reset rate limit for a specific client (Admin only)")
    public ResponseEntity<String> resetRateLimit(
            @PathVariable String clientId,
            @RequestParam RateLimitingService.EndpointType endpointType) {
        
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        
        rateLimitingService.resetRateLimit(clientId, endpointType, adminId);
        return ResponseEntity.ok(String.format("Rate limit reset for client: %s, endpoint type: %s", 
            clientId, endpointType));
    }

    @PostMapping("/block/{clientId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Block client", description = "Temporarily block a client from making requests (Admin only)")
    public ResponseEntity<String> blockClient(
            @PathVariable String clientId,
            @RequestParam long durationMinutes,
            @RequestParam String reason) {
        
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        
        rateLimitingService.blockClient(clientId, durationMinutes, reason, adminId);
        return ResponseEntity.ok(String.format("Client %s blocked for %d minutes. Reason: %s", 
            clientId, durationMinutes, reason));
    }

    @GetMapping("/config")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get rate limit configuration", description = "Get current rate limiting configuration (Admin only)")
    public ResponseEntity<RateLimitConfig> getRateLimitConfig() {
        RateLimitConfig config = new RateLimitConfig();
        
        // General API limits
        config.generalLimits = new EndpointLimits();
        config.generalLimits.requestsPerMinute = com.servicenest.config.RateLimitingConfig.RateLimits.GENERAL_REQUESTS_PER_MINUTE;
        config.generalLimits.requestsPerHour = com.servicenest.config.RateLimitingConfig.RateLimits.GENERAL_REQUESTS_PER_HOUR;
        
        // Auth limits
        config.authLimits = new EndpointLimits();
        config.authLimits.requestsPerMinute = com.servicenest.config.RateLimitingConfig.RateLimits.AUTH_REQUESTS_PER_MINUTE;
        config.authLimits.requestsPerHour = com.servicenest.config.RateLimitingConfig.RateLimits.AUTH_REQUESTS_PER_HOUR;
        
        // Payment limits
        config.paymentLimits = new EndpointLimits();
        config.paymentLimits.requestsPerMinute = com.servicenest.config.RateLimitingConfig.RateLimits.PAYMENT_REQUESTS_PER_MINUTE;
        config.paymentLimits.requestsPerHour = com.servicenest.config.RateLimitingConfig.RateLimits.PAYMENT_REQUESTS_PER_HOUR;
        
        // Admin limits
        config.adminLimits = new EndpointLimits();
        config.adminLimits.requestsPerMinute = com.servicenest.config.RateLimitingConfig.RateLimits.ADMIN_REQUESTS_PER_MINUTE;
        config.adminLimits.requestsPerHour = com.servicenest.config.RateLimitingConfig.RateLimits.ADMIN_REQUESTS_PER_HOUR;
        
        return ResponseEntity.ok(config);
    }

    @GetMapping("/violations")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get rate limit violations", description = "Get recent rate limit violations (Admin only)")
    public ResponseEntity<java.util.List<RateLimitViolation>> getRateLimitViolations(
            @RequestParam(defaultValue = "24") int hours) {
        
        // This would query actual violation data from audit logs
        // For now, return placeholder data
        java.util.List<RateLimitViolation> violations = java.util.List.of(
            new RateLimitViolation("IP_192.168.1.100", "AUTH", java.time.LocalDateTime.now().minusHours(2), 15),
            new RateLimitViolation("USER_customer@example.com", "PAYMENT", java.time.LocalDateTime.now().minusHours(1), 8),
            new RateLimitViolation("IP_10.0.0.50", "GENERAL", java.time.LocalDateTime.now().minusMinutes(30), 120)
        );
        
        return ResponseEntity.ok(violations);
    }

    @GetMapping("/metrics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get rate limiting metrics", description = "Get rate limiting system metrics (Admin only)")
    public ResponseEntity<RateLimitMetrics> getRateLimitMetrics() {
        RateLimitMetrics metrics = new RateLimitMetrics();
        
        // These would be calculated from actual data
        metrics.totalRequests = 50000L;
        metrics.blockedRequests = 150L;
        metrics.blockRate = 0.3; // 0.3%
        metrics.topViolators = java.util.List.of(
            "IP_192.168.1.100",
            "USER_spammer@example.com",
            "IP_10.0.0.25"
        );
        metrics.violationsByEndpoint = java.util.Map.of(
            "AUTH", 45L,
            "PAYMENT", 30L,
            "GENERAL", 75L
        );
        
        return ResponseEntity.ok(metrics);
    }

    // Inner classes for DTOs
    public static class RateLimitConfig {
        public EndpointLimits generalLimits;
        public EndpointLimits authLimits;
        public EndpointLimits paymentLimits;
        public EndpointLimits adminLimits;
    }

    public static class EndpointLimits {
        public int requestsPerMinute;
        public int requestsPerHour;
    }

    public static class RateLimitViolation {
        public String clientId;
        public String endpointType;
        public java.time.LocalDateTime timestamp;
        public int attemptedRequests;

        public RateLimitViolation(String clientId, String endpointType, java.time.LocalDateTime timestamp, int attemptedRequests) {
            this.clientId = clientId;
            this.endpointType = endpointType;
            this.timestamp = timestamp;
            this.attemptedRequests = attemptedRequests;
        }
    }

    public static class RateLimitMetrics {
        public long totalRequests;
        public long blockedRequests;
        public double blockRate;
        public java.util.List<String> topViolators;
        public java.util.Map<String, Long> violationsByEndpoint;
    }
}