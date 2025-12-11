package com.example.lambfinancial.domain.model;

import lombok.Data;

/**
 * Modelo de dominio para representar la relación entre un módulo y una acción.
 * Esta clase permite definir qué acciones están disponibles para cada módulo
 * independientemente de los roles.
 */
@Data
public class ModuleAction {
    private Long id;
    private Module module;
    private Action action;
}
