package com.servicenest.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import io.github.bucket4j.caffeine.CaffeineProxyManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.function.Supplier;

@Configuration
public class RateLimitingConfig {

    @Bean
    public CaffeineProxyManager<String> caffeineProxyManager() {
        return new CaffeineProxyManager<>(
            Caffeine.newBuilder()
                .maximumSize(10000)
                .expireAfterWrite(Duration.ofMinutes(10))
                .build()
        );
    }

    // Rate limiting configurations
    public static class RateLimits {
        
        // General API rate limits
        public static final int GENERAL_REQUESTS_PER_MINUTE = 100;
        public static final int GENERAL_REQUESTS_PER_HOUR = 1000;
        
        // Authentication rate limits (more restrictive)
        public static final int AUTH_REQUESTS_PER_MINUTE = 10;
        public static final int AUTH_REQUESTS_PER_HOUR = 50;
        
        // Payment rate limits (very restrictive)
        public static final int PAYMENT_REQUESTS_PER_MINUTE = 5;
        public static final int PAYMENT_REQUESTS_PER_HOUR = 20;
        
        // Admin rate limits (less restrictive for legitimate admin use)
        public static final int ADMIN_REQUESTS_PER_MINUTE = 200;
        public static final int ADMIN_REQUESTS_PER_HOUR = 2000;
    }

    // Bucket configurations for different endpoint types
    public static Supplier<Bucket> generalBucketSupplier() {
        return () -> Bucket.builder()
            .addLimit(Bandwidth.classic(RateLimits.GENERAL_REQUESTS_PER_MINUTE, Refill.intervally(RateLimits.GENERAL_REQUESTS_PER_MINUTE, Duration.ofMinutes(1))))
            .addLimit(Bandwidth.classic(RateLimits.GENERAL_REQUESTS_PER_HOUR, Refill.intervally(RateLimits.GENERAL_REQUESTS_PER_HOUR, Duration.ofHours(1))))
            .build();
    }

    public static Supplier<Bucket> authBucketSupplier() {
        return () -> Bucket.builder()
            .addLimit(Bandwidth.classic(RateLimits.AUTH_REQUESTS_PER_MINUTE, Refill.intervally(RateLimits.AUTH_REQUESTS_PER_MINUTE, Duration.ofMinutes(1))))
            .addLimit(Bandwidth.classic(RateLimits.AUTH_REQUESTS_PER_HOUR, Refill.intervally(RateLimits.AUTH_REQUESTS_PER_HOUR, Duration.ofHours(1))))
            .build();
    }

    public static Supplier<Bucket> paymentBucketSupplier() {
        return () -> Bucket.builder()
            .addLimit(Bandwidth.classic(RateLimits.PAYMENT_REQUESTS_PER_MINUTE, Refill.intervally(RateLimits.PAYMENT_REQUESTS_PER_MINUTE, Duration.ofMinutes(1))))
            .addLimit(Bandwidth.classic(RateLimits.PAYMENT_REQUESTS_PER_HOUR, Refill.intervally(RateLimits.PAYMENT_REQUESTS_PER_HOUR, Duration.ofHours(1))))
            .build();
    }

    public static Supplier<Bucket> adminBucketSupplier() {
        return () -> Bucket.builder()
            .addLimit(Bandwidth.classic(RateLimits.ADMIN_REQUESTS_PER_MINUTE, Refill.intervally(RateLimits.ADMIN_REQUESTS_PER_MINUTE, Duration.ofMinutes(1))))
            .addLimit(Bandwidth.classic(RateLimits.ADMIN_REQUESTS_PER_HOUR, Refill.intervally(RateLimits.ADMIN_REQUESTS_PER_HOUR, Duration.ofHours(1))))
            .build();
    }
}