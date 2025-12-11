package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO para representar un módulo con sus roles asociados.
 * Proporciona una vista completa de un módulo y los roles que tienen acceso a él.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Representación de un módulo con sus roles asociados")
public class ModuleWithRolesDTO {
    
    @Schema(description = "Información del módulo")
    private ModuleDTO module;
    
    @Schema(description = "Lista de roles asociados al módulo")
    private List<RoleDTO> roles;
}
