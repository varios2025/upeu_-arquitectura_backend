package com.example.lambfinancial.interfaces.rest.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Clase que representa una respuesta de error estandarizada.
 */
public class ErrorResponse {
    private int status;
    private String message;
    private Map<String, String> errors;
    private LocalDateTime timestamp;

    /**
     * Constructor vacío requerido por algunos frameworks.
     */
    public ErrorResponse() {
    }

    /**
     * Constructor con todos los campos.
     *
     * @param status    Código de estado HTTP
     * @param message   Mensaje de error general
     * @param errors    Mapa de errores específicos
     * @param timestamp Marca de tiempo cuando ocurrió el error
     */
    public ErrorResponse(int status, String message, Map<String, String> errors, LocalDateTime timestamp) {
        this.status = status;
        this.message = message;
        this.errors = errors;
        this.timestamp = timestamp;
    }

    // Getters y setters
    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public void setErrors(Map<String, String> errors) {
        this.errors = errors;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
