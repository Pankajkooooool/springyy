package com.servicenest.controller;

import com.servicenest.dto.provider.*;
import com.servicenest.model.ServiceProvider;
import com.servicenest.model.enums.ProviderStatus;
import com.servicenest.service.ServiceProviderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/providers")
@Tag(name = "Service Provider", description = "Service provider management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class ServiceProviderController {

    @Autowired
    private ServiceProviderService serviceProviderService;

    // Service Provider Profile Management
    @PostMapping("/profile")
    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Create provider profile", description = "Create service provider profile")
    public ResponseEntity<ServiceProviderResponse> createProviderProfile(
            @Valid @RequestBody ServiceProviderRequest request) {
        // TODO: Extract user ID from JWT token
        Long userId = 1L; // Placeholder
        ServiceProviderResponse response = serviceProviderService.createServiceProviderProfile(userId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Get my provider profile", description = "Get current user's provider profile")
    public ResponseEntity<ServiceProviderResponse> getMyProviderProfile() {
        // TODO: Extract user ID from JWT token
        Long userId = 1L; // Placeholder
        ServiceProviderResponse response = serviceProviderService.getServiceProviderProfile(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile/{userId}")
    @Operation(summary = "Get provider profile by ID", description = "Get provider profile by user ID")
    public ResponseEntity<ServiceProviderResponse> getProviderProfile(@PathVariable Long userId) {
        ServiceProviderResponse response = serviceProviderService.getServiceProviderProfile(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Update provider profile", description = "Update current user's provider profile")
    public ResponseEntity<ServiceProviderResponse> updateProviderProfile(
            @Valid @RequestBody ServiceProviderRequest request) {
        // TODO: Extract user ID from JWT token
        Long userId = 1L; // Placeholder
        ServiceProviderResponse response = serviceProviderService.updateServiceProviderProfile(userId, request);
        return ResponseEntity.ok(response);
    }

    // Service Management for Providers
    @PostMapping("/services")
    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Add service to provider", description = "Add a service with pricing to provider's offerings")
    public ResponseEntity<ServiceProviderServiceResponse> addServiceToProvider(
            @Valid @RequestBody ServiceProviderServiceRequest request) {
        // TODO: Extract user ID from JWT token
        Long providerId = 1L; // Placeholder
        ServiceProviderServiceResponse response = serviceProviderService.addServiceToProvider(providerId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/services")
    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Get my services", description = "Get current provider's services")
    public ResponseEntity<List<ServiceProviderServiceResponse>> getMyServices() {
        // TODO: Extract user ID from JWT token
        Long providerId = 1L; // Placeholder
        List<ServiceProviderServiceResponse> services = serviceProviderService.getProviderServices(providerId);
        return ResponseEntity.ok(services);
    }

    @GetMapping("/{providerId}/services")
    @Operation(summary = "Get provider services", description = "Get services offered by a specific provider")
    public ResponseEntity<List<ServiceProviderServiceResponse>> getProviderServices(@PathVariable Long providerId) {
        List<ServiceProviderServiceResponse> services = serviceProviderService.getProviderServices(providerId);
        return ResponseEntity.ok(services);
    }

    @PutMapping("/services/{serviceId}")
    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Update provider service", description = "Update pricing and availability for a service")
    public ResponseEntity<ServiceProviderServiceResponse> updateProviderService(
            @PathVariable Long serviceId,
            @Valid @RequestBody ServiceProviderServiceRequest request) {
        // TODO: Extract user ID from JWT token
        Long providerId = 1L; // Placeholder
        ServiceProviderServiceResponse response = serviceProviderService.updateProviderService(providerId, serviceId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/services/{serviceId}")
    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Remove service from provider", description = "Remove a service from provider's offerings")
    public ResponseEntity<String> removeServiceFromProvider(@PathVariable Long serviceId) {
        // TODO: Extract user ID from JWT token
        Long providerId = 1L; // Placeholder
        serviceProviderService.removeServiceFromProvider(providerId, serviceId);
        return ResponseEntity.ok("Service removed from provider successfully");
    }

    // Service Discovery Endpoints
    @GetMapping("/search")
    @Operation(summary = "Search providers", description = "Search providers by name")
    public ResponseEntity<Page<ServiceProvider>> searchProviders(
            @RequestParam String name,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ServiceProvider> providers = serviceProviderService.searchProviders(name, pageable);
        return ResponseEntity.ok(providers);
    }

    @GetMapping("/service/{serviceId}")
    @Operation(summary = "Get providers by service", description = "Get providers offering a specific service")
    public ResponseEntity<Page<ServiceProvider>> getProvidersByService(
            @PathVariable Long serviceId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ServiceProvider> providers = serviceProviderService.getProvidersByService(serviceId, pageable);
        return ResponseEntity.ok(providers);
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get providers by category", description = "Get providers offering services in a category")
    public ResponseEntity<Page<ServiceProvider>> getProvidersByCategory(
            @PathVariable Long categoryId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ServiceProvider> providers = serviceProviderService.getProvidersByCategory(categoryId, pageable);
        return ResponseEntity.ok(providers);
    }

    @GetMapping("/area")
    @Operation(summary = "Get providers by area", description = "Get providers serving a specific area")
    public ResponseEntity<Page<ServiceProvider>> getProvidersByArea(
            @RequestParam String area,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ServiceProvider> providers = serviceProviderService.getProvidersByArea(area, pageable);
        return ResponseEntity.ok(providers);
    }

    @GetMapping("/rating")
    @Operation(summary = "Get providers by rating", description = "Get providers with minimum rating")
    public ResponseEntity<Page<ServiceProvider>> getProvidersByRating(
            @RequestParam BigDecimal minRating,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ServiceProvider> providers = serviceProviderService.getProvidersByRating(minRating, pageable);
        return ResponseEntity.ok(providers);
    }

    // Admin Endpoints
    @PutMapping("/{providerId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update provider status", description = "Update provider approval status (Admin only)")
    public ResponseEntity<String> updateProviderStatus(
            @PathVariable Long providerId,
            @RequestParam ProviderStatus status) {
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        serviceProviderService.updateProviderStatus(providerId, status, adminId);
        return ResponseEntity.ok("Provider status updated successfully");
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get providers by status", description = "Get providers by approval status (Admin only)")
    public ResponseEntity<Page<ServiceProvider>> getProvidersByStatus(
            @PathVariable ProviderStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ServiceProvider> providers = serviceProviderService.getProvidersByStatus(status, pageable);
        return ResponseEntity.ok(providers);
    }
}