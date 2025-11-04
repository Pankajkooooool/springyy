package com.servicenest.service;

import com.servicenest.dto.service.ServiceCategoryRequest;
import com.servicenest.dto.service.ServiceCategoryResponse;
import com.servicenest.model.ServiceCategory;
import com.servicenest.repository.ServiceCategoryRepository;
import com.servicenest.repository.ServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ServiceCatalogServiceTest {

    @Mock
    private ServiceCategoryRepository serviceCategoryRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private ServiceCatalogService serviceCatalogService;

    private ServiceCategoryRequest categoryRequest;
    private ServiceCategory serviceCategory;

    @BeforeEach
    void setUp() {
        categoryRequest = new ServiceCategoryRequest("Cleaning", "Home cleaning services");
        
        serviceCategory = new ServiceCategory("Cleaning", "Home cleaning services");
        serviceCategory.setServiceCategoryId(1L);
        serviceCategory.setCreatedAt(LocalDateTime.now());
        serviceCategory.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void testCreateServiceCategory_Success() {
        // Arrange
        when(serviceCategoryRepository.existsByName(anyString())).thenReturn(false);
        when(serviceCategoryRepository.save(any(ServiceCategory.class))).thenReturn(serviceCategory);
        doNothing().when(auditService).logEvent(anyString(), any(Long.class), anyString(), anyString());

        // Act
        ServiceCategoryResponse response = serviceCatalogService.createServiceCategory(categoryRequest, 1L);

        // Assert
        assertNotNull(response);
        assertEquals("Cleaning", response.getName());
        assertEquals("Home cleaning services", response.getDescription());
        verify(serviceCategoryRepository).save(any(ServiceCategory.class));
        verify(auditService).logEvent(eq("SERVICE_CATEGORY_CREATED"), eq(1L), anyString(), anyString());
    }

    @Test
    void testCreateServiceCategory_AlreadyExists() {
        // Arrange
        when(serviceCategoryRepository.existsByName(anyString())).thenReturn(true);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> serviceCatalogService.createServiceCategory(categoryRequest, 1L));
        
        assertTrue(exception.getMessage().contains("already exists"));
        verify(serviceCategoryRepository, never()).save(any(ServiceCategory.class));
    }

    @Test
    void testGetServiceCategoryById_Success() {
        // Arrange
        when(serviceCategoryRepository.findById(1L)).thenReturn(Optional.of(serviceCategory));
        when(serviceRepository.countByCategoryAndIsActiveTrue(any(ServiceCategory.class))).thenReturn(5L);

        // Act
        ServiceCategoryResponse response = serviceCatalogService.getServiceCategoryById(1L);

        // Assert
        assertNotNull(response);
        assertEquals("Cleaning", response.getName());
        assertEquals(5L, response.getServiceCount());
    }

    @Test
    void testGetServiceCategoryById_NotFound() {
        // Arrange
        when(serviceCategoryRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, 
            () -> serviceCatalogService.getServiceCategoryById(1L));
    }
}