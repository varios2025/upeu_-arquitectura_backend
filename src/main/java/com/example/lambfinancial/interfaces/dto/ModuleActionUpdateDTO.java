package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO para la actualización de acciones asignadas a un módulo.
 */
@Data
@Schema(description = "Datos para actualizar las acciones asignadas a un módulo")
public class ModuleActionUpdateDTO {
    
    @NotNull(message = "El ID del módulo es obligatorio")
    @Schema(description = "Identificador único del módulo", example = "1", required = true)
    private Long moduleId;
    
    @Schema(description = "Lista de acciones a actualizar para el módulo")
    private List<ActionDTO> actions = new ArrayList<>();
}
