package com.example.lambfinancial.infrastructure.config;

import com.example.lambfinancial.domain.model.CasbinRule;
import com.example.lambfinancial.domain.service.CasbinRuleService;
import com.example.lambfinancial.domain.service.PermissionSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.casbin.jcasbin.main.Enforcer;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Componente que sincroniza las políticas de Casbin desde la tabla role_module_action
 * al iniciar la aplicación. Esto asegura que Casbin tenga las políticas correctas
 * cargadas desde el principio.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(20) // Ejecutar después de otros inicializadores
public class CasbinSyncStartupInitializer implements ApplicationListener<ApplicationReadyEvent> {

    private final PermissionSyncService permissionSyncService;
    private final CasbinRuleService casbinRuleService;
    private final Enforcer enforcer;

    @Override
    public void onApplicationEvent(@NonNull ApplicationReadyEvent event) {
        log.info("🔄 INICIANDO SINCRONIZACIÓN DE POLÍTICAS DE CASBIN DESDE ROLE_MODULE_ACTION...");
        try {
            // Limpiar todas las reglas existentes
            log.info("🧹 Limpiando todas las reglas de Casbin existentes...");
            List<CasbinRule> allRules = casbinRuleService.findAll();
            for (CasbinRule rule : allRules) {
                casbinRuleService.deleteById(rule.getId());
            }
            enforcer.clearPolicy();
            
            // Sincronizar desde role_module_action
            int count = permissionSyncService.syncDirectlyFromRoleModuleAction();
            
            // Mostrar las reglas cargadas
            List<CasbinRule> rules = casbinRuleService.findAll();
            log.info("📋 REGLAS DE CASBIN CARGADAS:");
            for (CasbinRule rule : rules) {
                log.info("  ↳ p, {}, {}, {}", rule.getV0(), rule.getV1(), rule.getV2());
            }
            
            log.info("✅ SINCRONIZACIÓN COMPLETADA. Se han cargado {} políticas desde role_module_action", count);
        } catch (Exception e) {
            log.error("❌ ERROR DURANTE LA SINCRONIZACIÓN DE POLÍTICAS: {}", e.getMessage(), e);
        }
    }
}
