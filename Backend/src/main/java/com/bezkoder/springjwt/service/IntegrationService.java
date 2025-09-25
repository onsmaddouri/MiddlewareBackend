package com.bezkoder.springjwt.service;

import com.bezkoder.springjwt.models.*;
import com.bezkoder.springjwt.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
// Service d'intégration simple
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.sql.DataSource;
import java.util.*;
import java.util.Base64;

/**
 * Service principal d'intégration qui orchestre tous les flux de données
 * entre les modules ERP et les applications open source
 */
@Service
public class IntegrationService {

    @Autowired
    private FluxRepository fluxRepository;
    
    @Autowired
    private ERPModuleRepository erpModuleRepository;
    
    @Autowired
    private ApplicationOpenSourceModuleRepository appModuleRepository;
    
    @Autowired
    private ConnecteurService connecteurService;
    
    @Autowired
    private DataTransformationService transformationService;
    
    @Autowired
    private LogServiceImpl logService;
    
    @Autowired
    private DataSource dataSource;
    
    // Service d'intégration simple sans DevOps
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Exécute un flux d'intégration complet
     * @param fluxId ID du flux à exécuter
     * @return Résultat de l'intégration
     */
    public IntegrationResult executeFlux(Long fluxId) {
        Flux flux = fluxRepository.findById(fluxId)
                .orElseThrow(() -> new RuntimeException("Flux non trouvé: " + fluxId));

        try {
            validateFlux(flux);
            
            ModuleInfo sourceInfo = determineSource(flux);
            ModuleInfo destinationInfo = determineDestination(flux);
            
            List<Map<String, Object>> sourceData = extractData(sourceInfo, flux.getSourceConnecteur());
            
            List<Map<String, Object>> transformedData = transformationService.transformData(
                sourceData, flux.getTransformationConfig());
            
            IntegrationResult result = insertData(destinationInfo, flux.getDestinationConnecteur(), transformedData);
            
            updateFluxStatus(flux, result);
            
            logIntegration(flux, result);
            
            return result;
            
        } catch (Exception e) {
            IntegrationResult errorResult = new IntegrationResult(0, 1, Arrays.asList(e.getMessage()));
            updateFluxStatus(flux, errorResult);
            logIntegration(flux, errorResult);
            
            throw new RuntimeException("Erreur lors de l'exécution du flux: " + e.getMessage(), e);
        }
    }

 
    private ModuleInfo determineSource(Flux flux) {
        if (flux.getSourceErpModule() != null) {
            return new ModuleInfo(
                flux.getSourceErpModule().getId(),
                "ERP",
                flux.getSourceErpModule(),
                flux.getSourceErpModule().getConfiguration()
            );
        } else if (flux.getSourceAppModule() != null) {
            return new ModuleInfo(
                flux.getSourceAppModule().getId(),
                "APP",
                flux.getSourceAppModule(),
                flux.getSourceAppModule().getConfiguration()
            );
        }
        throw new RuntimeException("Aucune source définie pour le flux");
    }

    
    private ModuleInfo determineDestination(Flux flux) {
        if (flux.getDestinationErpModule() != null) {
            return new ModuleInfo(
                flux.getDestinationErpModule().getId(),
                "ERP",
                flux.getDestinationErpModule(),
                flux.getDestinationErpModule().getConfiguration()
            );
        } else if (flux.getDestinationAppModule() != null) {
            return new ModuleInfo(
                flux.getDestinationAppModule().getId(),
                "APP",
                flux.getDestinationAppModule(),
                flux.getDestinationAppModule().getConfiguration()
            );
        }
        throw new RuntimeException("Aucune destination définie pour le flux");
    }

   
    private List<Map<String, Object>> extractData(ModuleInfo sourceInfo, Connecteur connecteur) {
        if (connecteur != null) {
            return connecteurService.extractData(connecteur, sourceInfo);
        } else {
            return extractDataDirectly(sourceInfo);
        }
    }

   
    private List<Map<String, Object>> extractDataDirectly(ModuleInfo sourceInfo) {
        if (sourceInfo.isERP()) {
            return extractFromERP((ERPModule) sourceInfo.getModule());
        } else {
            return extractFromApp((ApplicationOpenSourceModule) sourceInfo.getModule());
        }
    }

   
    private IntegrationResult insertData(ModuleInfo destinationInfo, Connecteur connecteur, List<Map<String, Object>> data) {
        if (connecteur != null) {
            return connecteurService.insertData(connecteur, destinationInfo, data);
        } else {
            return insertDataDirectly(destinationInfo, data);
        }
    }

    
    private IntegrationResult insertDataDirectly(ModuleInfo destinationInfo, List<Map<String, Object>> data) {
        if (destinationInfo.isERP()) {
            return insertToERP((ERPModule) destinationInfo.getModule(), data);
        } else {
            return insertToApp((ApplicationOpenSourceModule) destinationInfo.getModule(), data);
        }
    }

