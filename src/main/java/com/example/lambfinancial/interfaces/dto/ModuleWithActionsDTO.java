package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO para representar un módulo con sus acciones disponibles.
 */
@Data
@Schema(description = "Representación de un módulo con sus acciones disponibles")
public class ModuleWithActionsDTO {
    
    @Schema(description = "Identificador único del módulo", example = "1")
    private Long id;
    
    @Schema(description = "Nombre del módulo", example = "Usuarios")
    private String name;
    
    @Schema(description = "Código del módulo", example = "users")
    private String code;
    
    @Schema(description = "Ruta del módulo", example = "/users")
    private String path;
    
    @Schema(description = "Lista de acciones disponibles para este módulo")
    private List<ActionDTO> actions = new ArrayList<>();
}
