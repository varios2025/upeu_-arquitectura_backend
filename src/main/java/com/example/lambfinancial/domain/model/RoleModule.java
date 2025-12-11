package com.example.lambfinancial.domain.model;

import lombok.Data;

/**
 * Modelo de dominio para representar la relación entre un rol y un módulo.
 * Esta relación permite asignar módulos a roles específicos.
 */
@Data
public class RoleModule {
    private Long id;
    private Role role;
    private Module module;
}
