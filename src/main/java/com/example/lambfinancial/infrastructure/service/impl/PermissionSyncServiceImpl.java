package com.example.lambfinancial.infrastructure.service.impl;

import com.example.lambfinancial.domain.model.CasbinRule;
import com.example.lambfinancial.domain.model.RoleModuleAction;
import com.example.lambfinancial.domain.service.CasbinRuleService;
import com.example.lambfinancial.domain.service.PermissionSyncService;
import com.example.lambfinancial.infrastructure.config.CasbinConfig;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.casbin.jcasbin.main.Enforcer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio para sincronizar permisos entre la tabla role_module_action y Casbin.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PermissionSyncServiceImpl implements PermissionSyncService {

    private final CasbinRuleService casbinRuleService;
    private final Enforcer enforcer;
    private final CasbinConfig casbinConfig;
    
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public int syncAllPermissions() {
        // Eliminar todas las reglas existentes
        List<CasbinRule> allRules = casbinRuleService.findAll();
        for (CasbinRule rule : allRules) {
            casbinRuleService.deleteById(rule.getId());
        }
        enforcer.clearPolicy();
        log.info("🧹 Se han eliminado todas las reglas de Casbin");
        
        // Obtener todas las relaciones role_module_action
        String jpql = "SELECT rma, rm.role.name, rm.module.code, a.name " +
                      "FROM RoleModuleActionEntity rma " +
                      "JOIN rma.roleModule rm " +
                      "JOIN rma.action a " +
                      "WHERE rm.role.name IS NOT NULL AND rm.module.code IS NOT NULL AND a.name IS NOT NULL";
        
        Query query = entityManager.createQuery(jpql);
        List<Object[]> results = query.getResultList();
        
        log.info("🔍 Se encontraron {} relaciones role-module-action para convertir a reglas Casbin", results.size());
        
        int count = 0;
        for (Object[] result : results) {
            String roleName = (String) result[1];
            String moduleCode = (String) result[2];
            String actionName = (String) result[3];
            
            // Crear regla de Casbin en formato: p, {rol}, {módulo}, {acción}
            CasbinRule rule = new CasbinRule();
            rule.setPtype("p");
            rule.setV0(roleName);  // rol
            rule.setV1(moduleCode); // recurso (código del módulo)
            rule.setV2(actionName); // acción
            
            // Guardar en la base de datos
            casbinRuleService.save(rule);
            
            // También cargar en el enforcer en memoria
            enforcer.addPolicy(roleName, moduleCode, actionName);
            
            count++;
        }
        
        log.info("✅ Se han creado {} reglas de Casbin", count);
        return count;
    }
    
    @Override
    @Transactional
    public int syncDirectlyFromRoleModuleAction() {
        // Eliminar todas las reglas existentes
        List<CasbinRule> allRules = casbinRuleService.findAll();
        for (CasbinRule rule : allRules) {
            casbinRuleService.deleteById(rule.getId());
        }
        enforcer.clearPolicy();
        log.info("🧹 Se han eliminado todas las reglas de Casbin");
        
        // Consulta usando JPQL para obtener los datos usando el código del módulo
        String jpql = "SELECT rm.role.name, rm.module.code, a.name " +
                     "FROM RoleModuleActionEntity rma " +
                     "JOIN rma.roleModule rm " +
                     "JOIN rma.action a " +
                     "WHERE rm.role.name IS NOT NULL " +
                     "AND rm.module.code IS NOT NULL " +
                     "AND a.name IS NOT NULL";
        
        Query query = entityManager.createQuery(jpql);
        List<Object[]> results = query.getResultList();
        
        log.info("🔍 Se encontraron {} relaciones role-module-action para convertir a reglas Casbin", results.size());
        
        int count = 0;
        for (Object[] result : results) {
            String roleName = (String) result[0];
            String moduleCode = (String) result[1];
            String actionName = (String) result[2];
            
            if (roleName == null || moduleCode == null || actionName == null) {
                log.warn("⚠️ Se encontró un valor nulo: rol={}, recurso={}, acción={}", 
                        roleName, moduleCode, actionName);
                continue;
            }
            
            // Crear regla de Casbin
            CasbinRule rule = new CasbinRule();
            rule.setPtype("p");
            rule.setV0(roleName);  // rol
            rule.setV1(moduleCode); // recurso (código del módulo)
            rule.setV2(actionName); // acción
            
            // Guardar en la base de datos
            casbinRuleService.save(rule);
            
            // También cargar en el enforcer en memoria
            enforcer.addPolicy(roleName, moduleCode, actionName);
            
            log.info("✅ Agregada regla de Casbin: p, {}, {}, {}", roleName, moduleCode, actionName);
            count++;
        }
        
        log.info("✅ Se han creado {} reglas de Casbin directamente desde role_module_action", count);
        return count;
    }

    @Override
    @Transactional
    public CasbinRule addPermission(RoleModuleAction roleModuleAction) {
        if (roleModuleAction == null || roleModuleAction.getRoleModule() == null || 
            roleModuleAction.getRoleModule().getRole() == null || 
            roleModuleAction.getRoleModule().getModule() == null || 
            roleModuleAction.getAction() == null) {
            throw new IllegalArgumentException("Los datos de roleModuleAction son incompletos");
        }
        
        String roleName = roleModuleAction.getRoleModule().getRole().getName();
        String moduleCode = roleModuleAction.getRoleModule().getModule().getCode();
        String actionName = roleModuleAction.getAction().getName();
        
        return addPermissionInternal(roleName, moduleCode, actionName);
    }

    @Override
    @Transactional
    public boolean removePermission(RoleModuleAction roleModuleAction) {
        if (roleModuleAction == null || roleModuleAction.getRoleModule() == null || 
            roleModuleAction.getRoleModule().getRole() == null || 
            roleModuleAction.getRoleModule().getModule() == null || 
            roleModuleAction.getAction() == null) {
            throw new IllegalArgumentException("Los datos de roleModuleAction son incompletos");
        }
        
        String roleName = roleModuleAction.getRoleModule().getRole().getName();
        String moduleCode = roleModuleAction.getRoleModule().getModule().getCode();
        String actionName = roleModuleAction.getAction().getName();
        
        return removePermission(roleName, moduleCode, actionName);
    }

    @Override
    @Transactional
    public boolean removePermission(String roleName, String moduleCode, String actionName) {
        if (roleName == null || moduleCode == null || actionName == null) {
            throw new IllegalArgumentException("Los parámetros no pueden ser nulos");
        }
        
        // Buscar la regla que coincide
        Optional<CasbinRule> optionalRule = casbinRuleService.findByPtypeAndV0AndV1AndV2("p", roleName, moduleCode, actionName);
        
        // Eliminar de la base de datos si existe
        optionalRule.ifPresent(rule -> casbinRuleService.deleteById(rule.getId()));
        
        // Eliminar del enforcer en memoria
        boolean removed = enforcer.removePolicy(roleName, moduleCode, actionName);
        
        log.info("🗑️ Se ha {} la regla de Casbin: p, {}, {}, {}", 
                removed ? "eliminado" : "intentado eliminar (no existía)", 
                roleName, moduleCode, actionName);
                
        return removed;
    }

    @Override
    public void reloadPolicies() {
        casbinConfig.reloadPolicy(enforcer);
        log.info("♻️ Se han recargado las políticas de Casbin");
    }
    
    /**
     * Método interno para agregar un permiso
     */
    private CasbinRule addPermissionInternal(String roleName, String moduleCode, String actionName) {
        // Verificar si ya existe la regla
        Optional<CasbinRule> existingRule = casbinRuleService.findByPtypeAndV0AndV1AndV2("p", roleName, moduleCode, actionName);
        if (existingRule.isPresent()) {
            log.info("⚠️ La regla ya existe: p, {}, {}, {}", roleName, moduleCode, actionName);
            return existingRule.get();
        }
        
        // Crear regla de Casbin
        CasbinRule rule = new CasbinRule();
        rule.setPtype("p");
        rule.setV0(roleName);
        rule.setV1(moduleCode);
        rule.setV2(actionName);
        
        // Guardar en la base de datos
        rule = casbinRuleService.save(rule);
        
        // Agregar al enforcer en memoria
        enforcer.addPolicy(roleName, moduleCode, actionName);
        
        log.info("✅ Se ha agregado la regla de Casbin: p, {}, {}, {}", roleName, moduleCode, actionName);
        
        return rule;
    }
}
