package com.servicenest.dto.review;

import com.servicenest.dto.user.UserResponse;

import java.time.LocalDateTime;

public class ReviewResponse {
    
    private Long id;
    private Long bookingId;
    private UserResponse customer;
    private Long serviceProviderId;
    private String serviceProviderName;
    private String serviceName;
    private Integer rating;
    private String comment;
    private Integer serviceQualityRating;
    private Integer punctualityRating;
    private Integer professionalismRating;
    private Boolean wouldRecommend;
    private Boolean isAnonymous;
    private String providerResponse;
    private LocalDateTime providerRespondedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public ReviewResponse() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public UserResponse getCustomer() { return customer; }
    public void setCustomer(UserResponse customer) { this.customer = customer; }

    public Long getServiceProviderId() { return serviceProviderId; }
    public void setServiceProviderId(Long serviceProviderId) { this.serviceProviderId = serviceProviderId; }

    public String getServiceProviderName() { return serviceProviderName; }
    public void setServiceProviderName(String serviceProviderName) { this.serviceProviderName = serviceProviderName; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Integer getServiceQualityRating() { return serviceQualityRating; }
    public void setServiceQualityRating(Integer serviceQualityRating) { this.serviceQualityRating = serviceQualityRating; }

    public Integer getPunctualityRating() { return punctualityRating; }
    public void setPunctualityRating(Integer punctualityRating) { this.punctualityRating = punctualityRating; }

    public Integer getProfessionalismRating() { return professionalismRating; }
    public void setProfessionalismRating(Integer professionalismRating) { this.professionalismRating = professionalismRating; }

    public Boolean getWouldRecommend() { return wouldRecommend; }
    public void setWouldRecommend(Boolean wouldRecommend) { this.wouldRecommend = wouldRecommend; }

    public Boolean getIsAnonymous() { return isAnonymous; }
    public void setIsAnonymous(Boolean isAnonymous) { this.isAnonymous = isAnonymous; }

    public String getProviderResponse() { return providerResponse; }
    public void setProviderResponse(String providerResponse) { this.providerResponse = providerResponse; }

    public LocalDateTime getProviderRespondedAt() { return providerRespondedAt; }
    public void setProviderRespondedAt(LocalDateTime providerRespondedAt) { this.providerRespondedAt = providerRespondedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}