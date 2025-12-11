package com.example.lambfinancial.infrastructure.security;

import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.RealmResource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Proveedor de recursos de Keycloak.
 * Proporciona acceso a los recursos de Keycloak para la gestión de usuarios, roles y permisos.
 */
@Component
@Slf4j
public class KeycloakProvider {

    private static String serverUrl;
    private static String realm;
    private static String clientId;
    private static String clientSecret;

    @Value("${keycloak.auth-server-url}")
    public void setServerUrl(String url) {
        KeycloakProvider.serverUrl = url;
    }

    @Value("${keycloak.realm}")
    public void setRealm(String realm) {
        KeycloakProvider.realm = realm;
    }

    @Value("${keycloak.resource}")
    public void setClientId(String clientId) {
        KeycloakProvider.clientId = clientId;
    }

    @Value("${keycloak.credentials.secret}")
    public void setClientSecret(String clientSecret) {
        KeycloakProvider.clientSecret = clientSecret;
    }

    /**
     * Obtiene una instancia de Keycloak para administración.
     * 
     * @return Instancia de Keycloak
     */
    public static Keycloak getKeycloakInstance() {
        return KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(realm)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .grantType("client_credentials")
                .build();
    }

    /**
     * Obtiene el recurso del realm configurado.
     * 
     * @return Recurso del realm
     */
    public static RealmResource getRealmResource() {
        Keycloak keycloak = getKeycloakInstance();
        return keycloak.realm(realm);
    }
}
