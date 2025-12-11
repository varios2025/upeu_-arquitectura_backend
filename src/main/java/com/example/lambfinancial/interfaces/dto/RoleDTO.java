package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO (Data Transfer Object) para la transferencia de datos de roles entre la API y los clientes.
 * Incluye validaciones y anotaciones de documentación para Swagger/OpenAPI.
 */
@Data
@Schema(description = "Datos de un rol en el sistema")
public class RoleDTO {
    
    @Schema(description = "Identificador único del rol", example = "1")
    private Long id;
    
    @NotBlank(message = "El nombre del rol es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre del rol debe tener entre 3 y 50 caracteres")
    @Schema(description = "Nombre único del rol", example = "ADMIN", required = true)
    private String name;
    
    @Size(max = 255, message = "La descripción no puede exceder los 255 caracteres")
    @Schema(description = "Descripción del rol y sus responsabilidades", example = "Administrador del sistema con acceso completo")
    private String description;
    
    @Schema(description = "ID de la relación entre el módulo y el rol (solo presente cuando se obtiene en contexto de un módulo)", example = "5")
    private Long moduleRoleId;
    
    @Schema(description = "Lista de acciones asociadas al rol para un módulo específico", example = "[{\"id\": 1, \"name\": \"read\"}]")
    private List<ActionDTO> actions = new ArrayList<>();
}
