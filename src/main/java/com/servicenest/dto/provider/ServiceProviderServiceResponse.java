package com.servicenest.dto.provider;

import com.servicenest.dto.service.ServiceResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ServiceProviderServiceResponse {
    
    private Long id;
    private ServiceResponse service;
    private BigDecimal pricing;
    private String pricingUnit;
    private Boolean isAvailable;
    private String availabilitySchedule;
    private Integer minDurationMinutes;
    private Integer maxDurationMinutes;
    private String description;
    private Integer advanceBookingHours;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public ServiceProviderServiceResponse() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ServiceResponse getService() { return service; }
    public void setService(ServiceResponse service) { this.service = service; }

    public BigDecimal getPricing() { return pricing; }
    public void setPricing(BigDecimal pricing) { this.pricing = pricing; }

    public String getPricingUnit() { return pricingUnit; }
    public void setPricingUnit(String pricingUnit) { this.pricingUnit = pricingUnit; }

    public Boolean getIsAvailable() { return isAvailable; }
    public void setIsAvailable(Boolean isAvailable) { this.isAvailable = isAvailable; }

    public String getAvailabilitySchedule() { return availabilitySchedule; }
    public void setAvailabilitySchedule(String availabilitySchedule) { this.availabilitySchedule = availabilitySchedule; }

    public Integer getMinDurationMinutes() { return minDurationMinutes; }
    public void setMinDurationMinutes(Integer minDurationMinutes) { this.minDurationMinutes = minDurationMinutes; }

    public Integer getMaxDurationMinutes() { return maxDurationMinutes; }
    public void setMaxDurationMinutes(Integer maxDurationMinutes) { this.maxDurationMinutes = maxDurationMinutes; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getAdvanceBookingHours() { return advanceBookingHours; }
    public void setAdvanceBookingHours(Integer advanceBookingHours) { this.advanceBookingHours = advanceBookingHours; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}