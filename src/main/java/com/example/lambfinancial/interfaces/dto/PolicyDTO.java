package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO (Data Transfer Object) para la transferencia de datos de políticas de permisos.
 * Simplifica la gestión de reglas Casbin proporcionando un formato más amigable.
 */
@Data
@Schema(description = "Datos de una política de permisos")
public class PolicyDTO {
    
    @NotBlank(message = "El sujeto es obligatorio")
    @Schema(description = "Sujeto (rol o usuario)", example = "admin", required = true)
    private String subject;
    
    @NotBlank(message = "El recurso es obligatorio")
    @Schema(description = "Recurso al que se aplica el permiso", example = "user", required = true)
    private String resource;
    
    @NotBlank(message = "La acción es obligatoria")
    @Schema(description = "Acción permitida sobre el recurso", example = "read", required = true)
    private String action;
}
