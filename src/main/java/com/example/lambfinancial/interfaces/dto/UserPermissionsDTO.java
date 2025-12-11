package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO para representar todos los permisos de un usuario en el sistema.
 */
@Data
public class UserPermissionsDTO {
    
    @Schema(description = "ID del usuario en Keycloak", example = "550e8400-e29b-41d4-a716-446655440000")
    private String userId;
    
    @Schema(description = "Nombre completo del usuario", example = "John Doe")
    private String userName;
    
    @Schema(description = "Correo electrónico del usuario", example = "john.doe@example.com")
    private String userEmail;
    
    @Schema(description = "Lista de módulos con sus respectivas acciones asignadas al usuario")
    private List<UserModuleActionsDTO> modules = new ArrayList<>();
}
