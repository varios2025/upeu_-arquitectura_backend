package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO para transferir datos de menú entre la API y los clientes.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Representación de un menú en el sistema")
public class MenuDTO {
    
    @Schema(description = "Identificador único del menú", example = "1")
    private Long id;
    
    @NotBlank(message = "El nombre del menú es obligatorio")
    @Schema(description = "Nombre del menú", example = "Administración", required = true)
    private String name;
    
    @Schema(description = "Descripción del menú", example = "Menú de administración del sistema")
    private String description;
    
    @Schema(description = "Ruta del menú en la aplicación", example = "/admin")
    private String path;
    
    @Schema(description = "Icono del menú", example = "fa-cogs")
    private String icon;
    
    @Schema(description = "Orden de visualización del menú", example = "1")
    private Integer order;
    
    @Schema(description = "ID del menú padre (si es un submenú)", example = "1")
    private Long parentId;
    
    @Schema(description = "Lista de menús hijos")
    @Builder.Default
    private List<MenuDTO> children = new ArrayList<>();
    
    @Schema(description = "Lista de IDs de acciones asociadas al menú")
    @Builder.Default
    private List<Long> actionIds = new ArrayList<>();
}
