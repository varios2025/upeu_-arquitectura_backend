package com.example.lambfinancial.infrastructure.config;

import com.example.lambfinancial.application.usecase.RoleModuleActionUseCase;
import com.example.lambfinancial.application.usecase.UserModuleActionUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

/**
 * Inicializador que sincroniza las políticas de Casbin al arrancar la aplicación.
 * Primero sincroniza las políticas basadas en roles y luego las específicas por usuario.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
@Order(1) // Alta prioridad para ejecutarse temprano en el ciclo de vida de la aplicación
public class CasbinPolicySyncInitializer implements ApplicationListener<ApplicationReadyEvent> {

    private final RoleModuleActionUseCase roleModuleActionUseCase;
    private final UserModuleActionUseCase userModuleActionUseCase;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        log.info("🚀 Iniciando sincronización de políticas de Casbin...");
        
        try {
            // Paso 1: Sincronizar políticas basadas en roles
            log.info("Paso 1: Sincronizando políticas basadas en roles...");
            int rolePoliciesCount = roleModuleActionUseCase.syncAllCasbinPoliciesFromDatabase();
            log.info("✅ Sincronización de políticas basadas en roles completada: {} políticas creadas", rolePoliciesCount);
            
            // Paso 2: Sincronizar políticas específicas por usuario
            log.info("Paso 2: Sincronizando políticas específicas por usuario...");
            int userPoliciesCount = userModuleActionUseCase.syncAllUserCasbinPoliciesFromDatabase();
            log.info("✅ Sincronización de políticas específicas por usuario completada: {} políticas creadas", userPoliciesCount);
            
            log.info("🎉 Sincronización de políticas de Casbin completada con éxito: {} políticas en total", 
                    rolePoliciesCount + userPoliciesCount);
        } catch (Exception e) {
            log.error("❌ Error durante la sincronización de políticas de Casbin: {}", e.getMessage(), e);
        }
    }
}
