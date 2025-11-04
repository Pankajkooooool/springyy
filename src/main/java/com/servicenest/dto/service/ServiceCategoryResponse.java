package com.servicenest.dto.service;

import java.time.LocalDateTime;

public class ServiceCategoryResponse {
    
    private Long serviceCategoryId;
    private String name;
    private String description;
    private Boolean isActive;
    private Long serviceCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public ServiceCategoryResponse() {}

    public ServiceCategoryResponse(Long serviceCategoryId, String name, String description, 
                                 Boolean isActive, Long serviceCount, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.serviceCategoryId = serviceCategoryId;
        this.name = name;
        this.description = description;
        this.isActive = isActive;
        this.serviceCount = serviceCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public Long getServiceCategoryId() { return serviceCategoryId; }
    public void setServiceCategoryId(Long serviceCategoryId) { this.serviceCategoryId = serviceCategoryId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Long getServiceCount() { return serviceCount; }
    public void setServiceCount(Long serviceCount) { this.serviceCount = serviceCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}