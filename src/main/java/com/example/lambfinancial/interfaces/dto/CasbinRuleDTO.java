package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * DTO (Data Transfer Object) para la transferencia de datos de reglas Casbin entre la API y los clientes.
 * Incluye anotaciones de documentación para Swagger/OpenAPI.
 */
@Data
@Schema(description = "Datos de una regla de autorización Casbin")
public class CasbinRuleDTO {
    
    @Schema(description = "Identificador único de la regla", example = "1")
    private Long id;
    
    @Schema(description = "Tipo de regla (p: política, g: grupo)", example = "p")
    private String ptype;
    
    @Schema(description = "Sujeto (rol o usuario)", example = "admin")
    private String v0;
    
    @Schema(description = "Recurso", example = "user")
    private String v1;
    
    @Schema(description = "Acción", example = "read")
    private String v2;
    
    @Schema(description = "Campo adicional 1", example = "")
    private String v3;
    
    @Schema(description = "Campo adicional 2", example = "")
    private String v4;
    
    @Schema(description = "Campo adicional 3", example = "")
    private String v5;
}
