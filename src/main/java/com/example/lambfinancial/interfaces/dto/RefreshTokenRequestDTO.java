package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO (Data Transfer Object) para la solicitud de refresco de token.
 * Incluye validaciones y anotaciones de documentación para Swagger/OpenAPI.
 */
@Data
@Schema(description = "Datos para la solicitud de refresco de token")
public class RefreshTokenRequestDTO {
    
    @NotBlank(message = "El token de refresco es obligatorio")
    @Schema(description = "Token de refresco", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...", required = true)
    private String refreshToken;
}
