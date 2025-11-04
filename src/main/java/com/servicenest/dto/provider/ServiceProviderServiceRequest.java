package com.servicenest.dto.provider;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ServiceProviderServiceRequest {
    
    @NotNull(message = "Service ID is required")
    private Long serviceId;

    @NotNull(message = "Pricing is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal pricing;

    @Size(max = 50, message = "Pricing unit must not exceed 50 characters")
    private String pricingUnit = "per service";

    private Boolean isAvailable = true;

    private String availabilitySchedule;

    @Min(value = 1, message = "Minimum duration must be at least 1 minute")
    private Integer minDurationMinutes;

    @Min(value = 1, message = "Maximum duration must be at least 1 minute")
    private Integer maxDurationMinutes;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @Min(value = 1, message = "Advance booking hours must be at least 1 hour")
    private Integer advanceBookingHours = 24;

    // Constructors
    public ServiceProviderServiceRequest() {}

    public ServiceProviderServiceRequest(Long serviceId, BigDecimal pricing) {
        this.serviceId = serviceId;
        this.pricing = pricing;
    }

    // Getters and Setters
    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }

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
}