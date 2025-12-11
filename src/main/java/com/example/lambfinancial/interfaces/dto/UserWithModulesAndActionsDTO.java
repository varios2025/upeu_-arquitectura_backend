package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO para actualizar la asignación de módulos y acciones para un usuario específico.
 */
@Data
public class UserWithModulesAndActionsDTO {

    @Schema(description = "ID del usuario (Keycloak ID)", example = "550e8400-e29b-41d4-a716-446655440000")
    @NotBlank(message = "El ID del usuario es obligatorio")
    private String userId;

    @Schema(description = "Lista de módulos con sus acciones y estado de asignación")
    private List<ModuleWithActionsDTO> modules = new ArrayList<>();

    /**
     * DTO anidado para representar un módulo con su estado de asignación y acciones.
     */
    @Data
    public static class ModuleWithActionsDTO {
        
        @Schema(description = "ID del módulo", example = "1")
        private Long id;
        
        @Schema(description = "Indica si el módulo está asignado al usuario", example = "true")
        private Boolean assigned;
        
        @Schema(description = "ID de la relación usuario-módulo existente (si existe)", example = "15")
        private Long userModuleId;
        
        @Schema(description = "Lista de acciones asociadas al módulo")
        private List<ActionDTO> actions = new ArrayList<>();
    }
}
