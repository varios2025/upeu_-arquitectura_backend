package com.example.lambfinancial.domain.model;

import lombok.Data;

/**
 * Modelo de dominio para representar la relación entre un rol-módulo y una acción.
 * Esta relación permite asignar acciones específicas a combinaciones de rol y módulo,
 * proporcionando un control de acceso granular en el sistema.
 */
@Data
public class RoleModuleAction {
    private Long id;
    private RoleModule roleModule;
    private Action action;
}
