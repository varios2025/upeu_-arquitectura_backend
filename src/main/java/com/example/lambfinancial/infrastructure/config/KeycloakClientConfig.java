package com.example.lambfinancial.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración del cliente Keycloak.
 * Proporciona las propiedades necesarias para conectarse al servidor Keycloak.
 */
@Configuration
@ConfigurationProperties(prefix = "keycloak")
@Getter
@Setter
public class KeycloakClientConfig {
    
    /**
     * URL del servidor de autenticación Keycloak.
     */
    private String authServerUrl;
    
    /**
     * Realm de Keycloak a utilizar.
     */
    private String realm;
    
    /**
     * ID del cliente (resource) en Keycloak.
     */
    private String resource;
    
    /**
     * Configuración de credenciales para el cliente.
     */
    private Credentials credentials = new Credentials();

    /**
     * Clase interna para las credenciales del cliente.
     */
    @Getter
    @Setter
    public static class Credentials {
        /**
         * Secreto del cliente para autenticación.
         */
        private String secret;
    }
}
