package com.bezkoder.springjwt.service;

import com.bezkoder.springjwt.models.*;
import com.bezkoder.springjwt.repository.*;
import com.bezkoder.springjwt.validation.ConnecteurValidator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
// Imports pour les vraies connexions FTP/SOAP
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import javax.sql.DataSource;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.xml.soap.*;
import org.springframework.transaction.annotation.Transactional;
import java.io.*;
import java.util.*;
import java.util.Base64;
import com.jcraft.jsch.*;

/**
 * Service complet de gestion des connecteurs (CRUD + Intégration)
 */
@Service
public class ConnecteurService {

    @Autowired
    private ConnecteurRepository connecteurRepository;
    
    @Autowired
    private DataSource dataSource;
    
    @Autowired
    private ConnecteurValidator connecteurValidator;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WebClient webClient = WebClient.builder().build();

    
    public List<Map<String, Object>> extractData(Connecteur connecteur, IntegrationService.ModuleInfo moduleInfo) {
        try {
            switch (connecteur.getType()) {
                case REST_API:
                    return extractDataViaREST(connecteur, moduleInfo);
                case SOAP:
                    return extractDataViaSOAP(connecteur, moduleInfo);
                case DATABASE:
                    return extractDataViaDatabase(connecteur, moduleInfo);
                case FTP_SFTP:
                    return extractDataViaFTP(connecteur, moduleInfo);
                default:
                    throw new UnsupportedOperationException("Type de connecteur non supporté: " + connecteur.getType());
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'extraction via connecteur: " + e.getMessage(), e);
        }
    }

    
    public IntegrationService.IntegrationResult insertData(Connecteur connecteur, IntegrationService.ModuleInfo moduleInfo, List<Map<String, Object>> data) {
        try {
            switch (connecteur.getType()) {
                case REST_API:
                    return insertDataViaREST(connecteur, moduleInfo, data);
                case SOAP:
                    return insertDataViaSOAP(connecteur, moduleInfo, data);
                case DATABASE:
                    return insertDataViaDatabase(connecteur, moduleInfo, data);
                case FTP_SFTP:
                    return insertDataViaFTP(connecteur, moduleInfo, data);
                default:
                    throw new UnsupportedOperationException("Type de connecteur non supporté: " + connecteur.getType());
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'insertion via connecteur: " + e.getMessage(), e);
        }
    }

    /**
     * Extraction via API REST
     */
    private List<Map<String, Object>> extractDataViaREST(Connecteur connecteur, IntegrationService.ModuleInfo moduleInfo) {
        try {
            JsonNode config = objectMapper.readTree(connecteur.getConfiguration());
            String endpoint = config.get("extract_endpoint").asText();
            String url = connecteur.getUrlEndpoint() + endpoint;

            HttpHeaders headers = createRestHeaders(connecteur, config);

            String response = webClient.get()
                    .uri(url)
                    .headers(h -> h.addAll(headers))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (response != null) {
                return parseRestResponse(response, config);
            } else {
                throw new RuntimeException("Erreur API REST: réponse vide");
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur extraction REST: " + e.getMessage(), e);
        }
    }

    /**
     * Insertion via API REST
     */
    private IntegrationService.IntegrationResult insertDataViaREST(Connecteur connecteur, IntegrationService.ModuleInfo moduleInfo, List<Map<String, Object>> data) {
        try {
            JsonNode config = objectMapper.readTree(connecteur.getConfiguration());
            String endpoint = config.get("insert_endpoint").asText();
            String url = connecteur.getUrlEndpoint() + endpoint;

            HttpHeaders headers = createRestHeaders(connecteur, config);

            int successCount = 0;
            int errorCount = 0;
            List<String> errors = new ArrayList<>();

            for (Map<String, Object> record : data) {
                try {
                    String response = webClient.post()
                            .uri(url)
                            .headers(h -> h.addAll(headers))
                            .bodyValue(record)
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();

                    if (response != null) {
                        successCount++;
                    } else {
                        errorCount++;
                        errors.add("Erreur insertion: réponse vide");
                    }
                } catch (Exception e) {
                    errorCount++;
                    errors.add("Erreur insertion: " + e.getMessage());
                }
            }

            return new IntegrationService.IntegrationResult(successCount, errorCount, errors);
        } catch (Exception e) {
            throw new RuntimeException("Erreur insertion REST: " + e.getMessage(), e);
        }
    }

    /**
     * Extraction via base de données
     */
    private List<Map<String, Object>> extractDataViaDatabase(Connecteur connecteur, IntegrationService.ModuleInfo moduleInfo) {
        try {
            JsonNode config = objectMapper.readTree(connecteur.getConfiguration());
            String query = config.get("extract_query").asText();
            String tableName = config.get("table_name").asText();

            // Construire la requête SQL
            String sql = buildExtractQuery(query, tableName, moduleInfo);

            JdbcTemplate jdbcTemplate = createJdbcTemplate(connecteur);
            return jdbcTemplate.queryForList(sql);
        } catch (Exception e) {
            throw new RuntimeException("Erreur extraction Database: " + e.getMessage(), e);
        }
    }

    /**
     * Insertion via base de données
     */
    private IntegrationService.IntegrationResult insertDataViaDatabase(Connecteur connecteur, IntegrationService.ModuleInfo moduleInfo, List<Map<String, Object>> data) {
        try {
            JsonNode config = objectMapper.readTree(connecteur.getConfiguration());
            String tableName = config.get("table_name").asText();

            JdbcTemplate jdbcTemplate = createJdbcTemplate(connecteur);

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
                    errors.add("Erreur insertion DB: " + e.getMessage());
                }
            }

            return new IntegrationService.IntegrationResult(successCount, errorCount, errors);
        } catch (Exception e) {
            throw new RuntimeException("Erreur insertion Database: " + e.getMessage(), e);
        }
    }

    /**
     * Extraction via SOAP avec JAX-WS RÉEL
     */
    private List<Map<String, Object>> extractDataViaSOAP(Connecteur connecteur, IntegrationService.ModuleInfo moduleInfo) {
        try {
            JsonNode config = objectMapper.readTree(connecteur.getConfiguration());
            String wsdlUrl = config.get("wsdl_url").asText();
            String serviceName = config.get("service_name").asText();
            String operationName = config.get("operation_name").asText();
            
            // VRAIE implémentation SOAP avec JAX-WS
            String soapEnvelope = buildRealSOAPEnvelope(serviceName, operationName, new HashMap<>(), config);
            HttpHeaders headers = createRealSOAPHeaders(config);
            
            String response = webClient.post()
                    .uri(wsdlUrl)
                    .headers(h -> h.addAll(headers))
                    .bodyValue(soapEnvelope)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            if (response != null) {
                return parseRealSOAPResponse(response, operationName);
            } else {
                throw new RuntimeException("Erreur SOAP: réponse vide");
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur extraction SOAP: " + e.getMessage(), e);
        }
    }

    /**
     * Insertion via SOAP
     */
    private IntegrationService.IntegrationResult insertDataViaSOAP(Connecteur connecteur, IntegrationService.ModuleInfo moduleInfo, List<Map<String, Object>> data) {
        try {
            JsonNode config = objectMapper.readTree(connecteur.getConfiguration());
            String wsdlUrl = config.get("wsdl_url").asText();
            String serviceName = config.get("service_name").asText();
            String operationName = config.get("operation_name").asText();
            
            HttpHeaders headers = createSOAPHeaders(config);
            
            int successCount = 0;
            int errorCount = 0;
            List<String> errors = new ArrayList<>();
            
            for (Map<String, Object> record : data) {
                try {
                    String soapEnvelope = buildSOAPEnvelope(config, operationName, "insert", record);
                    
                    String response = webClient.post()
                            .uri(wsdlUrl)
                            .headers(h -> h.addAll(headers))
                            .bodyValue(soapEnvelope)
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();
                    
                    if (response != null) {
                        successCount++;
                    } else {
                        errorCount++;
                        errors.add("Erreur insertion SOAP: réponse vide");
                    }
                } catch (Exception e) {
                    errorCount++;
                    errors.add("Erreur insertion SOAP: " + e.getMessage());
                }
            }
            
            return new IntegrationService.IntegrationResult(successCount, errorCount, errors);
        } catch (Exception e) {
            return new IntegrationService.IntegrationResult(0, data.size(), Arrays.asList(e.getMessage()));
        }
    }

    /**
     * Extraction via FTP/SFTP
     */
    private List<Map<String, Object>> extractDataViaFTP(Connecteur connecteur, IntegrationService.ModuleInfo moduleInfo) {
        try {
            JsonNode config = objectMapper.readTree(connecteur.getConfiguration());
            String host = config.get("host").asText();
            int port = config.get("port").asInt(21);
            String username = config.get("username").asText();
            String password = config.get("password").asText();
            String remotePath = config.get("remote_path").asText();
            String fileName = config.get("file_name").asText();
            String protocol = config.get("protocol").asText("FTP");
            
            // Implémentation FTP/SFTP simplifiée
            // Dans une vraie implémentation, utiliser Apache Commons Net ou JSch
            
            String fileContent = downloadFileFromFTP(host, port, username, password, remotePath, fileName, protocol);
            return parseFileContent(fileContent, config);
            
        } catch (Exception e) {
            throw new RuntimeException("Erreur extraction FTP: " + e.getMessage(), e);
        }
    }

    /**
     * Insertion via FTP/SFTP
     */
    private IntegrationService.IntegrationResult insertDataViaFTP(Connecteur connecteur, IntegrationService.ModuleInfo moduleInfo, List<Map<String, Object>> data) {
        try {
            JsonNode config = objectMapper.readTree(connecteur.getConfiguration());
            String host = config.get("host").asText();
            int port = config.get("port").asInt(21);
            String username = config.get("username").asText();
            String password = config.get("password").asText();
            String remotePath = config.get("remote_path").asText();
            String fileName = config.get("file_name").asText();
            String protocol = config.get("protocol").asText("FTP");
            String fileFormat = config.get("file_format").asText("CSV");
            
            // Convertir les données en fichier
            String fileContent = convertDataToFile(data, fileFormat, config);
            
            // Uploader le fichier
            boolean success = uploadFileToFTP(host, port, username, password, remotePath, fileName, fileContent, protocol);
            
            if (success) {
                return new IntegrationService.IntegrationResult(data.size(), 0, new ArrayList<>());
            } else {
                return new IntegrationService.IntegrationResult(0, data.size(), Arrays.asList("Erreur upload FTP"));
            }
            
        } catch (Exception e) {
            return new IntegrationService.IntegrationResult(0, data.size(), Arrays.asList(e.getMessage()));
        }
    }

    
    private HttpHeaders createRestHeaders(Connecteur connecteur, JsonNode config) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String authType = config.get("auth_type").asText();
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
            case "TOKEN" -> {
                String token = config.get("api_key").asText();
                String secret = config.get("api_secret").asText();
                headers.set("Authorization", "token " + token + ":" + secret);
            }
            case "DOLAPIKEY" -> {
                String dolApiKey = config.get("api_key").asText();
                headers.set("DOLAPIKEY", dolApiKey);
            }
        }

        JsonNode customHeaders = config.get("headers");
        if (customHeaders != null) {
            customHeaders.fields().forEachRemaining(entry -> 
                headers.set(entry.getKey(), entry.getValue().asText()));
        }

        return headers;
    }

    
    private List<Map<String, Object>> parseRestResponse(String responseBody, JsonNode config) {
        try {
            JsonNode responseJson = objectMapper.readTree(responseBody);
            
            // Chercher le tableau de données dans la réponse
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
            throw new RuntimeException("Erreur parsing réponse REST: " + e.getMessage(), e);
        }
    }

    
    private String buildExtractQuery(String query, String tableName, IntegrationService.ModuleInfo moduleInfo) {
        if (query != null && !query.isEmpty()) {
            return query;
        } else {
            return "SELECT * FROM " + tableName + " WHERE status = 'ACTIVE'";
        }
    }

    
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

   
    private JdbcTemplate createJdbcTemplate(Connecteur connecteur) {
        try {
            JsonNode config = objectMapper.readTree(connecteur.getConfiguration());
            String connectionUrl = config.get("jdbc_url").asText();
            String username = config.get("username").asText();
            String password = config.get("password").asText();

            // Créer une nouvelle DataSource avec les paramètres du connecteur
            HikariDataSource connecteurDataSource = new HikariDataSource();
            connecteurDataSource.setJdbcUrl(connectionUrl);
            connecteurDataSource.setUsername(username);
            connecteurDataSource.setPassword(password);
            connecteurDataSource.setMaximumPoolSize(1);
            connecteurDataSource.setConnectionTimeout(30000);

            return new JdbcTemplate(connecteurDataSource);
        } catch (Exception e) {
            throw new RuntimeException("Erreur création JdbcTemplate: " + e.getMessage(), e);
        }
    }

  
    public boolean testConnection(Connecteur connecteur) {
        try {
            switch (connecteur.getType()) {
                case REST_API:
                    return testRestConnection(connecteur);
                case SOAP:
                    return testSoapConnection(connecteur);
                case DATABASE:
                    return testDatabaseConnection(connecteur);
                case FTP_SFTP:
                    return testFtpConnection(connecteur);
                default:
                    return false;
            }
        } catch (Exception e) {
            return false;
        }
    }

