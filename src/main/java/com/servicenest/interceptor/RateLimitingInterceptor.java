package com.servicenest.interceptor;

import com.servicenest.service.RateLimitingService;
import com.servicenest.util.ClientIdentificationUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RateLimitingInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitingInterceptor.class);

    @Autowired
    private RateLimitingService rateLimitingService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        
        // Skip rate limiting for health checks and static resources
        String requestURI = request.getRequestURI();
        if (shouldSkipRateLimit(requestURI)) {
            return true;
        }

        // Identify client (IP address or user ID if authenticated)
        String clientId = ClientIdentificationUtils.getClientIdentifier(request);
        
        // Determine endpoint type based on request path
        RateLimitingService.EndpointType endpointType = determineEndpointType(requestURI);
        
        // Check rate limit
        if (!rateLimitingService.isAllowed(clientId, endpointType)) {
            // Rate limit exceeded
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            
            // Add rate limit headers
            addRateLimitHeaders(response, clientId, endpointType);
            
            // Return error response
            String errorResponse = String.format(
                "{\"error\":\"Rate limit exceeded\",\"message\":\"Too many requests for endpoint type: %s\",\"retryAfter\":%d}",
                endpointType.name(),
                rateLimitingService.getSecondsUntilRefill(clientId, endpointType)
            );
            
            response.getWriter().write(errorResponse);
            return false;
        }

        // Add rate limit headers to successful requests
        addRateLimitHeaders(response, clientId, endpointType);
        
        return true;
    }

    private boolean shouldSkipRateLimit(String requestURI) {
        return requestURI.startsWith("/actuator/") ||
               requestURI.startsWith("/swagger-ui/") ||
               requestURI.startsWith("/api-docs/") ||
               requestURI.equals("/swagger-ui.html") ||
               requestURI.startsWith("/static/") ||
               requestURI.startsWith("/css/") ||
               requestURI.startsWith("/js/") ||
               requestURI.startsWith("/images/");
    }

    private RateLimitingService.EndpointType determineEndpointType(String requestURI) {
        if (requestURI.startsWith("/api/auth/")) {
            return RateLimitingService.EndpointType.AUTH;
        } else if (requestURI.startsWith("/api/payments/")) {
            return RateLimitingService.EndpointType.PAYMENT;
        } else if (requestURI.startsWith("/api/admin/") || requestURI.startsWith("/api/audit/")) {
            return RateLimitingService.EndpointType.ADMIN;
        } else {
            return RateLimitingService.EndpointType.GENERAL;
        }
    }

    private void addRateLimitHeaders(HttpServletResponse response, String clientId, RateLimitingService.EndpointType endpointType) {
        try {
            long remainingTokens = rateLimitingService.getRemainingTokens(clientId, endpointType);
            long retryAfter = rateLimitingService.getSecondsUntilRefill(clientId, endpointType);
            
            response.setHeader("X-RateLimit-Remaining", String.valueOf(remainingTokens));
            response.setHeader("X-RateLimit-RetryAfter", String.valueOf(retryAfter));
            response.setHeader("X-RateLimit-Type", endpointType.name());
            
        } catch (Exception e) {
            logger.error("Error adding rate limit headers", e);
        }
    }
}