    /**
     * Extraction de données depuis un module ERP
     */
    private List<Map<String, Object>> extractFromERP(ERPModule erpModule) {
        try {
            JsonNode config = objectMapper.readTree(erpModule.getConfiguration());
            String connectionType = config.get("connection_type").asText("REST_API");
            
            switch (connectionType) {
                case "REST_API":
                    return extractFromERPRest(erpModule, config);
                case "SOAP":
                    return extractFromERPSOAP(erpModule, config);
                case "DATABASE":
                    return extractFromERPDatabase(erpModule, config);
                default:
                    throw new UnsupportedOperationException("Type de connexion ERP non supporté: " + connectionType);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur extraction ERP: " + e.getMessage(), e);
        }
    }

    /**
     * Extraction de données depuis une application open source
     */
    private List<Map<String, Object>> extractFromApp(ApplicationOpenSourceModule appModule) {
        try {
            JsonNode config = objectMapper.readTree(appModule.getConfiguration());
            String appType = config.get("app_type").asText("ODOO");
            
            switch (appType) {
                case "ODOO":
                    return extractFromOdoo(appModule, config);
                case "ERPNEXT":
                    return extractFromERPNext(appModule, config);
                case "PRESTASHOP":
                    return extractFromPrestaShop(appModule, config);
                case "MAGENTO":
                    return extractFromMagento(appModule, config);
                case "REST_API":
                    return extractFromRestAPI(appModule, config);
                default:
                    throw new UnsupportedOperationException("Type d'application non supporté: " + appType);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur extraction App: " + e.getMessage(), e);
        }
    }

    /**
     * Insertion de données vers un module ERP
     */
    private IntegrationResult insertToERP(ERPModule erpModule, List<Map<String, Object>> data) {
        try {
            JsonNode config = objectMapper.readTree(erpModule.getConfiguration());
            String connectionType = config.get("connection_type").asText("REST_API");
            
            switch (connectionType) {
                case "REST_API":
                    return insertToERPRest(erpModule, config, data);
                case "SOAP":
                    return insertToERPSOAP(erpModule, config, data);
                case "DATABASE":
                    return insertToERPDatabase(erpModule, config, data);
                default:
                    throw new UnsupportedOperationException("Type de connexion ERP non supporté: " + connectionType);
            }
        } catch (Exception e) {
            return new IntegrationResult(0, data.size(), Arrays.asList(e.getMessage()));
        }
    }

    /**
     * Insertion de données vers une application open source
     */
    private IntegrationResult insertToApp(ApplicationOpenSourceModule appModule, List<Map<String, Object>> data) {
        try {
            JsonNode config = objectMapper.readTree(appModule.getConfiguration());
            String appType = config.get("app_type").asText("ODOO");
            
            switch (appType) {
                case "ODOO":
                    return insertToOdoo(appModule, config, data);
                case "ERPNEXT":
                    return insertToERPNext(appModule, config, data);
                case "PRESTASHOP":
                    return insertToPrestaShop(appModule, config, data);
                case "MAGENTO":
                    return insertToMagento(appModule, config, data);
                case "REST_API":
                    return insertToRestAPI(appModule, config, data);
                default:
                    throw new UnsupportedOperationException("Type d'application non supporté: " + appType);
            }
        } catch (Exception e) {
            return new IntegrationResult(0, data.size(), Arrays.asList(e.getMessage()));
        }
    }

    private void validateFlux(Flux flux) {
        if (flux.getTransformationConfig() == null || flux.getTransformationConfig().isEmpty()) {
            throw new RuntimeException("Configuration de transformation manquante");
        }
    }

    private void updateFluxStatus(Flux flux, IntegrationResult result) {
        if (result.isSuccess()) {
            flux.setStatut(StatutFlux.SUCCES);
        } else {
            flux.setStatut(StatutFlux.ERREUR);
        }
        fluxRepository.save(flux);
    }

    private void logIntegration(Flux flux, IntegrationResult result) {
        System.out.println("Intégration exécutée pour le flux: " + flux.getNomFlux() + 
                          " - Résultat: " + result.toString());
    }

    
    public static class ModuleInfo {
        private Long id;
        private String type; 
        private Object module; 
        private String configuration;

        public ModuleInfo(Long id, String type, Object module, String configuration) {
            this.id = id;
            this.type = type;
            this.module = module;
            this.configuration = configuration;
        }

        public Long getId() { return id; }
        public String getType() { return type; }
        public Object getModule() { return module; }
        public String getConfiguration() { return configuration; }
        
        public boolean isERP() { return "ERP".equals(type); }
        public boolean isApp() { return "APP".equals(type); }
    }

    
    public static class IntegrationResult {
        private int successCount;
        private int errorCount;
        private List<String> errors;
        private Date executionDate;
        private long executionTimeMs;

        public IntegrationResult(int successCount, int errorCount, List<String> errors) {
            this.successCount = successCount;
            this.errorCount = errorCount;
            this.errors = errors;
            this.executionDate = new Date();
        }

        public int getSuccessCount() { return successCount; }
        public int getErrorCount() { return errorCount; }
        public List<String> getErrors() { return errors; }
        public Date getExecutionDate() { return executionDate; }
        public long getExecutionTimeMs() { return executionTimeMs; }
        public boolean isSuccess() { return errorCount == 0; }
        
        public void setExecutionTimeMs(long executionTimeMs) { this.executionTimeMs = executionTimeMs; }
    }

    // ==================== MÉTHODES ERP ====================
    
    /**
     * Extraction depuis ERP via REST API
     */
    private List<Map<String, Object>> extractFromERPRest(ERPModule erpModule, JsonNode config) {
        try {
            String baseUrl = config.get("base_url").asText();
            String endpoint = config.get("extract_endpoint").asText();
            String url = baseUrl + endpoint;
            
            HttpHeaders headers = createERPHeaders(config);
            HttpEntity<String> request = new HttpEntity<>(headers);
            
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                return parseERPResponse(response.getBody(), config);
            } else {
                throw new RuntimeException("Erreur API ERP: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur extraction ERP REST: " + e.getMessage(), e);
        }
    }
    
    /**
     * Insertion vers ERP via REST API
     */
    private IntegrationResult insertToERPRest(ERPModule erpModule, JsonNode config, List<Map<String, Object>> data) {
        try {
            String baseUrl = config.get("base_url").asText();
            String endpoint = config.get("insert_endpoint").asText();
            String url = baseUrl + endpoint;
            
            HttpHeaders headers = createERPHeaders(config);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            int successCount = 0;
            int errorCount = 0;
            List<String> errors = new ArrayList<>();
            
            for (Map<String, Object> record : data) {
                try {
                    HttpEntity<Map<String, Object>> request = new HttpEntity<>(record, headers);
                    ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
                    
                    if (response.getStatusCode().is2xxSuccessful()) {
                        successCount++;
                    } else {
                        errorCount++;
                        errors.add("Erreur insertion ERP: " + response.getStatusCode());
                    }
                } catch (Exception e) {
                    errorCount++;
                    errors.add("Erreur insertion ERP: " + e.getMessage());
                }
            }
            
            return new IntegrationResult(successCount, errorCount, errors);
        } catch (Exception e) {
            return new IntegrationResult(0, data.size(), Arrays.asList(e.getMessage()));
        }
    }
    
    /**
     * Extraction depuis ERP via SOAP
     */
    private List<Map<String, Object>> extractFromERPSOAP(ERPModule erpModule, JsonNode config) {
        // Implémentation SOAP avec JAX-WS
        throw new UnsupportedOperationException("Connecteur SOAP ERP non implémenté dans cette version");
    }
    
    /**
     * Insertion vers ERP via SOAP
     */
    private IntegrationResult insertToERPSOAP(ERPModule erpModule, JsonNode config, List<Map<String, Object>> data) {
        throw new UnsupportedOperationException("Connecteur SOAP ERP non implémenté dans cette version");
    }
    
    /**
     * Extraction depuis ERP via Database
     */
    private List<Map<String, Object>> extractFromERPDatabase(ERPModule erpModule, JsonNode config) {
        try {
            String query = config.get("extract_query").asText();
            String tableName = config.get("table_name").asText();
            
            String sql = query != null && !query.isEmpty() ? query : "SELECT * FROM " + tableName;
            
            JdbcTemplate jdbcTemplate = createERPDatabaseConnection(config);
            return jdbcTemplate.queryForList(sql);
        } catch (Exception e) {
            throw new RuntimeException("Erreur extraction ERP Database: " + e.getMessage(), e);
        }
    }
    
    /**
     * Insertion vers ERP via Database
     */
    private IntegrationResult insertToERPDatabase(ERPModule erpModule, JsonNode config, List<Map<String, Object>> data) {
        try {
            String tableName = config.get("table_name").asText();
            JdbcTemplate jdbcTemplate = createERPDatabaseConnection(config);
            
            int successCount = 0;
            int errorCount = 0;
            List<String> errors = new ArrayList<>();
            
            for (Map<String, Object> record : data) {
                try {
                    String insertQuery = buildInsertQuery(tableName, record);
                    jdbcTemplate.update(insertQuery);
                    successCount++;
                } catch (Exception e) {
                    errorCount++;
                    errors.add("Erreur insertion ERP DB: " + e.getMessage());
                }
            }
            
            return new IntegrationResult(successCount, errorCount, errors);
        } catch (Exception e) {
            return new IntegrationResult(0, data.size(), Arrays.asList(e.getMessage()));
        }
    }

    // ==================== MÉTHODES APPLICATIONS OPEN SOURCE ====================
    
    /**
     * Extraction depuis Odoo
     */
    private List<Map<String, Object>> extractFromOdoo(ApplicationOpenSourceModule appModule, JsonNode config) {
        try {
            String baseUrl = config.get("base_url").asText();
            String model = config.get("model").asText();
            String endpoint = "/api/v1/" + model + "/search_read";
            String url = baseUrl + endpoint;
            
            HttpHeaders headers = createOdooHeaders(config);
            
            // Payload pour Odoo
            Map<String, Object> payload = new HashMap<>();
            payload.put("model", model);
            payload.put("fields", config.get("fields").asText().split(","));
            payload.put("domain", new Object[0]); // Tous les enregistrements
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                return parseOdooResponse(response.getBody());
            } else {
                throw new RuntimeException("Erreur API Odoo: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur extraction Odoo: " + e.getMessage(), e);
        }
    }
    
    /**
     * Insertion vers Odoo
     */
    private IntegrationResult insertToOdoo(ApplicationOpenSourceModule appModule, JsonNode config, List<Map<String, Object>> data) {
        try {
            String baseUrl = config.get("base_url").asText();
            String model = config.get("model").asText();
            String endpoint = "/api/v1/" + model + "/create";
            String url = baseUrl + endpoint;
            
            HttpHeaders headers = createOdooHeaders(config);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            int successCount = 0;
            int errorCount = 0;
            List<String> errors = new ArrayList<>();
            
            for (Map<String, Object> record : data) {
                try {
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("model", model);
                    payload.put("vals", record);
                    
                    HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
                    ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
                    
                    if (response.getStatusCode().is2xxSuccessful()) {
                        successCount++;
                    } else {
                        errorCount++;
                        errors.add("Erreur insertion Odoo: " + response.getStatusCode());
                    }
                } catch (Exception e) {
                    errorCount++;
                    errors.add("Erreur insertion Odoo: " + e.getMessage());
                }
            }
            
            return new IntegrationResult(successCount, errorCount, errors);
        } catch (Exception e) {
            return new IntegrationResult(0, data.size(), Arrays.asList(e.getMessage()));
        }
    }
    
    /**
     * Extraction depuis ERPNext
     */
    private List<Map<String, Object>> extractFromERPNext(ApplicationOpenSourceModule appModule, JsonNode config) {
        try {
            String baseUrl = config.get("base_url").asText();
            String doctype = config.get("doctype").asText();
            String endpoint = "/api/resource/" + doctype;
            String url = baseUrl + endpoint;
            
            HttpHeaders headers = createERPNextHeaders(config);
            HttpEntity<String> request = new HttpEntity<>(headers);
            
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                return parseERPNextResponse(response.getBody());
            } else {
                throw new RuntimeException("Erreur API ERPNext: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur extraction ERPNext: " + e.getMessage(), e);
        }
    }
    
    /**
     * Insertion vers ERPNext
     */
    private IntegrationResult insertToERPNext(ApplicationOpenSourceModule appModule, JsonNode config, List<Map<String, Object>> data) {
        try {
            String baseUrl = config.get("base_url").asText();
            String doctype = config.get("doctype").asText();
            String endpoint = "/api/resource/" + doctype;
            String url = baseUrl + endpoint;
            
            HttpHeaders headers = createERPNextHeaders(config);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            int successCount = 0;
            int errorCount = 0;
            List<String> errors = new ArrayList<>();
            
            for (Map<String, Object> record : data) {
                try {
                    HttpEntity<Map<String, Object>> request = new HttpEntity<>(record, headers);
                    ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
                    
                    if (response.getStatusCode().is2xxSuccessful()) {
                        successCount++;
                    } else {
                        errorCount++;
                        errors.add("Erreur insertion ERPNext: " + response.getStatusCode());
                    }
                } catch (Exception e) {
                    errorCount++;
                    errors.add("Erreur insertion ERPNext: " + e.getMessage());
                }
            }
            
            return new IntegrationResult(successCount, errorCount, errors);
        } catch (Exception e) {
            return new IntegrationResult(0, data.size(), Arrays.asList(e.getMessage()));
        }
    }
    
    /**
     * Extraction depuis PrestaShop
     */
    private List<Map<String, Object>> extractFromPrestaShop(ApplicationOpenSourceModule appModule, JsonNode config) {
        try {
            String baseUrl = config.get("base_url").asText();
            String resource = config.get("resource").asText();
            String endpoint = "/api/" + resource;
            String url = baseUrl + endpoint;
            
            HttpHeaders headers = createPrestaShopHeaders(config);
            HttpEntity<String> request = new HttpEntity<>(headers);
            
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                return parsePrestaShopResponse(response.getBody());
            } else {
                throw new RuntimeException("Erreur API PrestaShop: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur extraction PrestaShop: " + e.getMessage(), e);
        }
    }
    
    /**
     * Insertion vers PrestaShop
     */
    private IntegrationResult insertToPrestaShop(ApplicationOpenSourceModule appModule, JsonNode config, List<Map<String, Object>> data) {
        try {
            String baseUrl = config.get("base_url").asText();
            String resource = config.get("resource").asText();
            String endpoint = "/api/" + resource;
            String url = baseUrl + endpoint;
            
            HttpHeaders headers = createPrestaShopHeaders(config);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            int successCount = 0;
            int errorCount = 0;
            List<String> errors = new ArrayList<>();
            
            for (Map<String, Object> record : data) {
                try {
                    HttpEntity<Map<String, Object>> request = new HttpEntity<>(record, headers);
                    ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
                    
                    if (response.getStatusCode().is2xxSuccessful()) {
                        successCount++;
                    } else {
                        errorCount++;
                        errors.add("Erreur insertion PrestaShop: " + response.getStatusCode());
                    }
                } catch (Exception e) {
                    errorCount++;
                    errors.add("Erreur insertion PrestaShop: " + e.getMessage());
                }
            }
            
            return new IntegrationResult(successCount, errorCount, errors);
        } catch (Exception e) {
            return new IntegrationResult(0, data.size(), Arrays.asList(e.getMessage()));
        }
    }
    
    /**
     * Extraction depuis Magento
     */
    private List<Map<String, Object>> extractFromMagento(ApplicationOpenSourceModule appModule, JsonNode config) {
        try {
            String baseUrl = config.get("base_url").asText();
            String resource = config.get("resource").asText();
            String endpoint = "/rest/V1/" + resource;
            String url = baseUrl + endpoint;
            
            HttpHeaders headers = createMagentoHeaders(config);
            HttpEntity<String> request = new HttpEntity<>(headers);
            
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                return parseMagentoResponse(response.getBody());
            } else {
                throw new RuntimeException("Erreur API Magento: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur extraction Magento: " + e.getMessage(), e);
        }
    }
    
    /**
     * Insertion vers Magento
     */
    private IntegrationResult insertToMagento(ApplicationOpenSourceModule appModule, JsonNode config, List<Map<String, Object>> data) {
        try {
            String baseUrl = config.get("base_url").asText();
            String resource = config.get("resource").asText();
            String endpoint = "/rest/V1/" + resource;
            String url = baseUrl + endpoint;
            
            HttpHeaders headers = createMagentoHeaders(config);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            int successCount = 0;
            int errorCount = 0;
            List<String> errors = new ArrayList<>();
            
            for (Map<String, Object> record : data) {
                try {
                    HttpEntity<Map<String, Object>> request = new HttpEntity<>(record, headers);
                    ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
                    
                    if (response.getStatusCode().is2xxSuccessful()) {
                        successCount++;
                    } else {
                        errorCount++;
                        errors.add("Erreur insertion Magento: " + response.getStatusCode());
                    }
                } catch (Exception e) {
                    errorCount++;
                    errors.add("Erreur insertion Magento: " + e.getMessage());
                }
            }
            
            return new IntegrationResult(successCount, errorCount, errors);
        } catch (Exception e) {
            return new IntegrationResult(0, data.size(), Arrays.asList(e.getMessage()));
        }
    }

    // ==================== MÉTHODES UTILITAIRES ====================
    
    /**
     * Création des headers pour ERP
     */
    private HttpHeaders createERPHeaders(JsonNode config) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        String authType = config.get("auth_type").asText("API_KEY");
        switch (authType) {
            case "API_KEY" -> {
                String apiKey = config.get("api_key").asText();
                headers.set("Authorization", "Bearer " + apiKey);
            }
            case "BASIC" -> {
                String username = config.get("username").asText();
                String password = config.get("password").asText();
                String credentials = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
                headers.set("Authorization", "Basic " + credentials);
            }
        }
        
        return headers;
    }
    
    /**
     * Création des headers pour Odoo
     */
    private HttpHeaders createOdooHeaders(JsonNode config) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        String apiKey = config.get("api_key").asText();
        headers.set("Authorization", "Bearer " + apiKey);
        
        return headers;
    }
    
