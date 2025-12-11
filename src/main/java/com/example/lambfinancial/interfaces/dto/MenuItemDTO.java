package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO para representar items de menú en la interfaz de usuario.
 * Soporta estructura jerárquica con la propiedad children.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Representación de un ítem de menú con permisos")
public class MenuItemDTO {
    
    @Schema(description = "ID del módulo")
    private Long id;
    
    @Schema(description = "Nombre del módulo")
    private String name;
    
    @Schema(description = "Ruta del módulo")
    private String path;
    
    @Schema(description = "Ícono del módulo")
    private String icon;
    
    @Schema(description = "Código del módulo para Casbin")
    private String code;
    
    @Schema(description = "Indica si el módulo está visible")
    private Boolean visible;
    
    @Schema(description = "Orden de visualización del módulo")
    private Integer order;
    
    @Schema(description = "Lista de acciones permitidas para el usuario en este módulo")
    private List<String> actions;
    
    @Schema(description = "Lista de elementos de menú hijos para la estructura jerárquica")
    private List<MenuItemDTO> children;
}
