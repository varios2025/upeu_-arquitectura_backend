package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO para representar un rol con todos sus módulos asignados y las acciones asociadas a cada módulo.
 */
@Data
@Schema(description = "Representación de un rol con sus módulos asignados y acciones")
public class RoleWithModulesAndActionsDTO {
    
    @Schema(description = "Identificador único del rol", example = "1")
    private Long id;
    
    @Schema(description = "Nombre único del rol", example = "ADMIN")
    private String name;
    
    @Schema(description = "Descripción del rol y sus responsabilidades", example = "Administrador del sistema con acceso completo")
    private String description;
    
    @Schema(description = "Lista de módulos asignados al rol con sus respectivas acciones")
    private List<ModuleWithActionsDTO> modules = new ArrayList<>();
    
    /**
     * DTO anidado para representar un módulo con sus acciones asignadas
     */
    @Data
    @Schema(description = "Representación de un módulo con sus acciones asignadas")
    public static class ModuleWithActionsDTO {
        
        @Schema(description = "Identificador único del módulo", example = "1")
        private Long id;
        
        @Schema(description = "Nombre del módulo", example = "Usuarios")
        private String name;
        
        @Schema(description = "Código del módulo", example = "users")
        private String code;
        
        @Schema(description = "Ruta del módulo", example = "/users")
        private String path;
        
        @Schema(description = "ID de la relación entre el módulo y el rol", example = "5")
        private Long roleModuleId;
        
        @Schema(description = "Indica si el módulo está asignado al rol", example = "true")
        private Boolean assigned;
        
        @Schema(description = "Lista de acciones asignadas al módulo para este rol")
        private List<ActionDTO> actions = new ArrayList<>();
    }
}
