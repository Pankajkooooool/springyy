package com.servicenest.dto.booking;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class BookingRequest {
    
    @NotNull(message = "Service provider service ID is required")
    private Long serviceProviderServiceId;

    @NotNull(message = "Booking date and time is required")
    @Future(message = "Booking date and time must be in the future")
    private LocalDateTime bookingDateTime;

    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Integer durationMinutes;

    @NotBlank(message = "Service address is required")
    @Size(max = 500, message = "Service address must not exceed 500 characters")
    private String serviceAddress;

    @Size(max = 1000, message = "Customer notes must not exceed 1000 characters")
    private String customerNotes;

    // Constructors
    public BookingRequest() {}

    public BookingRequest(Long serviceProviderServiceId, LocalDateTime bookingDateTime, 
                         Integer durationMinutes, String serviceAddress) {
        this.serviceProviderServiceId = serviceProviderServiceId;
        this.bookingDateTime = bookingDateTime;
        this.durationMinutes = durationMinutes;
        this.serviceAddress = serviceAddress;
    }

    // Getters and Setters
    public Long getServiceProviderServiceId() { return serviceProviderServiceId; }
    public void setServiceProviderServiceId(Long serviceProviderServiceId) { 
        this.serviceProviderServiceId = serviceProviderServiceId; 
    }

    public LocalDateTime getBookingDateTime() { return bookingDateTime; }
    public void setBookingDateTime(LocalDateTime bookingDateTime) { this.bookingDateTime = bookingDateTime; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getServiceAddress() { return serviceAddress; }
    public void setServiceAddress(String serviceAddress) { this.serviceAddress = serviceAddress; }

    public String getCustomerNotes() { return customerNotes; }
    public void setCustomerNotes(String customerNotes) { this.customerNotes = customerNotes; }
}