package com.example.lambfinancial.infrastructure.config;

import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Proveedor de recursos de administración de Keycloak.
 * Facilita el acceso a los recursos de administración de Keycloak desde diferentes partes de la aplicación.
 */
@Component
@Slf4j
public class KeycloakAdminProvider {

    private static Keycloak keycloak;
    private static String realm;

    /**
     * Constructor que inicializa el proveedor con el cliente de administración de Keycloak.
     *
     * @param keycloak Cliente de administración de Keycloak
     * @param realm Nombre del reino de Keycloak
     */
    public KeycloakAdminProvider(Keycloak keycloak, @Value("${keycloak.realm}") String realm) {
        KeycloakAdminProvider.keycloak = keycloak;
        KeycloakAdminProvider.realm = realm;
        log.info("Inicializado KeycloakAdminProvider para el reino: {}", realm);
    }

    /**
     * Obtiene el cliente de administración de Keycloak.
     *
     * @return Cliente de administración de Keycloak
     */
    public static Keycloak getKeycloak() {
        return keycloak;
    }

    /**
     * Obtiene el recurso del reino de Keycloak.
     *
     * @return Recurso del reino de Keycloak
     */
    public static RealmResource getRealmResource() {
        return keycloak.realm(realm);
    }
}
