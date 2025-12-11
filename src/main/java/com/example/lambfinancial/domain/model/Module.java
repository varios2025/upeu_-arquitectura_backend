package com.example.lambfinancial.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * Modelo de dominio que representa un módulo en el sistema.
 * Los módulos son componentes funcionales de la aplicación que agrupan
 * recursos y funcionalidades relacionadas.
 */
@Data
public class Module {
    private Long id;
    private String name;
    private String code;
    private String description;
    private String path;
    private String icon;
    private Integer order;
    private Boolean visible;
    private Module parent;
    private List<Module> children;
}
