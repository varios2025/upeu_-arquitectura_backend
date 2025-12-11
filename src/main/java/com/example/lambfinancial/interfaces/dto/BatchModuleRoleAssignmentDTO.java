package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * DTO para la asignación masiva de roles a múltiples módulos.
 * Permite especificar una lista de asignaciones, donde cada asignación
 * contiene un ID de módulo y una lista de IDs de roles a asignar.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos para la asignación masiva de roles a múltiples módulos")
public class BatchModuleRoleAssignmentDTO {
    
    @NotEmpty(message = "La lista de asignaciones no puede estar vacía")
    @Schema(description = "Lista de asignaciones de roles a módulos", required = true)
    private List<ModuleRoleAssignmentDTO> assignments;
}
