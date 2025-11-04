package com.servicenest.service;

import com.servicenest.dto.provider.*;
import com.servicenest.dto.service.ServiceCategoryResponse;
import com.servicenest.dto.service.ServiceResponse;
import com.servicenest.dto.user.UserResponse;
import com.servicenest.exception.ResourceNotFoundException;
import com.servicenest.model.*;
import com.servicenest.model.enums.ProviderStatus;
import com.servicenest.model.enums.UserRole;
import com.servicenest.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ServiceProviderService {

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private ServiceProviderServiceRepository serviceProviderServiceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private AuditService auditService;

    // Service Provider Profile Management
    public ServiceProviderResponse createServiceProviderProfile(Long userId, ServiceProviderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (user.getRole() != UserRole.SERVICE_PROVIDER) {
            throw new RuntimeException("User must have SERVICE_PROVIDER role to create provider profile");
        }

        if (serviceProviderRepository.findByUserId(userId).isPresent()) {
            throw new RuntimeException("Service provider profile already exists for this user");
        }

        ServiceProvider serviceProvider = new ServiceProvider(user, request.getName(), 
                request.getCertifications(), request.getSkills());
        serviceProvider.setBio(request.getBio());
        serviceProvider.setYearsOfExperience(request.getYearsOfExperience());
        serviceProvider.setServiceArea(request.getServiceArea());
        serviceProvider.setProfileImageUrl(request.getProfileImageUrl());

        serviceProvider = serviceProviderRepository.save(serviceProvider);

        auditService.logEvent("SERVICE_PROVIDER_PROFILE_CREATED", userId, userId.toString(),
                "Created service provider profile for: " + request.getName());

        return convertToServiceProviderResponse(serviceProvider);
    }

    @Transactional(readOnly = true)
    public ServiceProviderResponse getServiceProviderProfile(Long userId) {
        ServiceProvider serviceProvider = serviceProviderRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Service provider profile not found for user id: " + userId));
        return convertToServiceProviderResponse(serviceProvider);
    }

    public ServiceProviderResponse updateServiceProviderProfile(Long userId, ServiceProviderRequest request) {
        ServiceProvider serviceProvider = serviceProviderRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Service provider profile not found for user id: " + userId));

        serviceProvider.setName(request.getName());
        serviceProvider.setCertifications(request.getCertifications());
        serviceProvider.setSkills(request.getSkills());
        serviceProvider.setBio(request.getBio());
        serviceProvider.setYearsOfExperience(request.getYearsOfExperience());
        serviceProvider.setServiceArea(request.getServiceArea());
        serviceProvider.setProfileImageUrl(request.getProfileImageUrl());

        serviceProvider = serviceProviderRepository.save(serviceProvider);

        auditService.logEvent("SERVICE_PROVIDER_PROFILE_UPDATED", userId, userId.toString(),
                "Updated service provider profile");

        return convertToServiceProviderResponse(serviceProvider);
    }

    // Service Provider Service Management
    public ServiceProviderServiceResponse addServiceToProvider(Long providerId, ServiceProviderServiceRequest request) {
        ServiceProvider serviceProvider = serviceProviderRepository.findByUserId(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Service provider not found with id: " + providerId));

        com.servicenest.model.Service service = serviceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + request.getServiceId()));

        // Check if provider already offers this service
        if (serviceProviderServiceRepository.findByServiceProviderUserIdAndServiceServiceId(providerId, request.getServiceId()).isPresent()) {
            throw new RuntimeException("Service provider already offers this service");
        }

        ServiceProviderService providerService = new ServiceProviderService(serviceProvider, service, request.getPricing());
        providerService.setPricingUnit(request.getPricingUnit());
        providerService.setIsAvailable(request.getIsAvailable());
        providerService.setAvailabilitySchedule(request.getAvailabilitySchedule());
        providerService.setMinDurationMinutes(request.getMinDurationMinutes());
        providerService.setMaxDurationMinutes(request.getMaxDurationMinutes());
        providerService.setDescription(request.getDescription());
        providerService.setAdvanceBookingHours(request.getAdvanceBookingHours());

        providerService = serviceProviderServiceRepository.save(providerService);

        auditService.logEvent("SERVICE_ADDED_TO_PROVIDER", providerId, providerService.getId().toString(),
                "Added service: " + service.getName() + " with pricing: " + request.getPricing());

        return convertToServiceProviderServiceResponse(providerService);
    }

    @Transactional(readOnly = true)
    public List<ServiceProviderServiceResponse> getProviderServices(Long providerId) {
        List<ServiceProviderService> services = serviceProviderServiceRepository
                .findByServiceProviderUserIdAndIsAvailableTrue(providerId);
        return services.stream()
                .map(this::convertToServiceProviderServiceResponse)
                .collect(Collectors.toList());
    }

    public ServiceProviderServiceResponse updateProviderService(Long providerId, Long serviceId, ServiceProviderServiceRequest request) {
        ServiceProviderService providerService = serviceProviderServiceRepository
                .findByServiceProviderUserIdAndServiceServiceId(providerId, serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found for this provider"));

        providerService.setPricing(request.getPricing());
        providerService.setPricingUnit(request.getPricingUnit());
        providerService.setIsAvailable(request.getIsAvailable());
        providerService.setAvailabilitySchedule(request.getAvailabilitySchedule());
        providerService.setMinDurationMinutes(request.getMinDurationMinutes());
        providerService.setMaxDurationMinutes(request.getMaxDurationMinutes());
        providerService.setDescription(request.getDescription());
        providerService.setAdvanceBookingHours(request.getAdvanceBookingHours());

        providerService = serviceProviderServiceRepository.save(providerService);

        auditService.logEvent("PROVIDER_SERVICE_UPDATED", providerId, providerService.getId().toString(),
                "Updated service pricing and availability");

        return convertToServiceProviderServiceResponse(providerService);
    }

    public void removeServiceFromProvider(Long providerId, Long serviceId) {
        ServiceProviderService providerService = serviceProviderServiceRepository
                .findByServiceProviderUserIdAndServiceServiceId(providerId, serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found for this provider"));

        providerService.setIsAvailable(false);
        serviceProviderServiceRepository.save(providerService);

        auditService.logEvent("SERVICE_REMOVED_FROM_PROVIDER", providerId, providerService.getId().toString(),
                "Removed service from provider");
    }

    // Service Discovery
    @Transactional(readOnly = true)
    public Page<ServiceProvider> searchProviders(String name, Pageable pageable) {
        return serviceProviderRepository.findByNameContainingIgnoreCaseAndApproved(name, pageable);
    }

    @Transactional(readOnly = true)
    public Page<ServiceProvider> getProvidersByService(Long serviceId, Pageable pageable) {
        return serviceProviderRepository.findByServiceIdAndApprovedAndAvailable(serviceId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<ServiceProvider> getProvidersByCategory(Long categoryId, Pageable pageable) {
        return serviceProviderRepository.findByCategoryIdAndApprovedAndAvailable(categoryId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<ServiceProvider> getProvidersByArea(String area, Pageable pageable) {
        return serviceProviderRepository.findByServiceAreaContainingIgnoreCaseAndApproved(area, pageable);
    }

    @Transactional(readOnly = true)
    public Page<ServiceProvider> getProvidersByRating(BigDecimal minRating, Pageable pageable) {
        return serviceProviderRepository.findByRatingGreaterThanEqualAndApproved(minRating, pageable);
    }

    // Admin functions
    public ServiceProvider updateProviderStatus(Long providerId, ProviderStatus status, Long adminId) {
        ServiceProvider serviceProvider = serviceProviderRepository.findByUserId(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Service provider not found with id: " + providerId));

        ProviderStatus oldStatus = serviceProvider.getProviderStatus();
        serviceProvider.setProviderStatus(status);
        serviceProvider = serviceProviderRepository.save(serviceProvider);

        auditService.logEvent("PROVIDER_STATUS_CHANGED", adminId, providerId.toString(),
                String.format("Provider status changed from %s to %s", oldStatus, status));

        return serviceProvider;
    }

    @Transactional(readOnly = true)
    public Page<ServiceProvider> getProvidersByStatus(ProviderStatus status, Pageable pageable) {
        return serviceProviderRepository.findByProviderStatus(status, pageable);
    }

    // Helper methods
    private ServiceProviderResponse convertToServiceProviderResponse(ServiceProvider serviceProvider) {
        ServiceProviderResponse response = new ServiceProviderResponse();
        response.setUserId(serviceProvider.getUserId());
        response.setName(serviceProvider.getName());
        response.setCertifications(serviceProvider.getCertifications());
        response.setSkills(serviceProvider.getSkills());
        response.setBio(serviceProvider.getBio());
        response.setYearsOfExperience(serviceProvider.getYearsOfExperience());
        response.setServiceArea(serviceProvider.getServiceArea());
        response.setProfileImageUrl(serviceProvider.getProfileImageUrl());
        response.setProviderStatus(serviceProvider.getProviderStatus());
        response.setRating(serviceProvider.getRating());
        response.setTotalReviews(serviceProvider.getTotalReviews());
        response.setTotalBookings(serviceProvider.getTotalBookings());
        response.setCreatedAt(serviceProvider.getCreatedAt());
        response.setUpdatedAt(serviceProvider.getUpdatedAt());

        // Convert user info
        if (serviceProvider.getUser() != null) {
            User user = serviceProvider.getUser();
            UserResponse userResponse = new UserResponse(
                    user.getId(), user.getName(), user.getEmail(), user.getPhone(),
                    user.getAddress(), user.getRole(), user.getStatus(),
                    user.getCreatedAt(), user.getUpdatedAt()
            );
            response.setUser(userResponse);
        }

        // Convert services
        if (serviceProvider.getServices() != null) {
            List<ServiceProviderServiceResponse> services = serviceProvider.getServices().stream()
                    .map(this::convertToServiceProviderServiceResponse)
                    .collect(Collectors.toList());
            response.setServices(services);
        }

        return response;
    }

    private ServiceProviderServiceResponse convertToServiceProviderServiceResponse(ServiceProviderService providerService) {
        ServiceProviderServiceResponse response = new ServiceProviderServiceResponse();
        response.setId(providerService.getId());
        response.setPricing(providerService.getPricing());
        response.setPricingUnit(providerService.getPricingUnit());
        response.setIsAvailable(providerService.getIsAvailable());
        response.setAvailabilitySchedule(providerService.getAvailabilitySchedule());
        response.setMinDurationMinutes(providerService.getMinDurationMinutes());
        response.setMaxDurationMinutes(providerService.getMaxDurationMinutes());
        response.setDescription(providerService.getDescription());
        response.setAdvanceBookingHours(providerService.getAdvanceBookingHours());
        response.setCreatedAt(providerService.getCreatedAt());
        response.setUpdatedAt(providerService.getUpdatedAt());

        // Convert service info
        if (providerService.getService() != null) {
            com.servicenest.model.Service service = providerService.getService();
            ServiceCategoryResponse categoryResponse = new ServiceCategoryResponse(
                    service.getCategory().getServiceCategoryId(),
                    service.getCategory().getName(),
                    service.getCategory().getDescription(),
                    service.getCategory().getIsActive(),
                    0L, // Service count not needed here
                    service.getCategory().getCreatedAt(),
                    service.getCategory().getUpdatedAt()
            );

            ServiceResponse serviceResponse = new ServiceResponse(
                    service.getServiceId(),
                    service.getName(),
                    service.getDescription(),
                    categoryResponse,
                    service.getIsActive(),
                    0L, // Provider count not needed here
                    service.getCreatedAt(),
                    service.getUpdatedAt()
            );
            response.setService(serviceResponse);
        }

        return response;
    }
}