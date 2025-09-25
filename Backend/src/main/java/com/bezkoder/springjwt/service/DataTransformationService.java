package com.bezkoder.springjwt.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;
import java.util.Iterator;

/**
 * Service de transformation de données qui applique les règles de transformation
 * définies dans la configuration JSON avec support SpEL
 */
@Service
public class DataTransformationService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ExpressionParser parser = new SpelExpressionParser();

    /**
     * Transforme les données selon la configuration fournie
     * @param sourceData Données source à transformer
     * @param transformationConfig Configuration JSON de transformation
     * @return Données transformées
     */
    public List<Map<String, Object>> transformData(List<Map<String, Object>> sourceData, String transformationConfig) {
        try {
            JsonNode config = objectMapper.readTree(transformationConfig);
            
            List<Map<String, Object>> transformedData = new ArrayList<>();
            
            for (Map<String, Object> record : sourceData) {
                Map<String, Object> transformedRecord = new HashMap<>();
                
                applyFieldMapping(record, transformedRecord, config);
                
                applyTransformationRules(transformedRecord, config);
                
                if (validateTransformedData(transformedRecord, config)) {
                    transformedData.add(transformedRecord);
                }
            }
            
            return transformedData;
            
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la transformation des données: " + e.getMessage(), e);
        }
    }


    private void applyFieldMapping(Map<String, Object> sourceRecord, Map<String, Object> targetRecord, JsonNode config) {
        JsonNode mapping = config.get("mapping");
        if (mapping != null) {
            mapping.fields().forEachRemaining(entry -> {
                String sourceField = entry.getKey();
                String targetField = entry.getValue().asText();
                
                Object value = sourceRecord.get(sourceField);
                if (value != null) {
                    targetRecord.put(targetField, value);
                }
            });
        }
    }

    
    private void applyTransformationRules(Map<String, Object> record, JsonNode config) {
        JsonNode rules = config.get("transformation_rules");
        if (rules != null && rules.isArray()) {
            for (JsonNode rule : rules) {
                applyTransformationRule(record, rule);
            }
        }
    }

    
    private void applyTransformationRule(Map<String, Object> record, JsonNode rule) {
        String field = rule.get("field").asText();
        String operation = rule.get("operation").asText();
        JsonNode params = rule.get("params");

        Object currentValue = record.get(field);
        if (currentValue == null) {
            return;
        }

        Object transformedValue = switch (operation) {
            case "date_format" -> transformDateFormat(currentValue, params);
            case "value_mapping" -> transformValueMapping(currentValue, params);
            case "format_currency" -> transformCurrencyFormat(currentValue, params);
            case "calculate" -> transformCalculate(currentValue, params, record);
            case "string_operations" -> transformStringOperations(currentValue, params);
            case "numeric_operations" -> transformNumericOperations(currentValue, params);
            case "conditional" -> transformConditional(currentValue, params, record);
            case "spel_expression" -> transformWithSpEL(currentValue, params, record);
            default -> currentValue;
        };

        record.put(field, transformedValue);
    }

    
    private Object transformDateFormat(Object value, JsonNode params) {
        try {
            String fromFormat = params.get("from").asText();
            String toFormat = params.get("to").asText();
            
            SimpleDateFormat fromSdf = new SimpleDateFormat(fromFormat);
            SimpleDateFormat toSdf = new SimpleDateFormat(toFormat);
            
            Date date = fromSdf.parse(value.toString());
            return toSdf.format(date);
        } catch (Exception e) {
            return value;
        }
    }

    
    private Object transformValueMapping(Object value, JsonNode params) {
        JsonNode mapping = params.get("mapping");
        if (mapping != null) {
            JsonNode mappedValue = mapping.get(value.toString());
            if (mappedValue != null) {
                return mappedValue.asText();
            }
        }
        return value;
    }

   
    private Object transformCurrencyFormat(Object value, JsonNode params) {
        try {
            String currency = params.get("currency").asText();
            String locale = params.get("locale").asText();
            int decimalPlaces = params.get("decimal_places").asInt(2);
            
            double amount = Double.parseDouble(value.toString());
            return String.format("%.2f %s", amount, currency);
        } catch (Exception e) {
            return value;
        }
    }

    
    private Object transformCalculate(Object value, JsonNode params, Map<String, Object> record) {
        try {
            String formula = params.get("formula").asText();
            JsonNode variables = params.get("variables");
            
            String processedFormula = formula;
            if (variables != null) {
                Iterator<Map.Entry<String, JsonNode>> fields = variables.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> entry = fields.next();
                    String varName = entry.getKey();
                    String varValue = entry.getValue().asText();
                    processedFormula = processedFormula.replace("${" + varName + "}", varValue);
                }
            }
            
            for (Map.Entry<String, Object> entry : record.entrySet()) {
                processedFormula = processedFormula.replace("${" + entry.getKey() + "}", entry.getValue().toString());
            }
            
            return evaluateSimpleFormula(processedFormula);
        } catch (Exception e) {
            return value;
        }
    }

    
    private Object transformStringOperations(Object value, JsonNode params) {
        String operation = params.get("operation").asText();
        
        return switch (operation) {
            case "uppercase" -> value.toString().toUpperCase();
            case "lowercase" -> value.toString().toLowerCase();
            case "trim" -> value.toString().trim();
            case "replace" -> {
                String oldStr = params.get("old_string").asText();
                String newStr = params.get("new_string").asText();
                yield value.toString().replace(oldStr, newStr);
            }
            case "substring" -> {
                int start = params.get("start").asInt();
                int end = params.get("end").asInt();
                yield value.toString().substring(start, end);
            }
            default -> value;
        };
    }

    
    private Object transformNumericOperations(Object value, JsonNode params) {
        try {
            String operation = params.get("operation").asText();
            double numValue = Double.parseDouble(value.toString());
            
            return switch (operation) {
                case "round" -> Math.round(numValue);
                case "ceil" -> Math.ceil(numValue);
                case "floor" -> Math.floor(numValue);
                case "multiply" -> {
                    double factor = params.get("factor").asDouble();
                    yield numValue * factor;
                }
                case "divide" -> {
                    double divisor = params.get("divisor").asDouble();
                    yield numValue / divisor;
                }
                case "add" -> {
                    double addend = params.get("addend").asDouble();
                    yield numValue + addend;
                }
                case "subtract" -> {
                    double subtrahend = params.get("subtrahend").asDouble();
                    yield numValue - subtrahend;
                }
                default -> value;
            };
        } catch (Exception e) {
            return value;
        }
    }

  
    private Object transformConditional(Object value, JsonNode params, Map<String, Object> record) {
        JsonNode conditions = params.get("conditions");
        if (conditions != null && conditions.isArray()) {
            for (JsonNode condition : conditions) {
                if (evaluateCondition(condition, record)) {
                    return condition.get("value").asText();
                }
            }
        }
        return value;
    }

    private boolean evaluateCondition(JsonNode condition, Map<String, Object> record) {
        String field = condition.get("field").asText();
        String operator = condition.get("operator").asText();
        String expectedValue = condition.get("value").asText();
        
        Object actualValue = record.get(field);
        if (actualValue == null) {
            return false;
        }
        
        return switch (operator) {
            case "equals" -> actualValue.toString().equals(expectedValue);
            case "not_equals" -> !actualValue.toString().equals(expectedValue);
            case "contains" -> actualValue.toString().contains(expectedValue);
            case "greater_than" -> Double.parseDouble(actualValue.toString()) > Double.parseDouble(expectedValue);
            case "less_than" -> Double.parseDouble(actualValue.toString()) < Double.parseDouble(expectedValue);
            default -> false;
        };
    }

    
    private boolean validateTransformedData(Map<String, Object> record, JsonNode config) {
        JsonNode validationRules = config.get("validation_rules");
        if (validationRules == null || !validationRules.isArray()) {
            return true;
        }
        
        for (JsonNode rule : validationRules) {
            if (!validateField(record, rule)) {
                return false;
            }
        }
        
        return true;
    }

  
    private boolean validateField(Map<String, Object> record, JsonNode rule) {
        String field = rule.get("field").asText();
        String type = rule.get("type").asText();
        JsonNode constraints = rule.get("constraints");
        
        Object value = record.get(field);
        
        if (constraints != null && constraints.get("required").asBoolean() && value == null) {
            return false;
        }
        
        if (value == null) {
            return true; 
        }
        
        return switch (type) {
            case "string" -> validateStringField(value, constraints);
            case "numeric" -> validateNumericField(value, constraints);
            case "date" -> validateDateField(value, constraints);
            case "email" -> validateEmailField(value);
            default -> true;
        };
    }

    private boolean validateStringField(Object value, JsonNode constraints) {
        String strValue = value.toString();
        
        if (constraints != null) {
            int maxLength = constraints.get("max_length").asInt(Integer.MAX_VALUE);
            int minLength = constraints.get("min_length").asInt(0);
            
            return strValue.length() >= minLength && strValue.length() <= maxLength;
        }
        
        return true;
    }

    private boolean validateNumericField(Object value, JsonNode constraints) {
        try {
            double numValue = Double.parseDouble(value.toString());
            
            if (constraints != null) {
                double min = constraints.get("min").asDouble(Double.MIN_VALUE);
                double max = constraints.get("max").asDouble(Double.MAX_VALUE);
                
                return numValue >= min && numValue <= max;
            }
            
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean validateDateField(Object value, JsonNode constraints) {
        try {
            new SimpleDateFormat("yyyy-MM-dd").parse(value.toString());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean validateEmailField(Object value) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(value.toString()).matches();
    }

   
    /**
     * Transformation avec SpEL (Spring Expression Language)
     */
    private Object transformWithSpEL(Object value, JsonNode params, Map<String, Object> record) {
        try {
            String expression = params.get("expression").asText();
            
            // Créer le contexte d'évaluation
            StandardEvaluationContext context = new StandardEvaluationContext();
            
            // Ajouter toutes les propriétés du record au contexte
            for (Map.Entry<String, Object> entry : record.entrySet()) {
                context.setVariable(entry.getKey(), entry.getValue());
            }
            
            // Ajouter des fonctions utilitaires
            context.setVariable("math", Math.class);
            context.setVariable("string", String.class);
            context.setVariable("date", new Date());
            
            // Parser et évaluer l'expression
            Expression exp = parser.parseExpression(expression);
            return exp.getValue(context);
            
        } catch (Exception e) {
            throw new RuntimeException("Erreur SpEL: " + e.getMessage(), e);
        }
    }

    /**
     * Évaluation de formule simple (conservé pour compatibilité)
     */
    private Object evaluateSimpleFormula(String formula) {
        try {
            // Utiliser SpEL pour les formules simples aussi
            StandardEvaluationContext context = new StandardEvaluationContext();
            Expression exp = parser.parseExpression(formula);
            return exp.getValue(context);
        } catch (Exception e) {
            return formula;
        }
    }
}