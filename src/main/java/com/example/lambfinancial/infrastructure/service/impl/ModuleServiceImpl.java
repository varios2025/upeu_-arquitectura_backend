package com.example.lambfinancial.infrastructure.service.impl;

import com.example.lambfinancial.application.usecase.CasbinRuleUseCase;
import com.example.lambfinancial.domain.model.CasbinRule;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.RoleModuleAction;
import com.example.lambfinancial.domain.repository.ModuleRepository;
import com.example.lambfinancial.domain.repository.RoleModuleActionRepository;
import com.example.lambfinancial.domain.service.CasbinRuleService;
import com.example.lambfinancial.domain.service.ModuleService;
import com.example.lambfinancial.domain.service.PermissionSyncService;
import com.example.lambfinancial.infrastructure.config.CasbinConfig;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.casbin.jcasbin.main.Enforcer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de dominio para Module.
 * Proporciona la lógica de negocio relacionada con los módulos.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ModuleServiceImpl implements ModuleService {

    private final ModuleRepository moduleRepository;
    private final RoleModuleActionRepository roleModuleActionRepository;
    private final CasbinRuleUseCase casbinRuleUseCase;
    private final CasbinRuleService casbinRuleService;
    private final CasbinConfig casbinConfig;
    private final Enforcer enforcer;
    private final PermissionSyncService permissionSyncService;

    @Override
    public Optional<Module> findByName(String name) {
        return moduleRepository.findByName(name);
    }

    @Override
    public List<Module> findAll() {
        return moduleRepository.findAll();
    }

    @Override
    @Transactional
    public Module save(Module module) {
        return moduleRepository.save(module);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!moduleRepository.findById(id).isPresent()) {
            throw new EntityNotFoundException("Módulo no encontrado con id: " + id);
        }
        moduleRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Module createModule(Module module) {
        // Verificar si el módulo ya existe
        if (moduleRepository.findByName(module.getName()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un módulo con el nombre " + module.getName());
        }
        
        // Si no se especifica visible, establecerlo como true por defecto
        if (module.getVisible() == null) {
            module.setVisible(true);
        }
        
        log.info("Creando nuevo módulo: {}", module.getName());
        return moduleRepository.save(module);
    }

    @Override
    @Transactional
    public Module updateModule(Long id, Module module) {
        // Verificar si el módulo existe
        Module existingModule = moduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Módulo no encontrado con id: " + id));
        
        // Guardar el código antiguo para actualizar las políticas de Casbin si es necesario
        String oldCode = existingModule.getCode();
        String newCode = module.getCode();
        boolean codeChanged = newCode != null && !newCode.equals(oldCode);
        
        // Actualizar campos
        existingModule.setName(module.getName());
        existingModule.setCode(newCode);
        existingModule.setDescription(module.getDescription());
        existingModule.setPath(module.getPath());
        existingModule.setIcon(module.getIcon());
        existingModule.setOrder(module.getOrder());
        existingModule.setVisible(module.getVisible() != null ? module.getVisible() : true);
        
        // Si se proporciona un módulo padre, verificar que exista
        if (module.getParent() != null && module.getParent().getId() != null) {
            Module parent = moduleRepository.findById(module.getParent().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Módulo padre no encontrado con id: " + module.getParent().getId()));
            existingModule.setParent(parent);
        } else {
            existingModule.setParent(null);
        }
        
        log.info("Actualizando módulo con ID {}: {}", id, module.getName());
        Module updatedModule = moduleRepository.save(existingModule);
        
        // Si el código ha cambiado, actualizar las políticas de Casbin
        if (codeChanged && oldCode != null && !oldCode.isEmpty()) {
            try {
                log.info("El código del módulo ha cambiado de '{}' a '{}'. Actualizando políticas...", oldCode, newCode);
                
                // Paso 1: Obtener todas las asignaciones de rol-módulo-acción para este módulo
                List<RoleModuleAction> moduleActions = roleModuleActionRepository.findByRoleModuleModuleId(id);
                log.info("Se encontraron {} asignaciones de acciones para el módulo {}", moduleActions.size(), id);
                
                // Si no hay asignaciones, no es necesario actualizar políticas
                if (moduleActions.isEmpty()) {
                    log.info("No hay asignaciones de acciones para el módulo {}, no se actualizarán políticas", id);
                    return updatedModule;
                }
                
                // Paso 2: Eliminar las políticas antiguas
                int deletedCount = casbinRuleUseCase.deleteAllModulePolicies(oldCode);
                log.info("Se eliminaron {} políticas con el código antiguo '{}'", deletedCount, oldCode);
                
                // Paso 3: Recrear las políticas con el nuevo código
                int createdCount = 0;
                for (RoleModuleAction rma : moduleActions) {
                    String roleName = rma.getRoleModule().getRole().getName();
                    String actionName = rma.getAction().getName();
                    
                    // Crear la nueva política con el nuevo código del módulo
                    CasbinRule rule = new CasbinRule();
                    rule.setPtype("p");
                    rule.setV0(roleName);  // rol
                    rule.setV1(newCode);   // nuevo código del módulo
                    rule.setV2(actionName); // acción
                    
                    casbinRuleService.save(rule);
                    enforcer.addPolicy(roleName, newCode, actionName);
                    createdCount++;
                }
                
                log.info("Se crearon {} nuevas políticas con el nuevo código '{}'", createdCount, newCode);
                
                // Paso 4: Recargar las políticas de Casbin
                casbinConfig.reloadPolicy(enforcer);
                
                // Verificar que las políticas antiguas se hayan eliminado
                List<CasbinRule> remainingRules = casbinRuleService.findByPtypeAndV1("p", oldCode);
                if (remainingRules.isEmpty()) {
                    log.info("Todas las políticas con el código antiguo '{}' fueron eliminadas correctamente", oldCode);
                } else {
                    log.warn("Quedan {} políticas con el código antiguo '{}' después de la eliminación", remainingRules.size(), oldCode);
                }
                
                // Verificar las políticas actuales en Casbin
                List<List<String>> currentPolicies = enforcer.getPolicy();
                log.info("Políticas actuales en Casbin después de la actualización: {}", currentPolicies.size());
                
                // Opcionalmente, sincronizar todas las políticas para asegurar consistencia
                if (permissionSyncService != null) {
                    log.info("Sincronizando todas las políticas de Casbin desde role_module_action...");
                    int syncCount = permissionSyncService.syncDirectlyFromRoleModuleAction();
                    log.info("Sincronización completa. Se sincronizaron {} políticas.", syncCount);
                }
            } catch (Exception e) {
                log.error("Error al actualizar las políticas de Casbin para el módulo {}: {}", updatedModule.getName(), e.getMessage(), e);
                // No lanzamos la excepción para no interrumpir la operación principal
            }
        }
        
        return updatedModule;
    }

    @Override
    public Optional<Module> findById(Long id) {
        return moduleRepository.findById(id);
    }

    @Override
    public List<Module> findParentModules() {
        // Obtener módulos padres y ordenarlos por el campo order
        List<Module> parentModules = moduleRepository.findByParentIsNull();
        return parentModules.stream()
                .sorted((m1, m2) -> {
                    // Manejar nulls en el campo order
                    if (m1.getOrder() == null && m2.getOrder() == null) return 0;
                    if (m1.getOrder() == null) return 1;
                    if (m2.getOrder() == null) return -1;
                    return m1.getOrder().compareTo(m2.getOrder());
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Module> findChildModules(Long parentId) {
        // Obtener módulos hijos y ordenarlos por el campo order
        List<Module> childModules = moduleRepository.findByParentId(parentId);
        return childModules.stream()
                .sorted((m1, m2) -> {
                    // Manejar nulls en el campo order
                    if (m1.getOrder() == null && m2.getOrder() == null) return 0;
                    if (m1.getOrder() == null) return 1;
                    if (m2.getOrder() == null) return -1;
                    return m1.getOrder().compareTo(m2.getOrder());
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Module> getModuleTree() {
        // Obtener todos los módulos padre
        List<Module> parentModules = findParentModules();
        
        // Para cada módulo padre, obtener sus hijos recursivamente
        return parentModules.stream()
                .map(this::populateChildren)
                .collect(Collectors.toList());
    }
    
    /**
     * Método auxiliar para poblar los hijos de un módulo recursivamente
     * 
     * @param module Módulo padre
     * @return Módulo con sus hijos poblados
     */
    /**
     * Método auxiliar para poblar los hijos de un módulo recursivamente
     * 
     * @param module Módulo padre
     * @return Módulo con sus hijos poblados y ordenados por el campo order
     */
    private Module populateChildren(Module module) {
        if (module == null || module.getId() == null) {
            return module;
        }
        
        // Obtener los hijos directos del módulo (ya ordenados por el campo order en findChildModules)
        List<Module> children = findChildModules(module.getId());
        
        // Si no hay hijos, devolver el módulo tal cual
        if (children.isEmpty()) {
            return module;
        }
        
        // Para cada hijo, poblar sus propios hijos recursivamente
        List<Module> populatedChildren = children.stream()
                .map(this::populateChildren)
                .collect(Collectors.toList());
        
        // Crear un nuevo módulo con los hijos poblados
        Module result = new Module();
        result.setId(module.getId());
        result.setName(module.getName());
        result.setCode(module.getCode());
        result.setDescription(module.getDescription());
        result.setPath(module.getPath());
        result.setIcon(module.getIcon());
        result.setOrder(module.getOrder());
        result.setVisible(module.getVisible());
        result.setParent(module.getParent());
        
        // Establecer los hijos poblados
        result.setChildren(populatedChildren);
        
        return result;
    }
}
