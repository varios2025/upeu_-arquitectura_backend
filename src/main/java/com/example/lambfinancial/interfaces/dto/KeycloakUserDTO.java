package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * DTO (Data Transfer Object) para la transferencia de datos de usuarios de Keycloak entre la API y los clientes.
 * Incluye validaciones y anotaciones de documentación para Swagger/OpenAPI.
 */
@Data
@Schema(description = "Datos de un usuario en el sistema de autenticación")
public class KeycloakUserDTO {
    
    @Schema(description = "Identificador único del usuario", example = "f:123e4567-e89b-12d3-a456-426614174000")
    private String id;
    
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    @Schema(description = "Nombre de usuario único", example = "johndoe", required = true)
    private String username;
    
    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "El correo electrónico debe tener un formato válido")
    @Schema(description = "Correo electrónico del usuario", example = "john.doe@example.com", required = true)
    private String email;
    
    @Size(max = 50, message = "El nombre no puede exceder los 50 caracteres")
    @Schema(description = "Nombre del usuario", example = "John")
    private String firstName;
    
    @Size(max = 50, message = "El apellido no puede exceder los 50 caracteres")
    @Schema(description = "Apellido del usuario", example = "Doe")
    private String lastName;
    
    @Schema(description = "Indica si el usuario está habilitado", example = "true")
    private boolean enabled;
    
    @Schema(description = "Lista de roles asignados al usuario", example = "[\"ADMIN\", \"USER\"]")
    private List<String> roles;
}