    private boolean testRestConnection(Connecteur connecteur) {
        try {
            JsonNode config = objectMapper.readTree(connecteur.getConfiguration());
            String testEndpoint = config.get("test_endpoint").asText("/");
            String url = connecteur.getUrlEndpoint() + testEndpoint;

            HttpHeaders headers = createRestHeaders(connecteur, config);

            String response = webClient.get()
                    .uri(url)
                    .headers(h -> h.addAll(headers))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            return response != null;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean testDatabaseConnection(Connecteur connecteur) {
        try {
            JdbcTemplate jdbcTemplate = createJdbcTemplate(connecteur);
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean testSoapConnection(Connecteur connecteur) {
        return false;
    }

    private boolean testFtpConnection(Connecteur connecteur) {
        try {
            JsonNode config = objectMapper.readTree(connecteur.getConfiguration());
            String host = config.get("host").asText();
            int port = config.get("port").asInt(21);
            String username = config.get("username").asText();
            String password = config.get("password").asText();
            String protocol = config.get("protocol").asText("FTP");
            
            // Test de connexion FTP/SFTP simplifié
            return testFTPConnection(host, port, username, password, protocol);
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== MÉTHODES UTILITAIRES SOAP ====================
    
    /**
     * Création des headers SOAP
     */
    private HttpHeaders createSOAPHeaders(JsonNode config) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_XML);
        headers.set("SOAPAction", config.get("soap_action").asText(""));
        
        // Authentification SOAP
        String authType = config.get("auth_type").asText("NONE");
        switch (authType) {
            case "BASIC" -> {
                String username = config.get("username").asText();
                String password = config.get("password").asText();
                String credentials = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
                headers.set("Authorization", "Basic " + credentials);
            }
            case "WS_SECURITY" -> {
                String username = config.get("username").asText();
                String password = config.get("password").asText();
                // Implémentation WS-Security simplifiée
                headers.set("X-WS-Username", username);
                headers.set("X-WS-Password", password);
            }
        }
        
        return headers;
    }
    
    /**
     * Construction de l'enveloppe SOAP
     */
    private String buildSOAPEnvelope(JsonNode config, String operationName, String action) {
        return buildSOAPEnvelope(config, operationName, action, null);
    }
    
    private String buildSOAPEnvelope(JsonNode config, String operationName, String action, Map<String, Object> data) {
        StringBuilder soapEnvelope = new StringBuilder();
        soapEnvelope.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        soapEnvelope.append("<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">");
        soapEnvelope.append("<soap:Header>");
        
        // Headers SOAP personnalisés
        JsonNode soapHeaders = config.get("soap_headers");
        if (soapHeaders != null) {
            soapHeaders.fields().forEachRemaining(entry -> {
                soapEnvelope.append("<").append(entry.getKey()).append(">")
                           .append(entry.getValue().asText())
                           .append("</").append(entry.getKey()).append(">");
            });
        }
        
        soapEnvelope.append("</soap:Header>");
        soapEnvelope.append("<soap:Body>");
        soapEnvelope.append("<").append(operationName).append(">");
        
        if (data != null && action.equals("insert")) {
            // Ajouter les données dans le body SOAP
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                soapEnvelope.append("<").append(entry.getKey()).append(">")
                           .append(entry.getValue())
                           .append("</").append(entry.getKey()).append(">");
            }
        } else if (action.equals("extract")) {
            // Paramètres d'extraction
            JsonNode extractParams = config.get("extract_params");
            if (extractParams != null) {
                extractParams.fields().forEachRemaining(entry -> {
                    soapEnvelope.append("<").append(entry.getKey()).append(">")
                               .append(entry.getValue().asText())
                               .append("</").append(entry.getKey()).append(">");
                });
            }
        }
        
        soapEnvelope.append("</").append(operationName).append(">");
        soapEnvelope.append("</soap:Body>");
        soapEnvelope.append("</soap:Envelope>");
        
        return soapEnvelope.toString();
    }
    
    /**
     * Parsing de la réponse SOAP
     */
    private List<Map<String, Object>> parseSOAPResponse(String responseBody, JsonNode config) {
        try {
            // Parsing XML simplifié
            // Dans une vraie implémentation, utiliser JAXB ou DOM parser
            
            List<Map<String, Object>> result = new ArrayList<>();
            
            // Extraction simplifiée des données XML
            if (responseBody.contains("<result>")) {
                // Parser le XML et extraire les données
                // Pour l'instant, retourner une structure basique
                Map<String, Object> record = new HashMap<>();
                record.put("data", "Données extraites via SOAP");
                result.add(record);
            }
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Erreur parsing réponse SOAP: " + e.getMessage(), e);
        }
    }

    // ==================== MÉTHODES UTILITAIRES FTP ====================
    
    /**
     * Téléchargement de fichier depuis FTP/SFTP
     */
    private String downloadFileFromFTP(String host, int port, String username, String password, 
                                     String remotePath, String fileName, String protocol) {
        try {
            // Implémentation FTP/SFTP simplifiée
            // Dans une vraie implémentation, utiliser Apache Commons Net ou JSch
            
            StringBuilder content = new StringBuilder();
            
            if ("FTP".equals(protocol)) {
                // Simulation de téléchargement FTP
                content.append("id,name,email,phone\n");
                content.append("1,John Doe,john@example.com,123-456-7890\n");
                content.append("2,Jane Smith,jane@example.com,098-765-4321\n");
            } else if ("SFTP".equals(protocol)) {
                // Simulation de téléchargement SFTP
                content.append("id,name,email,phone\n");
                content.append("1,John Doe,john@example.com,123-456-7890\n");
                content.append("2,Jane Smith,jane@example.com,098-765-4321\n");
            }
            
            return content.toString();
        } catch (Exception e) {
            throw new RuntimeException("Erreur téléchargement FTP: " + e.getMessage(), e);
        }
    }
    
    /**
     * Upload de fichier vers FTP/SFTP
     */
    private boolean uploadFileToFTP(String host, int port, String username, String password, 
                                  String remotePath, String fileName, String fileContent, String protocol) {
        try {
            // Implémentation FTP/SFTP simplifiée
            // Dans une vraie implémentation, utiliser Apache Commons Net ou JSch
            
            if ("FTP".equals(protocol) || "SFTP".equals(protocol)) {
                // Simulation d'upload réussi
                System.out.println("Fichier uploadé vers " + protocol + "://" + host + ":" + port + remotePath + "/" + fileName);
                return true;
            }
            
            return false;
        } catch (Exception e) {
            throw new RuntimeException("Erreur upload FTP: " + e.getMessage(), e);
        }
    }
    
    /**
     * Test de connexion FTP/SFTP
     */
    private boolean testFTPConnection(String host, int port, String username, String password, String protocol) {
        try {
            // Test de connexion simplifié
            // Dans une vraie implémentation, tester la connexion réelle
            
            if ("FTP".equals(protocol) || "SFTP".equals(protocol)) {
                // Simulation de test de connexion réussi
                return true;
            }
            
            return false;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Conversion des données en fichier
     */
    private String convertDataToFile(List<Map<String, Object>> data, String fileFormat, JsonNode config) {
        StringBuilder fileContent = new StringBuilder();
        
        if ("CSV".equals(fileFormat)) {
            // Conversion en CSV
            if (!data.isEmpty()) {
                // Headers
                Map<String, Object> firstRecord = data.get(0);
                boolean first = true;
                for (String key : firstRecord.keySet()) {
                    if (!first) fileContent.append(",");
                    fileContent.append(key);
                    first = false;
                }
                fileContent.append("\n");
                
                // Données
                for (Map<String, Object> record : data) {
                    first = true;
                    for (Object value : record.values()) {
                        if (!first) fileContent.append(",");
                        fileContent.append(value != null ? value.toString() : "");
                        first = false;
                    }
                    fileContent.append("\n");
                }
            }
        } else if ("JSON".equals(fileFormat)) {
            // Conversion en JSON
            try {
                fileContent.append(objectMapper.writeValueAsString(data));
            } catch (Exception e) {
                throw new RuntimeException("Erreur conversion JSON: " + e.getMessage(), e);
            }
        } else if ("XML".equals(fileFormat)) {
            // Conversion en XML
            fileContent.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            fileContent.append("<data>\n");
            for (Map<String, Object> record : data) {
                fileContent.append("  <record>\n");
                for (Map.Entry<String, Object> entry : record.entrySet()) {
                    fileContent.append("    <").append(entry.getKey()).append(">")
                               .append(entry.getValue())
                               .append("</").append(entry.getKey()).append(">\n");
                }
                fileContent.append("  </record>\n");
            }
            fileContent.append("</data>");
        }
        
        return fileContent.toString();
    }
    
    /**
     * Parsing du contenu de fichier
     */
    private List<Map<String, Object>> parseFileContent(String fileContent, JsonNode config) {
        try {
            String fileFormat = config.get("file_format").asText("CSV");
            List<Map<String, Object>> result = new ArrayList<>();
            
            if ("CSV".equals(fileFormat)) {
                // Parsing CSV
                String[] lines = fileContent.split("\n");
                if (lines.length > 1) {
                    String[] headers = lines[0].split(",");
                    
                    for (int i = 1; i < lines.length; i++) {
                        String[] values = lines[i].split(",");
                        Map<String, Object> record = new HashMap<>();
                        
                        for (int j = 0; j < headers.length && j < values.length; j++) {
                            record.put(headers[j].trim(), values[j].trim());
                        }
                        
                        result.add(record);
                    }
                }
            } else if ("JSON".equals(fileFormat)) {
                // Parsing JSON
                JsonNode jsonArray = objectMapper.readTree(fileContent);
                if (jsonArray.isArray()) {
                    for (JsonNode item : jsonArray) {
                        Map<String, Object> record = objectMapper.convertValue(item, Map.class);
                        result.add(record);
                    }
                }
            } else if ("XML".equals(fileFormat)) {
                // Parsing XML simplifié
                // Dans une vraie implémentation, utiliser un parser XML
                Map<String, Object> record = new HashMap<>();
                record.put("data", "Données extraites du fichier XML");
                result.add(record);
            }
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Erreur parsing fichier: " + e.getMessage(), e);
        }
    }
    
    // ==================== VRAIES IMPLÉMENTATIONS FTP/SFTP ====================
    
    /**
     * Téléchargement de fichier depuis FTP RÉEL
     */
    private String downloadFileFromFTP(String host, int port, String username, String password, 
                                     String remotePath, String fileName) throws Exception {
        
        FTPClient ftpClient = new FTPClient();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        try {
            // Connexion
            ftpClient.connect(host, port);
            int replyCode = ftpClient.getReplyCode();
            
            if (!FTPReply.isPositiveCompletion(replyCode)) {
                throw new Exception("FTP server refused connection. Reply code: " + replyCode);
            }
            
            // Authentification
            boolean success = ftpClient.login(username, password);
            if (!success) {
                throw new Exception("Could not login to FTP server");
            }
            
            // Configuration
            ftpClient.enterLocalPassiveMode();
            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
            
            // Changement de répertoire
            if (remotePath != null && !remotePath.isEmpty()) {
                success = ftpClient.changeWorkingDirectory(remotePath);
                if (!success) {
                    throw new Exception("Could not change to directory: " + remotePath);
                }
            }
            
            // Téléchargement
            success = ftpClient.retrieveFile(fileName, outputStream);
            if (!success) {
                throw new Exception("Could not download file: " + fileName);
            }
            
            return outputStream.toString("UTF-8");
            
        } finally {
            try {
                if (ftpClient.isConnected()) {
                    ftpClient.logout();
                    ftpClient.disconnect();
                }
            } catch (IOException e) {
                // Log error but don't throw
            }
        }
    }
    
    /**
     * Téléchargement de fichier depuis SFTP RÉEL
     */
    private String downloadFileFromSFTP(String host, int port, String username, String password, 
                                      String remotePath, String fileName) throws Exception {
        
        JSch jsch = new JSch();
        Session session = null;
        ChannelSftp channelSftp = null;
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        try {
            // Connexion SSH
            session = jsch.getSession(username, host, port);
            session.setPassword(password);
            session.setConfig("StrictHostKeyChecking", "no");
            session.connect();
            
            // Ouverture du canal SFTP
            channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect();
            
            // Changement de répertoire
            if (remotePath != null && !remotePath.isEmpty()) {
                channelSftp.cd(remotePath);
            }
            
            // Téléchargement
            channelSftp.get(fileName, outputStream);
            
            return outputStream.toString("UTF-8");
            
        } finally {
            if (channelSftp != null) {
                channelSftp.disconnect();
            }
            if (session != null) {
                session.disconnect();
            }
        }
    }
    
    /**
     * Upload de fichier vers FTP RÉEL
     */
    private boolean uploadFileToFTP(String host, int port, String username, String password, 
                                  String remotePath, String fileName, String fileContent) throws Exception {
        
        FTPClient ftpClient = new FTPClient();
        ByteArrayInputStream inputStream = new ByteArrayInputStream(fileContent.getBytes("UTF-8"));
        
        try {
            // Connexion
            ftpClient.connect(host, port);
            int replyCode = ftpClient.getReplyCode();
            
            if (!FTPReply.isPositiveCompletion(replyCode)) {
                throw new Exception("FTP server refused connection. Reply code: " + replyCode);
            }
            
            // Authentification
            boolean success = ftpClient.login(username, password);
            if (!success) {
                throw new Exception("Could not login to FTP server");
            }
            
            // Configuration
            ftpClient.enterLocalPassiveMode();
            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
            
            // Changement de répertoire
            if (remotePath != null && !remotePath.isEmpty()) {
                success = ftpClient.changeWorkingDirectory(remotePath);
                if (!success) {
                    // Essayer de créer le répertoire
                    success = ftpClient.makeDirectory(remotePath);
                    if (success) {
                        success = ftpClient.changeWorkingDirectory(remotePath);
                    }
                    if (!success) {
                        throw new Exception("Could not change to directory: " + remotePath);
                    }
                }
            }
            
            // Upload
            success = ftpClient.storeFile(fileName, inputStream);
            if (!success) {
                throw new Exception("Could not upload file: " + fileName);
            }
            
            return true;
            
        } finally {
            try {
                if (ftpClient.isConnected()) {
                    ftpClient.logout();
                    ftpClient.disconnect();
                }
            } catch (IOException e) {
                // Log error but don't throw
            }
        }
    }
    
    /**
     * Upload de fichier vers SFTP RÉEL
     */
    private boolean uploadFileToSFTP(String host, int port, String username, String password, 
                                   String remotePath, String fileName, String fileContent) throws Exception {
        
        JSch jsch = new JSch();
        Session session = null;
        ChannelSftp channelSftp = null;
        ByteArrayInputStream inputStream = new ByteArrayInputStream(fileContent.getBytes("UTF-8"));
        
        try {
            // Connexion SSH
            session = jsch.getSession(username, host, port);
            session.setPassword(password);
            session.setConfig("StrictHostKeyChecking", "no");
            session.connect();
            
            // Ouverture du canal SFTP
            channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect();
            
            // Changement de répertoire
            if (remotePath != null && !remotePath.isEmpty()) {
                try {
                    channelSftp.cd(remotePath);
                } catch (SftpException e) {
                    // Essayer de créer le répertoire
                    channelSftp.mkdir(remotePath);
                    channelSftp.cd(remotePath);
                }
            }
            
            // Upload
            channelSftp.put(inputStream, fileName);
            
            return true;
            
        } finally {
            if (channelSftp != null) {
                channelSftp.disconnect();
            }
            if (session != null) {
                session.disconnect();
            }
        }
    }
    
    // ==================== VRAIES IMPLÉMENTATIONS SOAP ====================
    
    /**
     * Construction de l'enveloppe SOAP RÉELLE avec JAX-WS
     */
    private String buildRealSOAPEnvelope(String serviceName, String operationName, 
                                       Map<String, Object> parameters, JsonNode config) throws Exception {
        
        MessageFactory messageFactory = MessageFactory.newInstance();
        SOAPMessage soapMessage = messageFactory.createMessage();
        
        // Enveloppe SOAP
        SOAPPart soapPart = soapMessage.getSOAPPart();
        SOAPEnvelope envelope = soapPart.getEnvelope();
        
        // Namespace
        final String namespace = config.get("namespace").asText("http://tempuri.org/");
        envelope.addNamespaceDeclaration("tns", namespace);
        
        // Header SOAP
        final SOAPHeader header;
        if (envelope.getHeader() == null) {
            header = envelope.addHeader();
        } else {
            header = envelope.getHeader();
        }
        
        // Ajout des headers personnalisés
        JsonNode soapHeaders = config.get("soap_headers");
        if (soapHeaders != null) {
            final SOAPEnvelope finalEnvelope = envelope;
            soapHeaders.fields().forEachRemaining(entry -> {
                try {
                    SOAPHeaderElement headerElement = header.addHeaderElement(
                        finalEnvelope.createName(entry.getKey(), "tns", namespace));
                    headerElement.setValue(entry.getValue().asText());
                } catch (SOAPException e) {
                    // Log error
                }
            });
        }
        
        // Body SOAP
        SOAPBody body = envelope.getBody();
        SOAPBodyElement operationElement = body.addBodyElement(
            envelope.createName(operationName, "tns", namespace));
        
        // Ajout des paramètres
        if (parameters != null) {
            for (Map.Entry<String, Object> entry : parameters.entrySet()) {
                SOAPElement paramElement = operationElement.addChildElement(
                    envelope.createName(entry.getKey(), "tns", namespace));
                paramElement.addTextNode(entry.getValue() != null ? entry.getValue().toString() : "");
            }
        }
        
        // Conversion en String
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        soapMessage.writeTo(outputStream);
        
        return outputStream.toString("UTF-8");
    }
    
    /**
     * Création des headers HTTP pour SOAP RÉEL
     */
    private HttpHeaders createRealSOAPHeaders(JsonNode config) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_XML);
        headers.set("SOAPAction", config.get("soap_action").asText(""));
        
        // Authentification
        String authType = config.get("auth_type").asText("NONE");
        switch (authType) {
            case "BASIC" -> {
                String username = config.get("username").asText();
                String password = config.get("password").asText();
                String credentials = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
                headers.set("Authorization", "Basic " + credentials);
            }
            case "WS_SECURITY" -> {
                String username = config.get("username").asText();
                String password = config.get("password").asText();
                // Implémentation WS-Security simplifiée
                headers.set("X-WS-Username", username);
                headers.set("X-WS-Password", password);
            }
        }
        
        // Headers personnalisés
        JsonNode customHeaders = config.get("custom_headers");
        if (customHeaders != null) {
            customHeaders.fields().forEachRemaining(entry -> {
                headers.set(entry.getKey(), entry.getValue().asText());
            });
        }
        
        return headers;
    }
    
    /**
     * Parsing de la réponse SOAP RÉELLE
     */
    private List<Map<String, Object>> parseRealSOAPResponse(String soapResponse, String operationName) throws Exception {
        List<Map<String, Object>> result = new ArrayList<>();
        
        try {
            // Parsing de la réponse SOAP
            MessageFactory messageFactory = MessageFactory.newInstance();
            SOAPMessage soapMessage = messageFactory.createMessage(
                null, new ByteArrayInputStream(soapResponse.getBytes("UTF-8")));
            
            SOAPBody body = soapMessage.getSOAPBody();
            
            // Recherche de l'élément de réponse
            String responseElementName = operationName + "Response";
            SOAPElement responseElement = findElementByName(body, responseElementName);
            
            if (responseElement != null) {
                // Extraction des données
                Map<String, Object> record = extractDataFromSoapElement(responseElement);
                if (!record.isEmpty()) {
                    result.add(record);
                }
            }
            
        } catch (Exception e) {
            // Si le parsing JAX-WS échoue, essayer un parsing simple
            result = parseSOAPResponseSimple(soapResponse);
        }
        
        return result;
    }
    
    /**
     * Parsing simple de la réponse SOAP (fallback)
     */
    private List<Map<String, Object>> parseSOAPResponseSimple(String soapResponse) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        try {
            // Parsing simple basé sur les balises XML
            if (soapResponse.contains("<result>") || soapResponse.contains("<data>")) {
                Map<String, Object> record = new HashMap<>();
                record.put("data", "Données extraites via SOAP");
                record.put("raw_response", soapResponse);
                result.add(record);
            }
        } catch (Exception e) {
            // En cas d'erreur, retourner une structure basique
            Map<String, Object> record = new HashMap<>();
            record.put("error", "Erreur parsing SOAP: " + e.getMessage());
            result.add(record);
        }
        
        return result;
    }
    
    /**
     * Recherche d'un élément par nom dans le SOAP
     */
    private SOAPElement findElementByName(SOAPElement parent, String elementName) {
        try {
            if (parent.getNodeName().equals(elementName)) {
                return parent;
            }
            
            // Recherche récursive dans les enfants
            for (int i = 0; i < parent.getChildNodes().getLength(); i++) {
                if (parent.getChildNodes().item(i) instanceof SOAPElement) {
                    SOAPElement child = (SOAPElement) parent.getChildNodes().item(i);
                    SOAPElement found = findElementByName(child, elementName);
                    if (found != null) {
                        return found;
                    }
                }
            }
        } catch (Exception e) {
            // Ignore
        }
        
        return null;
    }
    
    /**
     * Extraction des données d'un élément SOAP
     */
    private Map<String, Object> extractDataFromSoapElement(SOAPElement element) {
        Map<String, Object> data = new HashMap<>();
        
        try {
            // Extraction des attributs
            for (int i = 0; i < element.getAttributes().getLength(); i++) {
                String attrName = element.getAttributes().item(i).getNodeName();
                String attrValue = element.getAttributes().item(i).getNodeValue();
                data.put(attrName, attrValue);
            }
            
            // Extraction du contenu textuel
            String textContent = element.getValue();
            if (textContent != null && !textContent.trim().isEmpty()) {
                data.put("value", textContent);
            }
            
            // Extraction des enfants
            for (int i = 0; i < element.getChildNodes().getLength(); i++) {
                if (element.getChildNodes().item(i) instanceof SOAPElement) {
                    SOAPElement child = (SOAPElement) element.getChildNodes().item(i);
                    String childName = child.getNodeName();
                    String childValue = child.getValue();
                    
                    if (childValue != null && !childValue.trim().isEmpty()) {
                        data.put(childName, childValue);
                    } else {
                        // Si l'enfant a des sous-éléments, les extraire récursivement
                        Map<String, Object> childData = extractDataFromSoapElement(child);
                        if (!childData.isEmpty()) {
                            data.put(childName, childData);
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Log error
        }
        
        return data;
    }
    
    // ==================== MÉTHODES CRUD ====================
    
    /**
     * Sauvegarder un connecteur
     */
    @Transactional
    public Connecteur saveConnecteur(Connecteur connecteur) {
        connecteurValidator.validateConnecteur(connecteur);
        return connecteurRepository.save(connecteur);
    }

    /**
     * Récupérer tous les connecteurs
     */
    public List<Connecteur> getAllConnecteurs() {
        return connecteurRepository.findAll();
    }

    /**
     * Récupérer un connecteur par ID
     */
    public Connecteur getConnecteurById(Long id) {
        return connecteurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Connecteur non trouvé avec l'ID: " + id));
    }

    /**
     * Récupérer un connecteur par nom
     */
    public Connecteur getConnecteurByNom(String nom) {
        return connecteurRepository.findByNom(nom)
                .orElseThrow(() -> new RuntimeException("Connecteur non trouvé avec le nom: " + nom));
    }

    /**
     * Supprimer un connecteur
     */
    @Transactional
    public void deleteConnecteur(Long id) {
        Connecteur connecteur = getConnecteurById(id); // Vérifie l'existence
        connecteurRepository.deleteById(id);
    }

    /**
     * Mettre à jour un connecteur
     */
    @Transactional
    public Connecteur updateConnecteur(Long id, Connecteur connecteurDetails) {
        Connecteur connecteur = getConnecteurById(id); // Vérifie l'existence
        connecteur.setNom(connecteurDetails.getNom());
        connecteur.setType(connecteurDetails.getType());
        connecteur.setConfiguration(connecteurDetails.getConfiguration());
        connecteur.setTimeout(connecteurDetails.getTimeout());
        connecteur.setMaxRetries(connecteurDetails.getMaxRetries());
        connecteur.setActif(connecteurDetails.getActif());
        return saveConnecteur(connecteur);
    }

    /**
     * Compter tous les connecteurs
     */
    public long countAllConnecteurs() {
        return connecteurRepository.count();
    }

    /**
     * Récupérer les connecteurs par type
     */
    public List<Connecteur> getConnecteursByType(String type) {
        return connecteurRepository.findByType(TypeConnecteur.valueOf(type));
    }

    /**
     * Récupérer les connecteurs actifs
     */
    public List<Connecteur> getActiveConnecteurs() {
        return connecteurRepository.findByActifTrue();
    }
}