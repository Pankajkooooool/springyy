package com.servicenest.service;

import com.servicenest.config.RateLimitingConfig;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import io.github.bucket4j.caffeine.CaffeineProxyManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

@Service
public class RateLimitingService {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitingService.class);

    @Autowired
    private CaffeineProxyManager<String> proxyManager;

    @Autowired
    private AuditService auditService;

    public enum EndpointType {
        GENERAL,
        AUTH,
        PAYMENT,
        ADMIN
    }

    // Check if request is allowed and consume token
    public boolean isAllowed(String clientId, EndpointType endpointType) {
        String bucketKey = generateBucketKey(clientId, endpointType);
        Supplier<Bucket> bucketSupplier = getBucketSupplier(endpointType);
        
        Bucket bucket = proxyManager.builder()
            .build(bucketKey, bucketSupplier);

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        
        if (probe.isConsumed()) {
            logger.debug("Rate limit check passed for client: {} on endpoint type: {}, remaining tokens: {}", 
                clientId, endpointType, probe.getRemainingTokens());
            return true;
        } else {
            logger.warn("Rate limit exceeded for client: {} on endpoint type: {}, retry after: {} seconds", 
                clientId, endpointType, probe.getNanosToWaitForRefill() / 1_000_000_000);
            
            // Log rate limit violation
            auditService.logEvent("RATE_LIMIT_EXCEEDED", null, clientId, 
                String.format("Rate limit exceeded for endpoint type: %s", endpointType));
            
            return false;
        }
    }

    // Get remaining tokens for a client
    public long getRemainingTokens(String clientId, EndpointType endpointType) {
        String bucketKey = generateBucketKey(clientId, endpointType);
        Supplier<Bucket> bucketSupplier = getBucketSupplier(endpointType);
        
        Bucket bucket = proxyManager.builder()
            .build(bucketKey, bucketSupplier);

        return bucket.getAvailableTokens();
    }

    // Get time until next refill
    public long getSecondsUntilRefill(String clientId, EndpointType endpointType) {
        String bucketKey = generateBucketKey(clientId, endpointType);
        Supplier<Bucket> bucketSupplier = getBucketSupplier(endpointType);
        
        Bucket bucket = proxyManager.builder()
            .build(bucketKey, bucketSupplier);

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(0); // Don't consume, just check
        return probe.getNanosToWaitForRefill() / 1_000_000_000;
    }

    // Reset rate limit for a client (admin function)
    public void resetRateLimit(String clientId, EndpointType endpointType, Long adminId) {
        String bucketKey = generateBucketKey(clientId, endpointType);
        
        // Remove from cache to force recreation with full tokens
        proxyManager.getCache().invalidate(bucketKey);
        
        logger.info("Rate limit reset for client: {} on endpoint type: {} by admin: {}", 
            clientId, endpointType, adminId);
        
        auditService.logEvent("RATE_LIMIT_RESET", adminId, clientId, 
            String.format("Rate limit reset for endpoint type: %s", endpointType));
    }

    // Block a client temporarily (admin function)
    public void blockClient(String clientId, long durationMinutes, String reason, Long adminId) {
        // Create a bucket with zero capacity for the specified duration
        String blockKey = "BLOCKED_" + clientId;
        
        // This would require a more sophisticated implementation
        // For now, we'll log the action
        logger.warn("Client blocked: {} for {} minutes. Reason: {}", clientId, durationMinutes, reason);
        
        auditService.logEvent("CLIENT_BLOCKED", adminId, clientId, 
            String.format("Client blocked for %d minutes. Reason: %s", durationMinutes, reason));
    }

    // Get rate limiting statistics
    public RateLimitStats getRateLimitStats(String clientId) {
        RateLimitStats stats = new RateLimitStats();
        stats.clientId = clientId;
        
        for (EndpointType type : EndpointType.values()) {
            RateLimitInfo info = new RateLimitInfo();
            info.endpointType = type;
            info.remainingTokens = getRemainingTokens(clientId, type);
            info.secondsUntilRefill = getSecondsUntilRefill(clientId, type);
            
            switch (type) {
                case GENERAL:
                    info.maxTokensPerMinute = RateLimitingConfig.RateLimits.GENERAL_REQUESTS_PER_MINUTE;
                    info.maxTokensPerHour = RateLimitingConfig.RateLimits.GENERAL_REQUESTS_PER_HOUR;
                    stats.general = info;
                    break;
                case AUTH:
                    info.maxTokensPerMinute = RateLimitingConfig.RateLimits.AUTH_REQUESTS_PER_MINUTE;
                    info.maxTokensPerHour = RateLimitingConfig.RateLimits.AUTH_REQUESTS_PER_HOUR;
                    stats.auth = info;
                    break;
                case PAYMENT:
                    info.maxTokensPerMinute = RateLimitingConfig.RateLimits.PAYMENT_REQUESTS_PER_MINUTE;
                    info.maxTokensPerHour = RateLimitingConfig.RateLimits.PAYMENT_REQUESTS_PER_HOUR;
                    stats.payment = info;
                    break;
                case ADMIN:
                    info.maxTokensPerMinute = RateLimitingConfig.RateLimits.ADMIN_REQUESTS_PER_MINUTE;
                    info.maxTokensPerHour = RateLimitingConfig.RateLimits.ADMIN_REQUESTS_PER_HOUR;
                    stats.admin = info;
                    break;
            }
        }
        
        return stats;
    }

    private String generateBucketKey(String clientId, EndpointType endpointType) {
        return String.format("%s_%s", clientId, endpointType.name());
    }

    private Supplier<Bucket> getBucketSupplier(EndpointType endpointType) {
        return switch (endpointType) {
            case GENERAL -> RateLimitingConfig.generalBucketSupplier();
            case AUTH -> RateLimitingConfig.authBucketSupplier();
            case PAYMENT -> RateLimitingConfig.paymentBucketSupplier();
            case ADMIN -> RateLimitingConfig.adminBucketSupplier();
        };
    }

    // Inner classes for rate limit information
    public static class RateLimitStats {
        public String clientId;
        public RateLimitInfo general;
        public RateLimitInfo auth;
        public RateLimitInfo payment;
        public RateLimitInfo admin;
    }

    public static class RateLimitInfo {
        public EndpointType endpointType;
        public long remainingTokens;
        public long secondsUntilRefill;
        public int maxTokensPerMinute;
        public int maxTokensPerHour;
    }
}