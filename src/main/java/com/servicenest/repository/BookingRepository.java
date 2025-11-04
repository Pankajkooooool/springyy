package com.servicenest.repository;

import com.servicenest.model.Booking;
import com.servicenest.model.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    Page<Booking> findByCustomerId(Long customerId, Pageable pageable);
    
    Page<Booking> findByServiceProviderServiceServiceProviderUserId(Long serviceProviderId, Pageable pageable);
    
    Page<Booking> findByStatus(BookingStatus status, Pageable pageable);
    
    Page<Booking> findByCustomerIdAndStatus(Long customerId, BookingStatus status, Pageable pageable);
    
    Page<Booking> findByServiceProviderServiceServiceProviderUserIdAndStatus(Long serviceProviderId, BookingStatus status, Pageable pageable);
    
    @Query("SELECT b FROM Booking b WHERE b.bookingDateTime BETWEEN :startDate AND :endDate")
    Page<Booking> findByBookingDateTimeBetween(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate, 
        Pageable pageable
    );
    
    @Query("SELECT b FROM Booking b WHERE b.serviceProviderService.serviceProvider.userId = :providerId AND b.bookingDateTime BETWEEN :startDate AND :endDate AND b.status NOT IN ('CANCELLED', 'REJECTED')")
    List<Booking> findProviderBookingsInDateRange(
        @Param("providerId") Long providerId,
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = :status")
    long countByStatus(@Param("status") BookingStatus status);
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.customer.id = :customerId")
    long countByCustomerId(@Param("customerId") Long customerId);
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.serviceProviderService.serviceProvider.userId = :providerId")
    long countByServiceProviderId(@Param("providerId") Long providerId);
    
    @Query("SELECT b FROM Booking b WHERE b.bookingDateTime < :cutoffTime AND b.status = 'PENDING'")
    List<Booking> findExpiredPendingBookings(@Param("cutoffTime") LocalDateTime cutoffTime);
}