package com.example.lambfinancial.domain.model;

import lombok.Data;

/**
 * Modelo de dominio que representa la relación entre un usuario y un módulo.
 * Esta relación permite asignar módulos específicos a usuarios y gestionar
 * sus permisos de acceso.
 */
@Data
public class UserModule {
    private Long id;
    private String userId;    // ID del usuario en Keycloak
    private Module module;    // Módulo asignado al usuario
    private boolean active;   // Indica si la asignación está activa
}
