package com.example.lambfinancial.infrastructure.config;

import com.example.lambfinancial.application.usecase.RoleModuleActionUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.casbin.jcasbin.main.Enforcer;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * Inicializador de Casbin que sincroniza las políticas desde la base de datos
 * al iniciar la aplicación.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CasbinInitializer implements ApplicationListener<ApplicationReadyEvent> {

    private final RoleModuleActionUseCase roleModuleActionUseCase;
    private final Enforcer enforcer;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        try {
            log.info("🔄 Iniciando sincronización de políticas de Casbin al arrancar la aplicación...");
            
            // Sincronizamos todas las políticas desde la base de datos
            int createdCount = roleModuleActionUseCase.syncAllCasbinPoliciesFromDatabase();
            
            log.info("✅ Sincronización completada al arrancar: {} políticas creadas", createdCount);
            
            // Mostrar las políticas actuales para verificación
            log.info("📋 Políticas actuales en Casbin después de la sincronización: {}", enforcer.getPolicy());
        } catch (Exception e) {
            log.error("❌ Error al sincronizar políticas de Casbin al arrancar: {}", e.getMessage(), e);
        }
    }
}
