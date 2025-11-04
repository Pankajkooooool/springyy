package com.servicenest.repository;

import com.servicenest.model.ServiceCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, Long> {
    
    Optional<ServiceCategory> findByName(String name);
    
    boolean existsByName(String name);
    
    List<ServiceCategory> findByIsActiveTrue();
    
    Page<ServiceCategory> findByIsActiveTrue(Pageable pageable);
    
    @Query("SELECT sc FROM ServiceCategory sc WHERE sc.name LIKE %:name% AND sc.isActive = true")
    Page<ServiceCategory> findByNameContainingIgnoreCaseAndIsActiveTrue(String name, Pageable pageable);
    
    @Query("SELECT COUNT(sc) FROM ServiceCategory sc WHERE sc.isActive = true")
    long countActiveCategories();
}