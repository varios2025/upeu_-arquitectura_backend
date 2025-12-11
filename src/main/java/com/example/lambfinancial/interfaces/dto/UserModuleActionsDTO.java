package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO para representar las acciones asignadas a un usuario en un módulo específico.
 */
@Data
public class UserModuleActionsDTO {
    
    @Schema(description = "ID del módulo", example = "1")
    private Long moduleId;
    
    @Schema(description = "Nombre del módulo", example = "Administración")
    private String moduleName;
    
    @Schema(description = "Código del módulo", example = "admin")
    private String moduleCode;
    
    @Schema(description = "Ruta del módulo", example = "/admin")
    private String modulePath;
    
    @Schema(description = "Icono del módulo", example = "dashboard")
    private String moduleIcon;
    
    @Schema(description = "ID de la relación usuario-módulo", example = "42")
    private Long userModuleId;
    
    @Schema(description = "Acciones asignadas al usuario en este módulo", example = "[{\"id\": 1, \"name\": \"view\"}]")
    private List<ActionDTO> actions = new ArrayList<>();
}
