package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * DTO para la asignación de roles a un módulo.
 * Permite especificar qué roles tendrán acceso a un módulo específico.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos para la asignación de roles a un módulo")
public class ModuleRoleAssignmentDTO {
    
    @Schema(description = "ID del módulo al que se asignarán los roles", example = "1", required = true)
    private Long moduleId;
    
    @NotEmpty(message = "La lista de IDs de roles no puede estar vacía")
    @Schema(description = "Lista de IDs de roles a asignar al módulo", required = true)
    private List<Long> roleIds;
}
