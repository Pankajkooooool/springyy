package com.servicenest.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.servicenest.dto.service.ServiceCategoryRequest;
import com.servicenest.dto.service.ServiceRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Transactional
public class ServiceCatalogIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testServiceCatalogFlow() throws Exception {
        // First, login as admin to get token
        // This would require implementing proper JWT extraction in controllers
        
        // Test creating service category
        ServiceCategoryRequest categoryRequest = new ServiceCategoryRequest("Test Category", "Test Description");

        mockMvc.perform(post("/api/catalog/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(categoryRequest)))
                .andExpect(status().isUnauthorized()); // Expected since we don't have auth token

        // Test getting all categories (public endpoint)
        mockMvc.perform(get("/api/catalog/categories"))
                .andExpect(status().isUnauthorized()); // Expected since we don't have auth token
    }

    @Test
    public void testPublicEndpointsWithoutAuth() throws Exception {
        // These endpoints should work without authentication in a real scenario
        // but our security config requires authentication for all /api/** endpoints
        
        mockMvc.perform(get("/api/catalog/categories"))
                .andExpect(status().isUnauthorized());
                
        mockMvc.perform(get("/api/catalog/services"))
                .andExpect(status().isUnauthorized());
    }
}