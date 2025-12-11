package com.example.lambfinancial.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Modelo de dominio para representar un token de autenticación de Keycloak.
 * Este modelo es independiente de la capa de persistencia y representa
 * un concepto central en el dominio de la aplicación.
 */
@Data
public class KeycloakToken {
    private String accessToken;
    private String refreshToken;
    private int expiresIn;
    private int refreshExpiresIn;
    private String tokenType;
    private String scope;
}
