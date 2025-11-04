package com.servicenest.controller;

import com.servicenest.dto.service.*;
import com.servicenest.service.ServiceCatalogService;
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

@RestController
@RequestMapping("/api/catalog")
@Tag(name = "Service Catalog", description = "Service catalog management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class ServiceCatalogController {

    @Autowired
    private ServiceCatalogService serviceCatalogService;

    // Service Category Endpoints
    @PostMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create service category", description = "Create a new service category (Admin only)")
    public ResponseEntity<ServiceCategoryResponse> createServiceCategory(
            @Valid @RequestBody ServiceCategoryRequest request) {
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        ServiceCategoryResponse response = serviceCatalogService.createServiceCategory(request, adminId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/categories")
    @Operation(summary = "Get all service categories", description = "Get paginated list of active service categories")
    public ResponseEntity<Page<ServiceCategoryResponse>> getAllServiceCategories(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ServiceCategoryResponse> categories = serviceCatalogService.getAllServiceCategories(pageable);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/categories/{id}")
    @Operation(summary = "Get service category by ID", description = "Get service category details by ID")
    public ResponseEntity<ServiceCategoryResponse> getServiceCategoryById(@PathVariable Long id) {
        ServiceCategoryResponse category = serviceCatalogService.getServiceCategoryById(id);
        return ResponseEntity.ok(category);
    }

    @PutMapping("/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update service category", description = "Update service category (Admin only)")
    public ResponseEntity<ServiceCategoryResponse> updateServiceCategory(
            @PathVariable Long id,
            @Valid @RequestBody ServiceCategoryRequest request) {
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        ServiceCategoryResponse response = serviceCatalogService.updateServiceCategory(id, request, adminId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete service category", description = "Deactivate service category (Admin only)")
    public ResponseEntity<String> deleteServiceCategory(@PathVariable Long id) {
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        serviceCatalogService.deleteServiceCategory(id, adminId);
        return ResponseEntity.ok("Service category deactivated successfully");
    }

    // Service Endpoints
    @PostMapping("/services")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create service", description = "Create a new service (Admin only)")
    public ResponseEntity<ServiceResponse> createService(
            @Valid @RequestBody ServiceRequest request) {
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        ServiceResponse response = serviceCatalogService.createService(request, adminId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/services")
    @Operation(summary = "Get all services", description = "Get paginated list of active services")
    public ResponseEntity<Page<ServiceResponse>> getAllServices(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ServiceResponse> services = serviceCatalogService.getAllServices(pageable);
        return ResponseEntity.ok(services);
    }

    @GetMapping("/services/category/{categoryId}")
    @Operation(summary = "Get services by category", description = "Get paginated list of services in a category")
    public ResponseEntity<Page<ServiceResponse>> getServicesByCategory(
            @PathVariable Long categoryId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ServiceResponse> services = serviceCatalogService.getServicesByCategory(categoryId, pageable);
        return ResponseEntity.ok(services);
    }

    @GetMapping("/services/{id}")
    @Operation(summary = "Get service by ID", description = "Get service details by ID")
    public ResponseEntity<ServiceResponse> getServiceById(@PathVariable Long id) {
        ServiceResponse service = serviceCatalogService.getServiceById(id);
        return ResponseEntity.ok(service);
    }

    @GetMapping("/services/search")
    @Operation(summary = "Search services", description = "Search services by name")
    public ResponseEntity<Page<ServiceResponse>> searchServices(
            @RequestParam String name,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ServiceResponse> services = serviceCatalogService.searchServices(name, pageable);
        return ResponseEntity.ok(services);
    }

    @PutMapping("/services/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update service", description = "Update service (Admin only)")
    public ResponseEntity<ServiceResponse> updateService(
            @PathVariable Long id,
            @Valid @RequestBody ServiceRequest request) {
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        ServiceResponse response = serviceCatalogService.updateService(id, request, adminId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/services/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete service", description = "Deactivate service (Admin only)")
    public ResponseEntity<String> deleteService(@PathVariable Long id) {
        // TODO: Extract admin ID from JWT token
        Long adminId = 1L; // Placeholder
        serviceCatalogService.deleteService(id, adminId);
        return ResponseEntity.ok("Service deactivated successfully");
    }
}