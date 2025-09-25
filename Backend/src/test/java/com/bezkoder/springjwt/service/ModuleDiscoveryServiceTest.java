package com.bezkoder.springjwt.service;

import com.bezkoder.springjwt.models.ApplicationOpenSourceModule;
import com.bezkoder.springjwt.models.ERPModule;
import com.bezkoder.springjwt.repository.ApplicationOpenSourceModuleRepository;
import com.bezkoder.springjwt.repository.ERPModuleRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Tests pour ModuleDiscoveryService
 */
@ExtendWith(MockitoExtension.class)
class ModuleDiscoveryServiceTest {

    @Mock
    private ERPModuleRepository erpModuleRepository;

    @Mock
    private ApplicationOpenSourceModuleRepository appModuleRepository;

    @InjectMocks
    private ModuleDiscoveryService moduleDiscoveryService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testDiscoverAndSaveERPModules_NewModules() throws Exception {
        // Given
        String baseUrl = "https://erp.example.com";
        String connectionType = "REST_API";
        String configJson = "{\"auth_type\":\"API_KEY\",\"api_key\":\"test-key\"}";
        JsonNode config = objectMapper.readTree(configJson);

        when(erpModuleRepository.findByNom(anyString())).thenReturn(null);
        when(erpModuleRepository.save(any(ERPModule.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        List<ERPModule> result = moduleDiscoveryService.discoverAndSaveERPModules(baseUrl, connectionType, config);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        verify(erpModuleRepository, atLeastOnce()).save(any(ERPModule.class));
    }

    @Test
    void testDiscoverAndSaveAppModules_ExistingModules() throws Exception {
        // Given
        String baseUrl = "https://odoo.example.com";
        String appType = "ODOO";
        String configJson = "{\"api_key\":\"test-key\"}";
        JsonNode config = objectMapper.readTree(configJson);

        ApplicationOpenSourceModule existingModule = new ApplicationOpenSourceModule();
        existingModule.setNom("res.partner");

        when(appModuleRepository.findByNom("res.partner")).thenReturn(existingModule);
        when(appModuleRepository.findByNom(anyString())).thenReturn(null);
        when(appModuleRepository.save(any(ApplicationOpenSourceModule.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        List<ApplicationOpenSourceModule> result = moduleDiscoveryService.discoverAndSaveAppModules(baseUrl, appType, config);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.contains(existingModule));
    }

    @Test
    void testDiscoverAndSaveERPModules_Exception() throws Exception {
        // Given
        String baseUrl = "https://erp.example.com";
        String connectionType = "INVALID_TYPE";
        String configJson = "{\"auth_type\":\"API_KEY\",\"api_key\":\"test-key\"}";
        JsonNode config = objectMapper.readTree(configJson);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            moduleDiscoveryService.discoverAndSaveERPModules(baseUrl, connectionType, config);
        });
    }
}
