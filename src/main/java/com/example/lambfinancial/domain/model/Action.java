package com.example.lambfinancial.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Modelo de dominio que representa una acción en el sistema.
 * Las acciones son operaciones que pueden realizarse sobre los recursos,
 * como leer, escribir, actualizar, eliminar, etc.
 */
@Data
public class Action {
    private Long id;
    private String name;
    private String description;
}
