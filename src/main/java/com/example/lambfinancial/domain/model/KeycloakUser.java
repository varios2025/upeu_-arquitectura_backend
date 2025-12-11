package com.example.lambfinancial.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Modelo de dominio para representar un usuario de Keycloak en el sistema.
 * Este modelo es independiente de la capa de persistencia y representa
 * un concepto central en el dominio de la aplicación.
 */
@Data
public class KeycloakUser {
    private String id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private boolean enabled;
    private List<String> roles;
}
