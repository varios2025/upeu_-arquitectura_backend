package com.example.lambfinancial.infrastructure.service.impl;

import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.repository.ModuleRepository;
import com.example.lambfinancial.domain.repository.RoleModuleRepository;
import com.example.lambfinancial.domain.repository.RoleRepository;
import com.example.lambfinancial.domain.service.RoleModuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio de dominio RoleModuleService.
 * Proporciona la lógica de negocio para operaciones relacionadas con la asignación de módulos a roles.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RoleModuleServiceImpl implements RoleModuleService {

    private final RoleModuleRepository roleModuleRepository;
    private final RoleRepository roleRepository;
    private final ModuleRepository moduleRepository;

    @Override
    @Transactional(readOnly = true)
    public List<RoleModule> getAllRoleModules() {
        log.info("Obteniendo todas las asignaciones de módulos a roles");
        return roleModuleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RoleModule> getRoleModuleById(Long id) {
        log.info("Obteniendo asignación de módulo a rol con ID: {}", id);
        return roleModuleRepository.findById(id);
    }

    @Override
    @Transactional
    public RoleModule createRoleModule(RoleModule roleModule) {
        log.info("Creando nueva asignación de módulo a rol");
        return roleModuleRepository.save(roleModule);
    }

    @Override
    @Transactional
    public RoleModule updateRoleModule(Long id, RoleModule roleModule) {
        log.info("Actualizando asignación de módulo a rol con ID: {}", id);
        
        return roleModuleRepository.findById(id)
                .map(existingRoleModule -> {
                    roleModule.setId(id);
                    return roleModuleRepository.save(roleModule);
                })
                .orElseThrow(() -> {
                    log.error("No se encontró la asignación de módulo a rol con ID: {}", id);
                    return new IllegalArgumentException("Asignación de módulo a rol no encontrada con ID: " + id);
                });
    }

    @Override
    @Transactional
    public void deleteRoleModule(Long id) {
        log.info("Eliminando asignación de módulo a rol con ID: {}", id);
        roleModuleRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleModule> getRoleModulesByRoleId(Long roleId) {
        log.info("Obteniendo asignaciones de módulos para el rol con ID: {}", roleId);
        return roleModuleRepository.findByRoleId(roleId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleModule> getRoleModulesByModuleId(Long moduleId) {
        log.info("Obteniendo asignaciones de roles para el módulo con ID: {}", moduleId);
        return roleModuleRepository.findByModuleId(moduleId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Module> getActiveModulesByRoleId(Long roleId) {
        log.info("Obteniendo módulos activos para el rol con ID: {}", roleId);
        return roleModuleRepository.findActiveModulesByRoleId(roleId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Module> getActiveModulesByRoleName(String roleName) {
        log.info("Obteniendo módulos activos para el rol con nombre: {}", roleName);
        return roleModuleRepository.findActiveModulesByRoleName(roleName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Module> getActiveModulesByRoleNames(List<String> roleNames) {
        log.info("Obteniendo módulos activos para los roles con nombres: {}", roleNames);
        return roleModuleRepository.findActiveModulesByRoleNames(roleNames);
    }

    @Override
    @Transactional
    public List<RoleModule> assignModulesToRole(Long roleId, List<Long> moduleIds) {
        log.info("Asignando módulos {} al rol con ID: {}", moduleIds, roleId);
        
        // Verificar que el rol existe
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> {
                    log.error("No se encontró el rol con ID: {}", roleId);
                    return new IllegalArgumentException("Rol no encontrado con ID: " + roleId);
                });
        
        // Eliminar asignaciones existentes
        removeAllModulesFromRole(roleId);
        
        // Crear nuevas asignaciones
        List<RoleModule> newRoleModules = new ArrayList<>();
        
        for (Long moduleId : moduleIds) {
            moduleRepository.findById(moduleId)
                    .ifPresent(module -> {
                        RoleModule roleModule = new RoleModule();
                        roleModule.setRole(role);
                        roleModule.setModule(module);
                        newRoleModules.add(roleModuleRepository.save(roleModule));
                    });
        }
        
        log.info("Se asignaron {} módulos al rol con ID: {}", newRoleModules.size(), roleId);
        return newRoleModules;
    }

    @Override
    @Transactional
    public void removeAllModulesFromRole(Long roleId) {
        log.info("Eliminando todas las asignaciones de módulos para el rol con ID: {}", roleId);
        roleModuleRepository.deleteByRoleId(roleId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<RoleModule> findByRoleNameAndModuleName(String roleName, String moduleName) {
        log.info("Buscando asignación de módulo a rol por nombre de rol: {} y nombre de módulo: {}", roleName, moduleName);
        return roleModuleRepository.findByRoleNameAndModuleName(roleName, moduleName);
    }
}
