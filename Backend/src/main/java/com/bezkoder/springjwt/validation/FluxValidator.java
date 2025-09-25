package com.bezkoder.springjwt.validation;

import com.bezkoder.springjwt.exception.ValidationException;
import com.bezkoder.springjwt.models.Flux;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Validateur pour les flux
 */
@Component
public class FluxValidator {
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Valide un flux avant sauvegarde
     */
    public void validateFlux(Flux flux) {
        List<String> errors = new ArrayList<>();
        
        // Validation du nom
        if (flux.getNomFlux() == null || flux.getNomFlux().trim().isEmpty()) {
            errors.add("Le nom du flux est obligatoire");
        }
        
        // Validation du type
        if (flux.getTypeFlux() == null || flux.getTypeFlux().trim().isEmpty()) {
            errors.add("Le type de flux est obligatoire");
        }
        
        // Validation des modules source et destination
        validateSourceDestination(flux, errors);
        
        // Validation de la configuration de transformation
        if (flux.getTransformationConfig() != null && !flux.getTransformationConfig().trim().isEmpty()) {
            validateTransformationConfig(flux.getTransformationConfig(), errors);
        }
        
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
    
    /**
     * Valide les modules source et destination
     */
    private void validateSourceDestination(Flux flux, List<String> errors) {
        boolean hasSource = flux.getSourceErpModule() != null || flux.getSourceAppModule() != null;
        boolean hasDestination = flux.getDestinationErpModule() != null || flux.getDestinationAppModule() != null;
        
        if (!hasSource) {
            errors.add("Un module source (ERP ou Application) est obligatoire");
        }
        
        if (!hasDestination) {
            errors.add("Un module destination (ERP ou Application) est obligatoire");
        }
        
        // Vérifier qu'on n'a pas les deux types de modules source
        if (flux.getSourceErpModule() != null && flux.getSourceAppModule() != null) {
            errors.add("Un flux ne peut avoir qu'un seul module source");
        }
        
        // Vérifier qu'on n'a pas les deux types de modules destination
        if (flux.getDestinationErpModule() != null && flux.getDestinationAppModule() != null) {
            errors.add("Un flux ne peut avoir qu'un seul module destination");
        }
    }
    
    /**
     * Valide la configuration de transformation
     */
    private void validateTransformationConfig(String transformationConfig, List<String> errors) {
        try {
            JsonNode config = objectMapper.readTree(transformationConfig);
            
            if (config.has("mapping")) {
                JsonNode mapping = config.get("mapping");
                if (!mapping.isObject()) {
                    errors.add("Le mapping doit être un objet JSON");
                }
            }
            
            if (config.has("rules")) {
                JsonNode rules = config.get("rules");
                if (!rules.isArray()) {
                    errors.add("Les règles de transformation doivent être un tableau JSON");
                } else {
                    for (int i = 0; i < rules.size(); i++) {
                        JsonNode rule = rules.get(i);
                        validateTransformationRule(rule, i, errors);
                    }
                }
            }
            
        } catch (Exception e) {
            errors.add("Configuration de transformation JSON invalide: " + e.getMessage());
        }
    }
    
    /**
     * Valide une règle de transformation
     */
    private void validateTransformationRule(JsonNode rule, int index, List<String> errors) {
        if (!rule.has("field")) {
            errors.add("Règle " + index + ": le champ 'field' est obligatoire");
        }
        
        if (!rule.has("operation")) {
            errors.add("Règle " + index + ": l'opération est obligatoire");
        } else {
            String operation = rule.get("operation").asText();
            validateOperation(operation, rule, index, errors);
        }
    }
    
    /**
     * Valide une opération de transformation
     */
    private void validateOperation(String operation, JsonNode rule, int index, List<String> errors) {
        switch (operation) {
            case "map" -> {
                if (!rule.has("target_field")) {
                    errors.add("Règle " + index + ": target_field est obligatoire pour l'opération 'map'");
                }
            }
            case "format_date" -> {
                if (!rule.has("format")) {
                    errors.add("Règle " + index + ": format est obligatoire pour l'opération 'format_date'");
                }
            }
            case "calculate" -> {
                if (!rule.has("formula")) {
                    errors.add("Règle " + index + ": formula est obligatoire pour l'opération 'calculate'");
                }
            }
            case "conditional" -> {
                if (!rule.has("condition") || !rule.has("true_value") || !rule.has("false_value")) {
                    errors.add("Règle " + index + ": condition, true_value et false_value sont obligatoires pour l'opération 'conditional'");
                }
            }
            case "spel_expression" -> {
                if (!rule.has("expression")) {
                    errors.add("Règle " + index + ": expression est obligatoire pour l'opération 'spel_expression'");
                }
            }
        }
    }
}
