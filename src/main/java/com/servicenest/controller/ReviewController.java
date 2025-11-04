package com.servicenest.controller;

import com.servicenest.dto.review.ReviewRequest;
import com.servicenest.dto.review.ReviewResponse;
import com.servicenest.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Review Management", description = "Review and rating management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    // Review Creation and Management
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Create review", description = "Create a review for a completed booking (Customer only)")
    public ResponseEntity<ReviewResponse> createReview(@Valid @RequestBody ReviewRequest request) {
        // TODO: Extract customer ID from JWT token
        Long customerId = 1L; // Placeholder
        ReviewResponse response = reviewService.createReview(customerId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{reviewId}")
    @Operation(summary = "Get review by ID", description = "Get review details by ID")
    public ResponseEntity<ReviewResponse> getReviewById(@PathVariable Long reviewId) {
        ReviewResponse response = reviewService.getReviewById(reviewId);
        return ResponseEntity.ok(response);
    }

    // Review Retrieval by Different Criteria
    @GetMapping("/provider/{providerId}")
    @Operation(summary = "Get provider reviews", description = "Get all reviews for a service provider")
    public ResponseEntity<Page<ReviewResponse>> getProviderReviews(
            @PathVariable Long providerId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ReviewResponse> reviews = reviewService.getProviderReviews(providerId, pageable);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/customer")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get my reviews", description = "Get current customer's reviews")
    public ResponseEntity<Page<ReviewResponse>> getMyReviews(
            @PageableDefault(size = 20) Pageable pageable) {
        // TODO: Extract customer ID from JWT token
        Long customerId = 1L; // Placeholder
        Page<ReviewResponse> reviews = reviewService.getCustomerReviews(customerId, pageable);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/rating/{rating}")
    @Operation(summary = "Get reviews by rating", description = "Get reviews filtered by rating")
    public ResponseEntity<Page<ReviewResponse>> getReviewsByRating(
            @PathVariable Integer rating,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ReviewResponse> reviews = reviewService.getReviewsByRating(rating, pageable);
        return ResponseEntity.ok(reviews);
    }

    // Provider Response to Reviews
    @PostMapping("/{reviewId}/respond")
    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Respond to review", description = "Service provider response to a review")
    public ResponseEntity<ReviewResponse> respondToReview(
            @PathVariable Long reviewId,
            @RequestParam String response) {
        // TODO: Extract provider ID from JWT token
        Long providerId = 1L; // Placeholder
        ReviewResponse reviewResponse = reviewService.respondToReview(reviewId, providerId, response);
        return ResponseEntity.ok(reviewResponse);
    }

    // Analytics and Statistics
    @GetMapping("/provider/{providerId}/average-rating")
    @Operation(summary = "Get provider average rating", description = "Get average rating for a service provider")
    public ResponseEntity<BigDecimal> getProviderAverageRating(@PathVariable Long providerId) {
        BigDecimal averageRating = reviewService.getProviderAverageRating(providerId);
        return ResponseEntity.ok(averageRating);
    }

    @GetMapping("/provider/{providerId}/count")
    @Operation(summary = "Get provider review count", description = "Get total review count for a service provider")
    public ResponseEntity<Long> getProviderReviewCount(@PathVariable Long providerId) {
        long reviewCount = reviewService.getProviderReviewCount(providerId);
        return ResponseEntity.ok(reviewCount);
    }

    @GetMapping("/provider/{providerId}/recommendations")
    @Operation(summary = "Get provider recommendation count", description = "Get recommendation count for a service provider")
    public ResponseEntity<Long> getProviderRecommendationCount(@PathVariable Long providerId) {
        long recommendationCount = reviewService.getProviderRecommendationCount(providerId);
        return ResponseEntity.ok(recommendationCount);
    }

    @GetMapping("/provider/{providerId}/stats")
    @Operation(summary = "Get provider review statistics", description = "Get comprehensive review statistics for a provider")
    public ResponseEntity<ProviderReviewStats> getProviderReviewStats(@PathVariable Long providerId) {
        BigDecimal averageRating = reviewService.getProviderAverageRating(providerId);
        long reviewCount = reviewService.getProviderReviewCount(providerId);
        long recommendationCount = reviewService.getProviderRecommendationCount(providerId);

        ProviderReviewStats stats = new ProviderReviewStats(averageRating, reviewCount, recommendationCount);
        return ResponseEntity.ok(stats);
    }

    // Inner class for review statistics
    public static class ProviderReviewStats {
        private BigDecimal averageRating;
        private long totalReviews;
        private long totalRecommendations;
        private double recommendationPercentage;

        public ProviderReviewStats(BigDecimal averageRating, long totalReviews, long totalRecommendations) {
            this.averageRating = averageRating;
            this.totalReviews = totalReviews;
            this.totalRecommendations = totalRecommendations;
            this.recommendationPercentage = totalReviews > 0 ? 
                (double) totalRecommendations / totalReviews * 100 : 0.0;
        }

        // Getters
        public BigDecimal getAverageRating() { return averageRating; }
        public long getTotalReviews() { return totalReviews; }
        public long getTotalRecommendations() { return totalRecommendations; }
        public double getRecommendationPercentage() { return recommendationPercentage; }
    }
}