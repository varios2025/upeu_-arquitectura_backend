package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO para transferir datos de usuario entre la API y los clientes.
 */
@Data
@Schema(description = "Representación de un usuario en el sistema")
public class UserDTO {
    
    @Schema(description = "Identificador único del usuario", example = "1")
    private Long id;
    
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    @Schema(description = "Nombre de usuario", example = "johndoe", required = true)
    private String username;
    
    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "El correo electrónico debe ser válido")
    @Schema(description = "Correo electrónico", example = "john.doe@example.com", required = true)
    private String email;
    
    @Schema(description = "Nombre del usuario", example = "John")
    private String firstName;
    
    @Schema(description = "Apellido del usuario", example = "Doe")
    private String lastName;
    
    @Schema(description = "ID de Keycloak del usuario", example = "f47ac10b-58cc-4372-a567-0e02b2c3d479")
    private String keycloakId;
    
    @Schema(description = "Indica si el usuario está habilitado", example = "true")
    private boolean enabled;
    
    @Schema(description = "Fecha de creación del usuario")
    private LocalDateTime createdAt;
    
    @Schema(description = "Fecha de última actualización del usuario")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Lista de IDs de roles asignados al usuario")
    private List<Long> roleIds = new ArrayList<>();
}
