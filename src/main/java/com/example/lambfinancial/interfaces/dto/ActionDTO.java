package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO (Data Transfer Object) para la transferencia de datos de acciones entre la API y los clientes.
 * Incluye validaciones y anotaciones de documentación para Swagger/OpenAPI.
 */
@Data
@Schema(description = "Datos de una acción en el sistema")
public class ActionDTO {
    
    @Schema(description = "Identificador único de la acción", example = "1")
    private Long id;
    
    @NotBlank(message = "El nombre de la acción es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre de la acción debe tener entre 2 y 50 caracteres")
    @Schema(description = "Nombre único de la acción", example = "read", required = true)
    private String name;
    
    @Size(max = 255, message = "La descripción no puede exceder los 255 caracteres")
    @Schema(description = "Descripción de la acción", example = "Permiso para leer recursos")
    private String description;
    
    @Schema(description = "Identificador único de la relación entre el módulo, rol y acción", example = "5")
    private Long moduleRoleActionId;
    
    @Schema(description = "Identificador único de la relación entre el usuario, módulo y acción", example = "8")
    private Long userModuleActionId;
    
    @Schema(description = "Indica si la acción está asignada al módulo del rol o usuario", example = "true")
    private Boolean assigned;
}
