package com.servicenest.repository;

import com.servicenest.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    Optional<Review> findByBookingId(Long bookingId);
    
    Page<Review> findByServiceProviderUserId(Long serviceProviderId, Pageable pageable);
    
    Page<Review> findByCustomerId(Long customerId, Pageable pageable);
    
    @Query("SELECT r FROM Review r WHERE r.serviceProvider.userId = :providerId AND r.rating >= :minRating")
    Page<Review> findByServiceProviderUserIdAndRatingGreaterThanEqual(
        @Param("providerId") Long providerId, 
        @Param("minRating") Integer minRating, 
        Pageable pageable
    );
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.serviceProvider.userId = :providerId")
    BigDecimal getAverageRatingByProvider(@Param("providerId") Long providerId);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.serviceProvider.userId = :providerId")
    long countByServiceProviderId(@Param("providerId") Long providerId);
    
    @Query("SELECT r FROM Review r WHERE r.serviceProvider.userId = :providerId ORDER BY r.createdAt DESC")
    List<Review> findRecentReviewsByProvider(@Param("providerId") Long providerId, Pageable pageable);
    
    @Query("SELECT r FROM Review r WHERE r.createdAt BETWEEN :startDate AND :endDate")
    Page<Review> findByCreatedAtBetween(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate, 
        Pageable pageable
    );
    
    @Query("SELECT r FROM Review r WHERE r.rating = :rating")
    Page<Review> findByRating(@Param("rating") Integer rating, Pageable pageable);
    
    @Query("SELECT r FROM Review r WHERE r.wouldRecommend = true AND r.serviceProvider.userId = :providerId")
    long countRecommendationsByProvider(@Param("providerId") Long providerId);
    
    boolean existsByBookingId(Long bookingId);
}