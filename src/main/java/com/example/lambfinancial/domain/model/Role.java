package com.example.lambfinancial.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Modelo de dominio para representar un rol en el sistema.
 * Este modelo es independiente de la capa de persistencia y representa
 * un concepto central en el dominio de la aplicación.
 */
@Data
public class Role {
    private Long id;
    private String name;
    private String description;
}
