package com.example.lambfinancial.domain.model;

import lombok.Data;

/**
 * Modelo de dominio que representa la asignación de una acción específica a un usuario en un módulo.
 * Esta entidad permite asignar permisos específicos a nivel de usuario, independientemente de los roles.
 */
@Data
public class UserModuleAction {
    private Long id;
    private String userId;    // ID del usuario en Keycloak
    private Module module;    // Ahora se obtiene a través de UserModule usando userModuleId
    private Action action;    // Acción asignada
    private Role role;       // Rol de referencia (opcional)
    private Long userModuleId; // ID de la relación usuario-módulo
}
