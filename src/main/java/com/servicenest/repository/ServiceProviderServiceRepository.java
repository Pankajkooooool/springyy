package com.servicenest.repository;

import com.servicenest.model.ServiceProviderService;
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
public interface ServiceProviderServiceRepository extends JpaRepository<ServiceProviderService, Long> {
    
    List<ServiceProviderService> findByServiceProviderUserIdAndIsAvailableTrue(Long serviceProviderId);
    
    Page<ServiceProviderService> findByServiceProviderUserIdAndIsAvailableTrue(Long serviceProviderId, Pageable pageable);
    
    List<ServiceProviderService> findByServiceServiceIdAndIsAvailableTrue(Long serviceId);
    
    Page<ServiceProviderService> findByServiceServiceIdAndIsAvailableTrue(Long serviceId, Pageable pageable);
    
    Optional<ServiceProviderService> findByServiceProviderUserIdAndServiceServiceId(Long serviceProviderId, Long serviceId);
    
    @Query("SELECT sps FROM ServiceProviderService sps WHERE sps.service.category.serviceCategoryId = :categoryId AND sps.isAvailable = true AND sps.serviceProvider.providerStatus = 'APPROVED'")
    Page<ServiceProviderService> findByCategoryIdAndAvailableAndApproved(@Param("categoryId") Long categoryId, Pageable pageable);
    
    @Query("SELECT sps FROM ServiceProviderService sps WHERE sps.pricing BETWEEN :minPrice AND :maxPrice AND sps.isAvailable = true AND sps.serviceProvider.providerStatus = 'APPROVED'")
    Page<ServiceProviderService> findByPricingBetweenAndAvailableAndApproved(
        @Param("minPrice") BigDecimal minPrice, 
        @Param("maxPrice") BigDecimal maxPrice, 
        Pageable pageable
    );
    
    @Query("SELECT sps FROM ServiceProviderService sps WHERE sps.serviceProvider.serviceArea LIKE %:area% AND sps.isAvailable = true AND sps.serviceProvider.providerStatus = 'APPROVED'")
    Page<ServiceProviderService> findByServiceAreaContainingAndAvailableAndApproved(@Param("area") String area, Pageable pageable);
    
    @Query("SELECT COUNT(sps) FROM ServiceProviderService sps WHERE sps.serviceProvider.userId = :providerId")
    long countByServiceProviderId(@Param("providerId") Long providerId);
}