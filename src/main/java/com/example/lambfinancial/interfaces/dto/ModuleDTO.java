package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO (Data Transfer Object) para la transferencia de datos de módulos entre la API y los clientes.
 * Incluye validaciones y anotaciones de documentación para Swagger/OpenAPI.
 */
@Data
@Schema(description = "Datos de un módulo en el sistema")
public class ModuleDTO {
    
    @Schema(description = "Identificador único del módulo", example = "1")
    private Long id;
    
    @NotBlank(message = "El nombre del módulo es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre del módulo debe tener entre 2 y 50 caracteres")
    @Schema(description = "Nombre único del módulo", example = "Administración", required = true)
    private String name;
    
    @NotBlank(message = "El código del módulo es obligatorio")
    @Size(min = 2, max = 50, message = "El código del módulo debe tener entre 2 y 50 caracteres")
    @Schema(description = "Código único del módulo para identificación en el sistema", example = "ADMIN", required = true)
    private String code;
    
    @Size(max = 255, message = "La descripción no puede exceder los 255 caracteres")
    @Schema(description = "Descripción del módulo", example = "Módulo de administración del sistema")
    private String description;
    
    @Size(max = 255, message = "La ruta no puede exceder los 255 caracteres")
    @Schema(description = "Ruta del módulo en la aplicación", example = "/admin")
    private String path;
    
    @Size(max = 50, message = "El ícono no puede exceder los 50 caracteres")
    @Schema(description = "Ícono del módulo", example = "fa-cog")
    private String icon;
    
    @Schema(description = "Orden de visualización del módulo", example = "1")
    private Integer order;
    
    @Schema(description = "Indica si el módulo es visible en la interfaz de usuario", example = "true", defaultValue = "true")
    private Boolean visible;
    
    @Schema(description = "ID del módulo padre", example = "null")
    private Long parentId;
    
    @Schema(description = "Módulos hijos", example = "[]")
    private List<ModuleDTO> children;
    
    @Schema(description = "Acciones asociadas a este módulo", example = "[]")
    private List<ActionDTO> actions = new ArrayList<>();
}