    /**
     * Création des headers pour ERPNext
     */
    private HttpHeaders createERPNextHeaders(JsonNode config) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        String apiKey = config.get("api_key").asText();
        String apiSecret = config.get("api_secret").asText();
        String credentials = Base64.getEncoder().encodeToString((apiKey + ":" + apiSecret).getBytes());
        headers.set("Authorization", "Basic " + credentials);
        
        return headers;
    }
    
    /**
     * Création des headers pour PrestaShop
     */
    private HttpHeaders createPrestaShopHeaders(JsonNode config) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        String apiKey = config.get("api_key").asText();
        headers.set("Authorization", "Bearer " + apiKey);
        
        return headers;
    }
    
    /**
     * Création des headers pour Magento
     */
    private HttpHeaders createMagentoHeaders(JsonNode config) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        String accessToken = config.get("access_token").asText();
        headers.set("Authorization", "Bearer " + accessToken);
        
        return headers;
    }
    
    /**
     * Création de connexion base de données ERP
     */
    private JdbcTemplate createERPDatabaseConnection(JsonNode config) {
        // Dans une vraie implémentation, créer une DataSource spécifique
        return new JdbcTemplate(dataSource);
    }
    
    /**
     * Construction de requête INSERT
     */
    private String buildInsertQuery(String tableName, Map<String, Object> record) {
        StringBuilder query = new StringBuilder("INSERT INTO " + tableName + " (");
        StringBuilder values = new StringBuilder(" VALUES (");
        
        boolean first = true;
        for (Map.Entry<String, Object> entry : record.entrySet()) {
            if (!first) {
                query.append(", ");
                values.append(", ");
            }
            query.append(entry.getKey());
            values.append("'").append(entry.getValue()).append("'");
            first = false;
        }
        
        query.append(")").append(values).append(")");
        return query.toString();
    }
    
    /**
     * Parsing des réponses ERP
     */
    private List<Map<String, Object>> parseERPResponse(String responseBody, JsonNode config) {
        try {
            JsonNode responseJson = objectMapper.readTree(responseBody);
            JsonNode dataArray = responseJson.get("data");
            if (dataArray == null) {
                dataArray = responseJson.get("results");
            }
            if (dataArray == null) {
                dataArray = responseJson;
            }
            
            List<Map<String, Object>> result = new ArrayList<>();
            if (dataArray.isArray()) {
                for (JsonNode item : dataArray) {
                    Map<String, Object> record = objectMapper.convertValue(item, Map.class);
                    result.add(record);
                }
            } else {
                Map<String, Object> record = objectMapper.convertValue(dataArray, Map.class);
                result.add(record);
            }
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Erreur parsing réponse ERP: " + e.getMessage(), e);
        }
    }
    
    /**
     * Parsing des réponses Odoo
     */
    private List<Map<String, Object>> parseOdooResponse(String responseBody) {
        try {
            JsonNode responseJson = objectMapper.readTree(responseBody);
            JsonNode dataArray = responseJson.get("result");
            
            List<Map<String, Object>> result = new ArrayList<>();
            if (dataArray != null && dataArray.isArray()) {
                for (JsonNode item : dataArray) {
                    Map<String, Object> record = objectMapper.convertValue(item, Map.class);
                    result.add(record);
                }
            }
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Erreur parsing réponse Odoo: " + e.getMessage(), e);
        }
    }
    
    /**
     * Parsing des réponses ERPNext
     */
    private List<Map<String, Object>> parseERPNextResponse(String responseBody) {
        try {
            JsonNode responseJson = objectMapper.readTree(responseBody);
            JsonNode dataArray = responseJson.get("data");
            
            List<Map<String, Object>> result = new ArrayList<>();
            if (dataArray != null && dataArray.isArray()) {
                for (JsonNode item : dataArray) {
                    Map<String, Object> record = objectMapper.convertValue(item, Map.class);
                    result.add(record);
                }
            }
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Erreur parsing réponse ERPNext: " + e.getMessage(), e);
        }
    }
    
    /**
     * Parsing des réponses PrestaShop
     */
    private List<Map<String, Object>> parsePrestaShopResponse(String responseBody) {
        try {
            JsonNode responseJson = objectMapper.readTree(responseBody);
            JsonNode dataArray = responseJson.get("products");
            if (dataArray == null) {
                dataArray = responseJson.get("customers");
            }
            if (dataArray == null) {
                dataArray = responseJson;
            }
            
            List<Map<String, Object>> result = new ArrayList<>();
            if (dataArray.isArray()) {
                for (JsonNode item : dataArray) {
                    Map<String, Object> record = objectMapper.convertValue(item, Map.class);
                    result.add(record);
                }
            } else {
                Map<String, Object> record = objectMapper.convertValue(dataArray, Map.class);
                result.add(record);
            }
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Erreur parsing réponse PrestaShop: " + e.getMessage(), e);
        }
    }
    
    /**
     * Parsing des réponses Magento
     */
    private List<Map<String, Object>> parseMagentoResponse(String responseBody) {
        try {
            JsonNode responseJson = objectMapper.readTree(responseBody);
            JsonNode dataArray = responseJson.get("items");
            if (dataArray == null) {
                dataArray = responseJson;
            }
            
            List<Map<String, Object>> result = new ArrayList<>();
            if (dataArray.isArray()) {
                for (JsonNode item : dataArray) {
                    Map<String, Object> record = objectMapper.convertValue(item, Map.class);
                    result.add(record);
                }
            } else {
                Map<String, Object> record = objectMapper.convertValue(dataArray, Map.class);
                result.add(record);
            }
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Erreur parsing réponse Magento: " + e.getMessage(), e);
        }
    }
    
    /**
     * Extraction depuis une API REST générique
     */
    private List<Map<String, Object>> extractFromRestAPI(ApplicationOpenSourceModule appModule, JsonNode config) {
        try {
            String baseUrl = config.get("base_url").asText();
            String endpoint = config.get("endpoints").get("get_users").asText("/users");
            String url = baseUrl + endpoint;
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // Gestion de l'authentification JWT
            String authType = config.get("auth_type").asText("NONE");
            if ("JWT".equals(authType)) {
                String token = getJWTToken(config);
                headers.set("Authorization", "Bearer " + token);
            }
            
            HttpEntity<String> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                return parseRestAPIResponse(response.getBody());
            } else {
                throw new RuntimeException("Erreur API REST: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur extraction REST API: " + e.getMessage(), e);
        }
    }
    
    /**
     * Obtient un token JWT pour l'authentification
     */
    private String getJWTToken(JsonNode config) {
        try {
            String baseUrl = config.get("base_url").asText();
            String authEndpoint = config.get("auth_endpoint").asText("/api/auth/signin");
            String username = config.get("username").asText();
            String password = config.get("password").asText();
            
            String url = baseUrl + authEndpoint;
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            Map<String, String> authRequest = new HashMap<>();
            authRequest.put("username", username);
            authRequest.put("password", password);
            
            HttpEntity<Map<String, String>> request = new HttpEntity<>(authRequest, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return (String) response.getBody().get("accessToken");
            } else {
                throw new RuntimeException("Erreur authentification JWT: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur obtention token JWT: " + e.getMessage(), e);
        }
    }
    
    /**
     * Parsing des réponses API REST génériques
     */
    private List<Map<String, Object>> parseRestAPIResponse(String responseBody) {
        try {
            JsonNode responseJson = objectMapper.readTree(responseBody);
            List<Map<String, Object>> result = new ArrayList<>();
            
            if (responseJson.isArray()) {
                for (JsonNode item : responseJson) {
                    Map<String, Object> record = objectMapper.convertValue(item, Map.class);
                    result.add(record);
                }
            } else {
                Map<String, Object> record = objectMapper.convertValue(responseJson, Map.class);
                result.add(record);
            }
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Erreur parsing réponse REST API: " + e.getMessage(), e);
        }
    }
    
    /**
     * Insertion de données vers une API REST générique
     */
    private IntegrationResult insertToRestAPI(ApplicationOpenSourceModule appModule, JsonNode config, List<Map<String, Object>> data) {
        try {
            String baseUrl = config.get("base_url").asText();
            String endpoint = config.get("endpoints").get("create_user").asText("/users");
            String url = baseUrl + endpoint;
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            int successCount = 0;
            int errorCount = 0;
            List<String> errors = new ArrayList<>();
            
            for (Map<String, Object> record : data) {
                try {
                    HttpEntity<Map<String, Object>> request = new HttpEntity<>(record, headers);
                    ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
                    
                    if (response.getStatusCode().is2xxSuccessful()) {
                        successCount++;
                    } else {
                        errorCount++;
                        errors.add("Erreur insertion REST API: " + response.getStatusCode());
                    }
                } catch (Exception e) {
                    errorCount++;
                    errors.add("Erreur insertion REST API: " + e.getMessage());
                }
            }
            
            return new IntegrationResult(successCount, errorCount, errors);
        } catch (Exception e) {
            return new IntegrationResult(0, data.size(), Arrays.asList(e.getMessage()));
        }
    }
}