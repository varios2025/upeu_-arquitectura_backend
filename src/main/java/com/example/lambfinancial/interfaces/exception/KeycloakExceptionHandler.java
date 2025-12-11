package com.example.lambfinancial.interfaces.exception;

import com.example.lambfinancial.domain.exception.KeycloakException;
import com.example.lambfinancial.interfaces.dto.ApiErrorDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;

/**
 * Manejador de excepciones específicas de Keycloak.
 * Captura las excepciones de tipo KeycloakException y las convierte en respuestas HTTP
 * con mensajes de error detallados para el cliente.
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice
public class KeycloakExceptionHandler extends ResponseEntityExceptionHandler {

    /**
     * Maneja excepciones de tipo KeycloakException y las convierte en respuestas HTTP
     * con el código de estado y mensaje de error apropiados.
     *
     * @param ex La excepción KeycloakException lanzada
     * @param request La solicitud HTTP actual
     * @return ResponseEntity con detalles del error
     */
    @ExceptionHandler(KeycloakException.class)
    @ResponseBody
    public ResponseEntity<ApiErrorDTO> handleKeycloakException(KeycloakException ex, HttpServletRequest request) {
        log.error("Keycloak error: {}", ex.getMessage(), ex);
        
        ApiErrorDTO errorResponse = new ApiErrorDTO(
                LocalDateTime.now(),
                ex.getStatusCode(),
                ex.getErrorCode(),
                ex.getMessage(),
                request.getRequestURI()
        );
        
        return ResponseEntity.status(ex.getStatusCode()).body(errorResponse);
    }
    
    /**
     * Maneja excepciones genéricas relacionadas con Keycloak que no son capturadas por el manejador específico.
     *
     * @param ex La excepción genérica lanzada
     * @param request La solicitud HTTP actual
     * @return ResponseEntity con detalles del error
     */
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseEntity<ApiErrorDTO> handleGenericException(Exception ex, HttpServletRequest request) {
        // Skip handling AccessDeniedException - let GlobalExceptionHandler handle it
        if (ex instanceof org.springframework.security.access.AccessDeniedException) {
            return null;
        }

        log.error("Error no manejado: {}", ex.getMessage(), ex);
        
        if (ex.getMessage() != null && ex.getMessage().contains("Keycloak")) {
            ApiErrorDTO errorResponse = new ApiErrorDTO(
                    LocalDateTime.now(),
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "KEYCLOAK_ERROR",
                    "Error en la comunicación con Keycloak: " + ex.getMessage(),
                    request.getRequestURI()
            );
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }

        return null;
    }
}
