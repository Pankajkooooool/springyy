package com.servicenest.dto.provider;

import com.servicenest.dto.user.UserResponse;
import com.servicenest.model.enums.ProviderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ServiceProviderResponse {
    
    private Long userId;
    private UserResponse user;
    private String name;
    private String certifications;
    private String skills;
    private String bio;
    private Integer yearsOfExperience;
    private String serviceArea;
    private String profileImageUrl;
    private ProviderStatus providerStatus;
    private BigDecimal rating;
    private Integer totalReviews;
    private Integer totalBookings;
    private List<ServiceProviderServiceResponse> services;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public ServiceProviderResponse() {}

    // Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public UserResponse getUser() { return user; }
    public void setUser(UserResponse user) { this.user = user; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCertifications() { return certifications; }
    public void setCertifications(String certifications) { this.certifications = certifications; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }

    public String getServiceArea() { return serviceArea; }
    public void setServiceArea(String serviceArea) { this.serviceArea = serviceArea; }

    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }

    public ProviderStatus getProviderStatus() { return providerStatus; }
    public void setProviderStatus(ProviderStatus providerStatus) { this.providerStatus = providerStatus; }

    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }

    public Integer getTotalReviews() { return totalReviews; }
    public void setTotalReviews(Integer totalReviews) { this.totalReviews = totalReviews; }

    public Integer getTotalBookings() { return totalBookings; }
    public void setTotalBookings(Integer totalBookings) { this.totalBookings = totalBookings; }

    public List<ServiceProviderServiceResponse> getServices() { return services; }
    public void setServices(List<ServiceProviderServiceResponse> services) { this.services = services; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}