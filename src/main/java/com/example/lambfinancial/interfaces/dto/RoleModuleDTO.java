package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * DTO para transferir datos de asignación de módulos a roles entre la API y los clientes.
 */
@Data
@Schema(description = "Representación de una asignación de módulo a rol en el sistema")
public class RoleModuleDTO {
    
    @Schema(description = "Identificador único de la asignación", example = "1")
    private Long id;
    
    @NotNull(message = "El ID del rol es obligatorio")
    @Schema(description = "ID del rol", example = "1", required = true)
    private Long roleId;
    
    @NotNull(message = "El ID del módulo es obligatorio")
    @Schema(description = "ID del módulo", example = "1", required = true)
    private Long moduleId;
}
