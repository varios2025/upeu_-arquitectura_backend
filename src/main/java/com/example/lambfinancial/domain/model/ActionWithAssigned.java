package com.example.lambfinancial.domain.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Extensión del modelo Action que incluye un campo para indicar si la acción está asignada.
 * Utilizado para operaciones de actualización de acciones en módulos.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ActionWithAssigned extends Action {
    private Boolean assigned;
}
