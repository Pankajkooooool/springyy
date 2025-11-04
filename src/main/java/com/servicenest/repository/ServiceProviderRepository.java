package com.servicenest.repository;

import com.servicenest.model.ServiceProvider;
import com.servicenest.model.enums.ProviderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Long> {
    
    Optional<ServiceProvider> findByUserId(Long userId);
    
    Page<ServiceProvider> findByProviderStatus(ProviderStatus status, Pageable pageable);
    
    @Query("SELECT sp FROM ServiceProvider sp WHERE sp.providerStatus = 'APPROVED'")
    Page<ServiceProvider> findApprovedProviders(Pageable pageable);
    
    @Query("SELECT sp FROM ServiceProvider sp WHERE sp.name LIKE %:name% AND sp.providerStatus = 'APPROVED'")
    Page<ServiceProvider> findByNameContainingIgnoreCaseAndApproved(@Param("name") String name, Pageable pageable);
    
    @Query("SELECT sp FROM ServiceProvider sp WHERE sp.rating >= :minRating AND sp.providerStatus = 'APPROVED'")
    Page<ServiceProvider> findByRatingGreaterThanEqualAndApproved(@Param("minRating") BigDecimal minRating, Pageable pageable);
    
    @Query("SELECT sp FROM ServiceProvider sp JOIN sp.services sps JOIN sps.service s WHERE s.serviceId = :serviceId AND sp.providerStatus = 'APPROVED' AND sps.isAvailable = true")
    Page<ServiceProvider> findByServiceIdAndApprovedAndAvailable(@Param("serviceId") Long serviceId, Pageable pageable);
    
    @Query("SELECT sp FROM ServiceProvider sp JOIN sp.services sps JOIN sps.service s JOIN s.category sc WHERE sc.serviceCategoryId = :categoryId AND sp.providerStatus = 'APPROVED' AND sps.isAvailable = true")
    Page<ServiceProvider> findByCategoryIdAndApprovedAndAvailable(@Param("categoryId") Long categoryId, Pageable pageable);
    
    @Query("SELECT COUNT(sp) FROM ServiceProvider sp WHERE sp.providerStatus = :status")
    long countByProviderStatus(@Param("status") ProviderStatus status);
    
    @Query("SELECT sp FROM ServiceProvider sp WHERE sp.serviceArea LIKE %:area% AND sp.providerStatus = 'APPROVED'")
    Page<ServiceProvider> findByServiceAreaContainingIgnoreCaseAndApproved(@Param("area") String area, Pageable pageable);
}