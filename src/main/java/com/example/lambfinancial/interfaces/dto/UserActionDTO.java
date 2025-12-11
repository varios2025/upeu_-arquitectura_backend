package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO para representar un usuario con sus acciones específicas en un módulo
 */
@Data
public class UserActionDTO {
    
    @Schema(description = "ID del usuario en Keycloak", example = "550e8400-e29b-41d4-a716-446655440000")
    private String userId;
    
    @Schema(description = "Nombre del usuario", example = "John Doe")
    private String userName;
    
    @Schema(description = "Correo electrónico del usuario", example = "john.doe@example.com")
    private String userEmail;
    
    @Schema(description = "Acciones asignadas al usuario en el módulo", example = "[{\"id\": 1, \"name\": \"view\"}]")
    private List<ActionDTO> actions = new ArrayList<>();
}
