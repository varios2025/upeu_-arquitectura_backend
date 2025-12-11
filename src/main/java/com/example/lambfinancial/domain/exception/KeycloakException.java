package com.example.lambfinancial.domain.exception;

/**
 * Excepción personalizada para errores relacionados con Keycloak.
 * Proporciona información detallada sobre errores específicos de Keycloak.
 */
public class KeycloakException extends RuntimeException {
    
    private final int statusCode;
    private final String errorCode;
    
    /**
     * Constructor para errores de Keycloak con código de estado HTTP y mensaje
     * 
     * @param message Mensaje descriptivo del error
     * @param statusCode Código de estado HTTP
     */
    public KeycloakException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = "KEYCLOAK_ERROR";
    }
    
    /**
     * Constructor para errores de Keycloak con código de estado HTTP, mensaje y código de error específico
     * 
     * @param message Mensaje descriptivo del error
     * @param statusCode Código de estado HTTP
     * @param errorCode Código de error específico de Keycloak
     */
    public KeycloakException(String message, int statusCode, String errorCode) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }
    
    /**
     * Constructor para errores de Keycloak con causa raíz
     * 
     * @param message Mensaje descriptivo del error
     * @param cause Excepción que causó este error
     */
    public KeycloakException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 500;
        this.errorCode = "KEYCLOAK_ERROR";
    }
    
    /**
     * Obtiene el código de estado HTTP asociado con este error
     * 
     * @return Código de estado HTTP
     */
    public int getStatusCode() {
        return statusCode;
    }
    
    /**
     * Obtiene el código de error específico de Keycloak
     * 
     * @return Código de error
     */
    public String getErrorCode() {
        return errorCode;
    }
}
