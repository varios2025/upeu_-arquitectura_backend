package com.example.lambfinancial.infrastructure.config;

import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.domain.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

/**
 * Component that synchronizes roles between Keycloak and the database on application startup.
 * This ensures that both systems have the same roles available from the beginning.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RoleSyncStartupInitializer implements ApplicationListener<ApplicationReadyEvent> {
    
    @Value("${keycloak.auth-server-url:http://localhost:8080/auth}")
    private String keycloakServerUrl;

    private final RoleService roleService;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        log.info("Starting bidirectional role synchronization at application startup...");
        
        // Verificar si Keycloak está disponible antes de intentar sincronizar
        if (!isKeycloakAvailable()) {
            log.warn("Keycloak server is not available at {}. Skipping role synchronization.", keycloakServerUrl);
            return;
        }
        
        try {
            List<Role> syncedRoles = roleService.syncBidirectional();
            log.info("Successfully synchronized {} roles between Keycloak and database", syncedRoles.size());
        } catch (Exception e) {
            log.error("Error during startup role synchronization: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Verifica si el servidor Keycloak está disponible.
     * 
     * @return true si el servidor está disponible, false en caso contrario
     */
    private boolean isKeycloakAvailable() {
        try {
            URL url = new URL(keycloakServerUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(3000); // 3 segundos de timeout
            int responseCode = connection.getResponseCode();
            return responseCode >= 200 && responseCode < 400; // Códigos 2xx y 3xx indican que el servidor está disponible
        } catch (Exception e) {
            log.debug("Error checking Keycloak availability: {}", e.getMessage());
            return false;
        }
    }
}