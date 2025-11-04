package com.servicenest.service;

import com.servicenest.dto.review.ReviewRequest;
import com.servicenest.dto.review.ReviewResponse;
import com.servicenest.dto.user.UserResponse;
import com.servicenest.exception.ResourceNotFoundException;
import com.servicenest.model.*;
import com.servicenest.model.enums.BookingStatus;
import com.servicenest.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@Transactional
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private NotificationService notificationService;

    // Review Creation and Management
    public ReviewResponse createReview(Long customerId, ReviewRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + request.getBookingId()));

        // Validate customer owns the booking
        if (!booking.getCustomer().getId().equals(customerId)) {
            throw new RuntimeException("Customer can only review their own bookings");
        }

        // Check if booking is completed
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new RuntimeException("Reviews can only be submitted for completed bookings");
        }

        // Check if review already exists
        if (reviewRepository.existsByBookingId(request.getBookingId())) {
            throw new RuntimeException("Review already exists for this booking");
        }

        // Create review
        Review review = new Review(booking, booking.getCustomer(), 
                booking.getServiceProviderService().getServiceProvider(), 
                request.getRating(), request.getComment());
        
        review.setServiceQualityRating(request.getServiceQualityRating());
        review.setPunctualityRating(request.getPunctualityRating());
        review.setProfessionalismRating(request.getProfessionalismRating());
        review.setWouldRecommend(request.getWouldRecommend());
        review.setIsAnonymous(request.getIsAnonymous());

        review = reviewRepository.save(review);

        // Update provider statistics
        updateProviderRating(booking.getServiceProviderService().getServiceProvider().getUserId());

        // Log audit event
        auditService.logEvent("REVIEW_CREATED", customerId, review.getId().toString(),
                String.format("Review created for booking %d, rating: %d", booking.getId(), request.getRating()));

        // Send notification to provider
        notificationService.sendNewReviewNotification(
                booking.getServiceProviderService().getServiceProvider().getUser(), review);

        return convertToReviewResponse(review);
    }

    @Transactional(readOnly = true)
    public ReviewResponse getReviewById(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + reviewId));
        return convertToReviewResponse(review);
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> getProviderReviews(Long providerId, Pageable pageable) {
        return reviewRepository.findByServiceProviderUserId(providerId, pageable)
                .map(this::convertToReviewResponse);
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> getCustomerReviews(Long customerId, Pageable pageable) {
        return reviewRepository.findByCustomerId(customerId, pageable)
                .map(this::convertToReviewResponse);
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> getReviewsByRating(Integer rating, Pageable pageable) {
        return reviewRepository.findByRating(rating, pageable)
                .map(this::convertToReviewResponse);
    }

    // Provider Response to Reviews
    public ReviewResponse respondToReview(Long reviewId, Long providerId, String response) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + reviewId));

        // Validate provider owns the review
        if (!review.getServiceProvider().getUserId().equals(providerId)) {
            throw new RuntimeException("Provider can only respond to their own reviews");
        }

        if (review.getProviderResponse() != null) {
            throw new RuntimeException("Provider has already responded to this review");
        }

        review.setProviderResponse(response);
        review.setProviderRespondedAt(LocalDateTime.now());
        review = reviewRepository.save(review);

        auditService.logEvent("REVIEW_RESPONSE_ADDED", providerId, review.getId().toString(),
                "Provider responded to review");

        // Send notification to customer
        notificationService.sendReviewResponseNotification(review.getCustomer(), review);

        return convertToReviewResponse(review);
    }

    // Analytics and Statistics
    @Transactional(readOnly = true)
    public BigDecimal getProviderAverageRating(Long providerId) {
        BigDecimal avgRating = reviewRepository.getAverageRatingByProvider(providerId);
        return avgRating != null ? avgRating.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public long getProviderReviewCount(Long providerId) {
        return reviewRepository.countByServiceProviderId(providerId);
    }

    @Transactional(readOnly = true)
    public long getProviderRecommendationCount(Long providerId) {
        return reviewRepository.countRecommendationsByProvider(providerId);
    }

    // Update provider rating statistics
    private void updateProviderRating(Long providerId) {
        ServiceProvider serviceProvider = serviceProviderRepository.findByUserId(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Service provider not found"));

        BigDecimal averageRating = getProviderAverageRating(providerId);
        long reviewCount = getProviderReviewCount(providerId);

        serviceProvider.setRating(averageRating);
        serviceProvider.setTotalReviews((int) reviewCount);
        serviceProviderRepository.save(serviceProvider);
    }

    // Helper methods
    private ReviewResponse convertToReviewResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setBookingId(review.getBooking().getId());
        response.setServiceProviderId(review.getServiceProvider().getUserId());
        response.setServiceProviderName(review.getServiceProvider().getName());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setServiceQualityRating(review.getServiceQualityRating());
        response.setPunctualityRating(review.getPunctualityRating());
        response.setProfessionalismRating(review.getProfessionalismRating());
        response.setWouldRecommend(review.getWouldRecommend());
        response.setIsAnonymous(review.getIsAnonymous());
        response.setProviderResponse(review.getProviderResponse());
        response.setProviderRespondedAt(review.getProviderRespondedAt());
        response.setCreatedAt(review.getCreatedAt());
        response.setUpdatedAt(review.getUpdatedAt());

        // Set service name
        if (review.getBooking().getServiceProviderService() != null && 
            review.getBooking().getServiceProviderService().getService() != null) {
            response.setServiceName(review.getBooking().getServiceProviderService().getService().getName());
        }

        // Set customer info (only if not anonymous)
        if (!review.getIsAnonymous() && review.getCustomer() != null) {
            User customer = review.getCustomer();
            UserResponse customerResponse = new UserResponse(
                    customer.getId(), customer.getName(), customer.getEmail(), customer.getPhone(),
                    customer.getAddress(), customer.getRole(), customer.getStatus(),
                    customer.getCreatedAt(), customer.getUpdatedAt()
            );
            response.setCustomer(customerResponse);
        }

        return response;
    }
}