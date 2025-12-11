package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * DTO para actualizar las acciones asociadas a un rol-módulo.
 * Permite crear, actualizar o eliminar asignaciones de acciones a un rol-módulo.
 */
@Data
@Schema(description = "Datos para actualizar las acciones asociadas a un rol-módulo")
public class ModuleRoleActionUpdateDTO {
    

    
    @NotNull(message = "El ID del rol-módulo es obligatorio")
    @Schema(description = "ID del rol-módulo al que se asignarán las acciones", example = "1", required = true)
    private Long roleModuleId;
    
    @Schema(description = "Lista de acciones a asignar al rol-módulo", required = true)
    private List<ActionAssignmentDTO> actions;
    
    /**
     * DTO interno para representar una acción y su estado de asignación.
     */
    @Data
    @Schema(description = "Datos de una acción y su estado de asignación")
    public static class ActionAssignmentDTO {
        
        @NotNull(message = "El ID de la acción es obligatorio")
        @Schema(description = "ID de la acción", example = "1", required = true)
        private Long actionId;
        
        @Schema(description = "ID de la relación rol-módulo-acción (si existe)", example = "5")
        private Long moduleRoleActionId;
        
        @Schema(description = "Indica si la acción debe estar asignada (true) o no (false)", example = "true", required = true)
        private boolean assigned;
    }
}
