package com.bezkoder.springjwt.validation;

import com.bezkoder.springjwt.exception.ValidationException;
import com.bezkoder.springjwt.models.Connecteur;
import com.bezkoder.springjwt.models.TypeConnecteur;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Validateur pour les connecteurs
 */
@Component
public class ConnecteurValidator {
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Valide un connecteur avant sauvegarde
     */
    public void validateConnecteur(Connecteur connecteur) {
        List<String> errors = new ArrayList<>();
        
        // Validation du nom
        if (connecteur.getNom() == null || connecteur.getNom().trim().isEmpty()) {
            errors.add("Le nom du connecteur est obligatoire");
        }
        
        // Validation du type
        if (connecteur.getType() == null) {
            errors.add("Le type de connecteur est obligatoire");
        }
        
        // Validation de la configuration
        if (connecteur.getConfiguration() == null || connecteur.getConfiguration().trim().isEmpty()) {
            errors.add("La configuration du connecteur est obligatoire");
        } else {
            validateConfiguration(connecteur.getType(), connecteur.getConfiguration(), errors);
        }
        
        // Validation des paramètres de performance
        if (connecteur.getTimeout() != null && connecteur.getTimeout() <= 0) {
            errors.add("Le timeout doit être positif");
        }
        
        if (connecteur.getMaxRetries() != null && connecteur.getMaxRetries() < 0) {
            errors.add("Le nombre de tentatives ne peut pas être négatif");
        }
        
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
    
    /**
     * Valide la configuration selon le type de connecteur
     */
    private void validateConfiguration(TypeConnecteur type, String configuration, List<String> errors) {
        try {
            JsonNode config = objectMapper.readTree(configuration);
            
            switch (type) {
                case REST_API -> validateRestApiConfig(config, errors);
                case SOAP -> validateSoapConfig(config, errors);
                case DATABASE -> validateDatabaseConfig(config, errors);
                case FTP_SFTP -> validateFtpConfig(config, errors);
                case ODOO -> validateOdooConfig(config, errors);
                case ERPNEXT -> validateERPNextConfig(config, errors);
                case PRESTASHOP -> validatePrestaShopConfig(config, errors);
                case MAGENTO -> validateMagentoConfig(config, errors);
                default -> errors.add("Type de connecteur non supporté: " + type);
            }
        } catch (Exception e) {
            errors.add("Configuration JSON invalide: " + e.getMessage());
        }
    }
    
    private void validateRestApiConfig(JsonNode config, List<String> errors) {
        if (!config.has("base_url")) {
            errors.add("base_url est obligatoire pour les connecteurs REST API");
        }
        if (!config.has("auth_type")) {
            errors.add("auth_type est obligatoire pour les connecteurs REST API");
        }
        
        String authType = config.get("auth_type").asText();
        switch (authType) {
            case "API_KEY" -> {
                if (!config.has("api_key")) {
                    errors.add("api_key est obligatoire pour l'authentification API_KEY");
                }
            }
            case "BASIC" -> {
                if (!config.has("username") || !config.has("password")) {
                    errors.add("username et password sont obligatoires pour l'authentification BASIC");
                }
            }
        }
    }
    
    private void validateSoapConfig(JsonNode config, List<String> errors) {
        if (!config.has("wsdl_url")) {
            errors.add("wsdl_url est obligatoire pour les connecteurs SOAP");
        }
        if (!config.has("service_name")) {
            errors.add("service_name est obligatoire pour les connecteurs SOAP");
        }
        if (!config.has("operation_name")) {
            errors.add("operation_name est obligatoire pour les connecteurs SOAP");
        }
    }
    
    private void validateDatabaseConfig(JsonNode config, List<String> errors) {
        if (!config.has("jdbc_url")) {
            errors.add("jdbc_url est obligatoire pour les connecteurs Database");
        }
        if (!config.has("username") || !config.has("password")) {
            errors.add("username et password sont obligatoires pour les connecteurs Database");
        }
    }
    
    private void validateFtpConfig(JsonNode config, List<String> errors) {
        if (!config.has("host")) {
            errors.add("host est obligatoire pour les connecteurs FTP/SFTP");
        }
        if (!config.has("username") || !config.has("password")) {
            errors.add("username et password sont obligatoires pour les connecteurs FTP/SFTP");
        }
        if (!config.has("remote_path")) {
            errors.add("remote_path est obligatoire pour les connecteurs FTP/SFTP");
        }
    }
    
    private void validateOdooConfig(JsonNode config, List<String> errors) {
        if (!config.has("base_url")) {
            errors.add("base_url est obligatoire pour les connecteurs Odoo");
        }
        if (!config.has("api_key")) {
            errors.add("api_key est obligatoire pour les connecteurs Odoo");
        }
        if (!config.has("model")) {
            errors.add("model est obligatoire pour les connecteurs Odoo");
        }
    }
    
    private void validateERPNextConfig(JsonNode config, List<String> errors) {
        if (!config.has("base_url")) {
            errors.add("base_url est obligatoire pour les connecteurs ERPNext");
        }
        if (!config.has("api_key") || !config.has("api_secret")) {
            errors.add("api_key et api_secret sont obligatoires pour les connecteurs ERPNext");
        }
        if (!config.has("doctype")) {
            errors.add("doctype est obligatoire pour les connecteurs ERPNext");
        }
    }
    
    private void validatePrestaShopConfig(JsonNode config, List<String> errors) {
        if (!config.has("base_url")) {
            errors.add("base_url est obligatoire pour les connecteurs PrestaShop");
        }
        if (!config.has("api_key")) {
            errors.add("api_key est obligatoire pour les connecteurs PrestaShop");
        }
        if (!config.has("resource")) {
            errors.add("resource est obligatoire pour les connecteurs PrestaShop");
        }
    }
    
    private void validateMagentoConfig(JsonNode config, List<String> errors) {
        if (!config.has("base_url")) {
            errors.add("base_url est obligatoire pour les connecteurs Magento");
        }
        if (!config.has("access_token")) {
            errors.add("access_token est obligatoire pour les connecteurs Magento");
        }
        if (!config.has("resource")) {
            errors.add("resource est obligatoire pour les connecteurs Magento");
        }
    }
}
