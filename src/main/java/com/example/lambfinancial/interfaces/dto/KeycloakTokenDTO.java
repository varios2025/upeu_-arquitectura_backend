package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;    

/**
 * DTO (Data Transfer Object) para la transferencia de datos de tokens de autenticación entre la API y los clientes.
 * Incluye anotaciones de documentación para Swagger/OpenAPI.
 */
@Data
@Schema(description = "Datos de un token de autenticación")
public class KeycloakTokenDTO {
    
    @Schema(description = "Token de acceso JWT", example = "eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJfT3B2Ym1...")
    private String accessToken;
    
    @Schema(description = "Token de refresco", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String refreshToken;
    
    @Schema(description = "Tiempo de expiración del token de acceso en segundos", example = "300")
    private int expiresIn;
    
    @Schema(description = "Tiempo de expiración del token de refresco en segundos", example = "1800")
    private int refreshExpiresIn;
    
    @Schema(description = "Tipo de token", example = "Bearer")
    private String tokenType;
    
    @Schema(description = "Ámbito de acceso", example = "openid profile email")
    private String scope;
}
