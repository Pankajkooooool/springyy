package com.servicenest.service;

import com.servicenest.dto.service.*;
import com.servicenest.exception.ResourceNotFoundException;
import com.servicenest.model.Service;
import com.servicenest.model.ServiceCategory;
import com.servicenest.repository.ServiceCategoryRepository;
import com.servicenest.repository.ServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

@org.springframework.stereotype.Service
@Transactional
public class ServiceCatalogService {

    @Autowired
    private ServiceCategoryRepository serviceCategoryRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private AuditService auditService;

    // Service Category Management
    public ServiceCategoryResponse createServiceCategory(ServiceCategoryRequest request, Long adminId) {
        if (serviceCategoryRepository.existsByName(request.getName())) {
            throw new RuntimeException("Service category with name '" + request.getName() + "' already exists");
        }

        ServiceCategory category = new ServiceCategory(request.getName(), request.getDescription());
        category = serviceCategoryRepository.save(category);

        auditService.logEvent("SERVICE_CATEGORY_CREATED", adminId, category.getServiceCategoryId().toString(),
                "Created service category: " + category.getName());

        return convertToCategoryResponse(category);
    }

    @Transactional(readOnly = true)
    public Page<ServiceCategoryResponse> getAllServiceCategories(Pageable pageable) {
        return serviceCategoryRepository.findByIsActiveTrue(pageable)
                .map(this::convertToCategoryResponse);
    }

    @Transactional(readOnly = true)
    public ServiceCategoryResponse getServiceCategoryById(Long id) {
        ServiceCategory category = serviceCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service category not found with id: " + id));
        return convertToCategoryResponse(category);
    }

    public ServiceCategoryResponse updateServiceCategory(Long id, ServiceCategoryRequest request, Long adminId) {
        ServiceCategory category = serviceCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service category not found with id: " + id));

        // Check if name is being changed and if new name already exists
        if (!category.getName().equals(request.getName()) && 
            serviceCategoryRepository.existsByName(request.getName())) {
            throw new RuntimeException("Service category with name '" + request.getName() + "' already exists");
        }

        String oldName = category.getName();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category = serviceCategoryRepository.save(category);

        auditService.logEvent("SERVICE_CATEGORY_UPDATED", adminId, category.getServiceCategoryId().toString(),
                String.format("Updated service category from '%s' to '%s'", oldName, category.getName()));

        return convertToCategoryResponse(category);
    }

    public void deleteServiceCategory(Long id, Long adminId) {
        ServiceCategory category = serviceCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service category not found with id: " + id));

        category.setIsActive(false);
        serviceCategoryRepository.save(category);

        auditService.logEvent("SERVICE_CATEGORY_DELETED", adminId, category.getServiceCategoryId().toString(),
                "Deactivated service category: " + category.getName());
    }

    // Service Management
    public ServiceResponse createService(ServiceRequest request, Long adminId) {
        ServiceCategory category = serviceCategoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Service category not found with id: " + request.getCategoryId()));

        if (serviceRepository.existsByNameAndCategory(request.getName(), category)) {
            throw new RuntimeException("Service with name '" + request.getName() + "' already exists in this category");
        }

        Service service = new Service(request.getName(), request.getDescription(), category);
        service = serviceRepository.save(service);

        auditService.logEvent("SERVICE_CREATED", adminId, service.getServiceId().toString(),
                "Created service: " + service.getName() + " in category: " + category.getName());

        return convertToServiceResponse(service);
    }

    @Transactional(readOnly = true)
    public Page<ServiceResponse> getAllServices(Pageable pageable) {
        return serviceRepository.findByIsActiveTrue(pageable)
                .map(this::convertToServiceResponse);
    }

    @Transactional(readOnly = true)
    public Page<ServiceResponse> getServicesByCategory(Long categoryId, Pageable pageable) {
        return serviceRepository.findByCategoryIdAndIsActiveTrue(categoryId, pageable)
                .map(this::convertToServiceResponse);
    }

    @Transactional(readOnly = true)
    public ServiceResponse getServiceById(Long id) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + id));
        return convertToServiceResponse(service);
    }

    @Transactional(readOnly = true)
    public Page<ServiceResponse> searchServices(String name, Pageable pageable) {
        return serviceRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(name, pageable)
                .map(this::convertToServiceResponse);
    }

    public ServiceResponse updateService(Long id, ServiceRequest request, Long adminId) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + id));

        ServiceCategory newCategory = serviceCategoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Service category not found with id: " + request.getCategoryId()));

        // Check if name is being changed and if new name already exists in the category
        if ((!service.getName().equals(request.getName()) || !service.getCategory().equals(newCategory)) &&
            serviceRepository.existsByNameAndCategory(request.getName(), newCategory)) {
            throw new RuntimeException("Service with name '" + request.getName() + "' already exists in this category");
        }

        String oldName = service.getName();
        service.setName(request.getName());
        service.setDescription(request.getDescription());
        service.setCategory(newCategory);
        service = serviceRepository.save(service);

        auditService.logEvent("SERVICE_UPDATED", adminId, service.getServiceId().toString(),
                String.format("Updated service from '%s' to '%s'", oldName, service.getName()));

        return convertToServiceResponse(service);
    }

    public void deleteService(Long id, Long adminId) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + id));

        service.setIsActive(false);
        serviceRepository.save(service);

        auditService.logEvent("SERVICE_DELETED", adminId, service.getServiceId().toString(),
                "Deactivated service: " + service.getName());
    }

    // Helper methods
    private ServiceCategoryResponse convertToCategoryResponse(ServiceCategory category) {
        long serviceCount = serviceRepository.countByCategoryAndIsActiveTrue(category);
        return new ServiceCategoryResponse(
                category.getServiceCategoryId(),
                category.getName(),
                category.getDescription(),
                category.getIsActive(),
                serviceCount,
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }

    private ServiceResponse convertToServiceResponse(Service service) {
        ServiceCategoryResponse categoryResponse = convertToCategoryResponse(service.getCategory());
        // For now, set provider count to 0 - this would be calculated from ServiceProviderService
        return new ServiceResponse(
                service.getServiceId(),
                service.getName(),
                service.getDescription(),
                categoryResponse,
                service.getIsActive(),
                0L, // Provider count - would need to be calculated
                service.getCreatedAt(),
                service.getUpdatedAt()
        );
    }
}