package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para transferir datos de permiso entre la API y los clientes.
 */
@Data
@Schema(description = "Representación de un permiso en el sistema")
public class PermissionDTO {
    
    @Schema(description = "Identificador único del permiso", example = "1")
    private Long id;
    
    @NotBlank(message = "El nombre del permiso es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre del permiso debe tener entre 3 y 50 caracteres")
    @Schema(description = "Nombre del permiso", example = "user:read", required = true)
    private String name;
    
    @Schema(description = "Descripción del permiso", example = "Permite leer información de usuarios")
    private String description;
    
    @NotBlank(message = "El recurso es obligatorio")
    @Schema(description = "Recurso sobre el que aplica el permiso", example = "user", required = true)
    private String resource;
    
    @NotBlank(message = "La acción es obligatoria")
    @Schema(description = "Acción que permite el permiso", example = "read", required = true)
    private String action;
    
    @Schema(description = "Indica si el permiso está habilitado", example = "true")
    private boolean enabled;
}
