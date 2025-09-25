package com.bezkoder.springjwt.exception;

/**
 * Exception lancée lors d'erreurs d'intégration
 */
public class IntegrationException extends RuntimeException {
    
    public IntegrationException(String message) {
        super(message);
    }
    
    public IntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public IntegrationException(String operation, String system, String details) {
        super(String.format("Erreur d'intégration %s avec %s : %s", operation, system, details));
    }
}
