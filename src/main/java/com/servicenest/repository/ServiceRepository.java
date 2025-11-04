package com.servicenest.repository;

import com.servicenest.model.Service;
import com.servicenest.model.ServiceCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {
    
    List<Service> findByCategoryAndIsActiveTrue(ServiceCategory category);
    
    Page<Service> findByCategoryAndIsActiveTrue(ServiceCategory category, Pageable pageable);
    
    Page<Service> findByIsActiveTrue(Pageable pageable);
    
    @Query("SELECT s FROM Service s WHERE s.name LIKE %:name% AND s.isActive = true")
    Page<Service> findByNameContainingIgnoreCaseAndIsActiveTrue(@Param("name") String name, Pageable pageable);
    
    @Query("SELECT s FROM Service s WHERE s.category.serviceCategoryId = :categoryId AND s.isActive = true")
    Page<Service> findByCategoryIdAndIsActiveTrue(@Param("categoryId") Long categoryId, Pageable pageable);
    
    @Query("SELECT COUNT(s) FROM Service s WHERE s.category = :category AND s.isActive = true")
    long countByCategoryAndIsActiveTrue(@Param("category") ServiceCategory category);
    
    boolean existsByNameAndCategory(String name, ServiceCategory category);
}