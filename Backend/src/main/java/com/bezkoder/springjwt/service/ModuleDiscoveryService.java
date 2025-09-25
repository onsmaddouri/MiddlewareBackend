package com.bezkoder.springjwt.service;

import com.bezkoder.springjwt.models.ApplicationOpenSourceModule;
import com.bezkoder.springjwt.models.ERPModule;
import com.bezkoder.springjwt.repository.ApplicationOpenSourceModuleRepository;
import com.bezkoder.springjwt.repository.ERPModuleRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service pour la découverte et sauvegarde automatique des modules
 */
@Service
public class ModuleDiscoveryService {
    
    @Autowired
    private ERPModuleRepository erpModuleRepository;
    
    @Autowired
    private ApplicationOpenSourceModuleRepository appModuleRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Découvre et sauvegarde automatiquement les modules ERP
     */
    @Transactional
    public List<ERPModule> discoverAndSaveERPModules(String baseUrl, String connectionType, JsonNode config) {
        List<ERPModule> discoveredModules = new ArrayList<>();
        
        try {
            // Simulation de découverte de modules ERP
            // Dans une vraie implémentation, interroger l'API ERP pour découvrir les modules
            
            List<String> moduleNames = discoverERPAvailableModules(baseUrl, connectionType, config);
            
            for (String moduleName : moduleNames) {
                // Utiliser findByNomContainingIgnoreCase pour vérifier l'existence
                List<ERPModule> existingModules = erpModuleRepository.findByNomContainingIgnoreCase(moduleName);
                if (existingModules.isEmpty()) {
                    ERPModule newModule = createERPModule(moduleName, baseUrl, connectionType, config);
                    ERPModule savedModule = erpModuleRepository.save(newModule);
                    discoveredModules.add(savedModule);
                } else {
                    discoveredModules.addAll(existingModules);
                }
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la découverte des modules ERP: " + e.getMessage(), e);
        }
        
        return discoveredModules;
    }
    
    /**
     * Découvre et sauvegarde automatiquement les modules d'applications open source
     */
    @Transactional
    public List<ApplicationOpenSourceModule> discoverAndSaveAppModules(String baseUrl, String appType, JsonNode config) {
        List<ApplicationOpenSourceModule> discoveredModules = new ArrayList<>();
        
        try {
            // Simulation de découverte de modules d'applications
            // Dans une vraie implémentation, interroger l'API de l'application pour découvrir les modules
            
            List<String> moduleNames = discoverAppAvailableModules(baseUrl, appType, config);
            
            for (String moduleName : moduleNames) {
                // Utiliser findByNomContainingIgnoreCase pour vérifier l'existence
                List<ApplicationOpenSourceModule> existingModules = appModuleRepository.findByNomContainingIgnoreCase(moduleName);
                if (existingModules.isEmpty()) {
                    ApplicationOpenSourceModule newModule = createAppModule(moduleName, baseUrl, appType, config);
                    ApplicationOpenSourceModule savedModule = appModuleRepository.save(newModule);
                    discoveredModules.add(savedModule);
                } else {
                    discoveredModules.addAll(existingModules);
                }
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la découverte des modules d'application: " + e.getMessage(), e);
        }
        
        return discoveredModules;
    }
    
    /**
     * Découvre les modules disponibles dans un ERP
     */
    private List<String> discoverERPAvailableModules(String baseUrl, String connectionType, JsonNode config) {
        List<String> modules = new ArrayList<>();
        
        // Simulation de découverte selon le type de connexion
        switch (connectionType) {
            case "REST_API" -> {
                // Découverte via API REST
                modules.add("Customers");
                modules.add("Products");
                modules.add("Orders");
                modules.add("Inventory");
                modules.add("Suppliers");
            }
            case "SOAP" -> {
                // Découverte via SOAP
                modules.add("CustomerService");
                modules.add("ProductService");
                modules.add("OrderService");
                modules.add("InventoryService");
            }
            case "DATABASE" -> {
                // Découverte via base de données
                modules.add("CUSTOMERS");
                modules.add("PRODUCTS");
                modules.add("ORDERS");
                modules.add("INVENTORY");
            }
        }
        
        return modules;
    }
    
    /**
     * Découvre les modules disponibles dans une application open source
     */
    private List<String> discoverAppAvailableModules(String baseUrl, String appType, JsonNode config) {
        List<String> modules = new ArrayList<>();
        
        // Simulation de découverte selon le type d'application
        switch (appType) {
            case "ODOO" -> {
                modules.add("res.partner");
                modules.add("product.product");
                modules.add("sale.order");
                modules.add("stock.quant");
                modules.add("res.users");
            }
            case "ERPNEXT" -> {
                modules.add("Customer");
                modules.add("Item");
                modules.add("Sales Order");
                modules.add("Stock Entry");
                modules.add("User");
            }
            case "PRESTASHOP" -> {
                modules.add("customers");
                modules.add("products");
                modules.add("orders");
                modules.add("stock_availables");
            }
            case "MAGENTO" -> {
                modules.add("customers");
                modules.add("products");
                modules.add("orders");
                modules.add("inventory");
            }
        }
        
        return modules;
    }
    
    /**
     * Crée un nouveau module ERP
     */
    private ERPModule createERPModule(String moduleName, String baseUrl, String connectionType, JsonNode config) {
        ERPModule module = new ERPModule();
        module.setNom(moduleName);
        module.setDescription("Module " + moduleName + " découvert automatiquement");
        module.setTypeModule(connectionType);
        module.setActif(true);
        module.setDateCreation(LocalDateTime.now());
        module.setDateModification(LocalDateTime.now());
        
        // Configuration spécifique au module
        String moduleConfig = buildModuleConfiguration(moduleName, baseUrl, connectionType, config);
        module.setConfiguration(moduleConfig);
        
        return module;
    }
    
    /**
     * Crée un nouveau module d'application open source
     */
    private ApplicationOpenSourceModule createAppModule(String moduleName, String baseUrl, String appType, JsonNode config) {
        ApplicationOpenSourceModule module = new ApplicationOpenSourceModule();
        module.setNom(moduleName);
        module.setDescription("Module " + moduleName + " découvert automatiquement");
        module.setTypeModule(appType);
        module.setActif(true);
        module.setDateCreation(LocalDateTime.now());
        module.setDateModification(LocalDateTime.now());
        
        // Configuration spécifique au module
        String moduleConfig = buildAppModuleConfiguration(moduleName, baseUrl, appType, config);
        module.setConfiguration(moduleConfig);
        
        return module;
    }
    
    /**
     * Construit la configuration pour un module ERP
     */
    private String buildModuleConfiguration(String moduleName, String baseUrl, String connectionType, JsonNode config) {
        try {
            JsonNode moduleConfig = objectMapper.createObjectNode()
                    .put("connection_type", connectionType)
                    .put("base_url", baseUrl)
                    .put("module_name", moduleName)
                    .put("extract_endpoint", "/api/" + moduleName.toLowerCase())
                    .put("insert_endpoint", "/api/" + moduleName.toLowerCase())
                    .put("auth_type", config.get("auth_type").asText("API_KEY"))
                    .put("api_key", config.get("api_key").asText(""));
            
            return objectMapper.writeValueAsString(moduleConfig);
        } catch (Exception e) {
            return "{\"error\": \"Configuration invalide\"}";
        }
    }
    
    /**
     * Construit la configuration pour un module d'application open source
     */
    private String buildAppModuleConfiguration(String moduleName, String baseUrl, String appType, JsonNode config) {
        try {
            JsonNode moduleConfig = objectMapper.createObjectNode()
                    .put("app_type", appType)
                    .put("base_url", baseUrl)
                    .put("model", moduleName)
                    .put("api_key", config.get("api_key").asText(""));
            
            return objectMapper.writeValueAsString(moduleConfig);
        } catch (Exception e) {
            return "{\"error\": \"Configuration invalide\"}";
        }
    }
}
