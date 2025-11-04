package com.servicenest.dto.service;

import java.time.LocalDateTime;

public class ServiceResponse {
    
    private Long serviceId;
    private String name;
    private String description;
    private ServiceCategoryResponse category;
    private Boolean isActive;
    private Long providerCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public ServiceResponse() {}

    public ServiceResponse(Long serviceId, String name, String description, ServiceCategoryResponse category,
                          Boolean isActive, Long providerCount, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.serviceId = serviceId;
        this.name = name;
        this.description = description;
        this.category = category;
        this.isActive = isActive;
        this.providerCount = providerCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ServiceCategoryResponse getCategory() { return category; }
    public void setCategory(ServiceCategoryResponse category) { this.category = category; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Long getProviderCount() { return providerCount; }
    public void setProviderCount(Long providerCount) { this.providerCount = providerCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}