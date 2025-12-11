package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * DTO para actualizar las acciones asignadas a un usuario en un módulo específico.
 */
@Data
public class UserModuleActionUpdateDTO {

    @Schema(description = "ID del usuario (Keycloak ID)", example = "550e8400-e29b-41d4-a716-446655440000")
    @NotBlank(message = "El ID del usuario es obligatorio")
    private String userId;

    @Schema(description = "ID del módulo", example = "1")
    @NotNull(message = "El ID del módulo es obligatorio")
    private Long moduleId;

    @Schema(description = "Lista de IDs de acciones que deben estar asignadas al usuario en el módulo")
    private List<Long> actionIds;
    
}
