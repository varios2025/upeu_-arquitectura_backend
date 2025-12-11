package com.example.lambfinancial.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Modelo de dominio para representar un menú en el sistema.
 * Este modelo es independiente de la capa de persistencia y representa
 * un concepto central en el dominio de la aplicación.
 */
@Data
public class Menu {
    private Long id;
    private String name;
    private String description;
    private String path;
    private String icon;
    private Integer order;
    private Menu parent;
    private List<Menu> children;
    private List<Action> actions;
}
