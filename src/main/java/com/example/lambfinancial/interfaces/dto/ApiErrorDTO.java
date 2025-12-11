package com.example.lambfinancial.interfaces.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para representar errores de API de manera estandarizada.
 * Proporciona información detallada sobre errores para los clientes de la API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información detallada sobre un error de API")
public class ApiErrorDTO {
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS")
    @Schema(description = "Fecha y hora en que ocurrió el error", example = "2025-05-21T12:34:56.789012")
    private LocalDateTime timestamp;
    
    @Schema(description = "Código de estado HTTP", example = "400")
    private int status;
    
    @Schema(description = "Código de error específico", example = "USER_EXISTS")
    private String error;
    
    @Schema(description = "Mensaje descriptivo del error", example = "El usuario ya existe. Intente con otro nombre de usuario o correo electrónico.")
    private String message;
    
    @Schema(description = "Ruta del endpoint que generó el error", example = "/api/auth/users")
    private String path;
}
