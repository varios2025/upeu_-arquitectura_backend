package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * DTO para representar un rol con el conteo de módulos asignados.
 */
@Data
@Schema(description = "Representación de un rol con el conteo de módulos asignados")
public class RoleWithModuleCountDTO {
    
    @Schema(description = "Identificador único del rol", example = "1")
    private Long id;
    
    @Schema(description = "Nombre único del rol", example = "ADMIN")
    private String name;
    
    @Schema(description = "Descripción del rol y sus responsabilidades", example = "Administrador del sistema con acceso completo")
    private String description;
    
    @Schema(description = "Cantidad de módulos asignados al rol", example = "5")
    private int moduleCount;
}