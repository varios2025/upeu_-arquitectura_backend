package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.model.RoleModuleAction;
import com.example.lambfinancial.domain.service.RoleService;
import com.example.lambfinancial.interfaces.dto.ActionDTO;
import com.example.lambfinancial.interfaces.dto.RoleWithModulesAndActionsDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Caso de uso para la gestión de roles.
 * Implementa la lógica de negocio relacionada con los roles,
 * orquestando las operaciones entre el dominio y la infraestructura.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RoleUseCase {
    
    private final RoleService roleService;
    private final RoleModuleUseCase roleModuleUseCase;
    private final RoleModuleActionUseCase roleModuleActionUseCase;
    
    /**
     * Busca un rol por su nombre
     * 
     * @param name Nombre del rol
     * @return Optional que contiene el rol si se encuentra
     */
    public Optional<Role> findByName(String name) {
        return roleService.findByName(name);
    }
    
    /**
     * Busca un rol por su ID
     * 
     * @param id ID del rol
     * @return Optional que contiene el rol si se encuentra
     */
    public Optional<Role> findById(Long id) {
        return roleService.findById(id);
    }
    
    /**
     * Alias para findById, para mantener consistencia con otros métodos
     * 
     * @param id ID del rol
     * @return Optional que contiene el rol si se encuentra
     */
    public Optional<Role> getRoleById(Long id) {
        return findById(id);
    }
    
    /**
     * Obtiene todos los roles
     * 
     * @return Lista de todos los roles
     */
    public List<Role> findAll() {
        return roleService.findAll();
    }
    
    /**
     * Crea un nuevo rol
     * 
     * @param role Rol a crear
     * @return Rol creado
     */
    @Transactional
    public Role createRole(Role role) {
        log.info("Creando nuevo rol: {}", role.getName());
        return roleService.createRole(role);
    }
    
    /**
     * Actualiza un rol existente
     * 
     * @param id ID del rol a actualizar
     * @param role Datos actualizados del rol
     * @return Rol actualizado
     */
    @Transactional
    public Role updateRole(Long id, Role role) {
        log.info("Actualizando rol con ID: {}", id);
        return roleService.updateRole(id, role);
    }
    
    /**
     * Elimina un rol por su ID
     * 
     * @param id ID del rol a eliminar
     */
    @Transactional
    public void deleteRole(Long id) {
        log.info("Eliminando rol con ID: {}", id);
        roleService.delete(id);
    }
    
    /**
     * Obtiene todos los roles junto con el conteo de módulos asignados a cada rol.
     * 
     * @return Mapa con todos los roles y un mapa con el conteo de módulos por cada rol
     */
    public Map<String, Object> getAllRolesWithModuleCount() {
        log.info("Obteniendo todos los roles con el conteo de módulos asignados");
        
        // Obtener todos los roles
        List<Role> roles = findAll();
        
        // Obtener el conteo de módulos para cada rol
        Map<Long, Integer> moduleCountByRoleId = new HashMap<>();
        
        for (Role role : roles) {
            List<RoleModule> roleModules = roleModuleUseCase.getRoleModulesByRoleId(role.getId());
            moduleCountByRoleId.put(role.getId(), roleModules.size());
        }
        
        // Crear el mapa de respuesta
        Map<String, Object> response = new HashMap<>();
        response.put("roles", roles);
        response.put("moduleCounts", moduleCountByRoleId);
        
        return response;
    }
    
    /**
     * Obtiene un rol por su ID junto con todos sus módulos asignados y las acciones asociadas a cada módulo.
     * 
     * @param roleId ID del rol
     * @return Mapa con el rol, sus módulos y las acciones por módulo, o null si no existe el rol
     */
    public Map<String, Object> getRoleWithModulesAndActions(Long roleId) {
        log.info("Obteniendo rol con ID {} junto con sus módulos y acciones", roleId);
        
        // Obtener el rol
        Optional<Role> optionalRole = findById(roleId);
        if (!optionalRole.isPresent()) {
            return null;
        }
        
        Role role = optionalRole.get();
        
        // Obtener todos los módulos asignados a este rol
        List<RoleModule> roleModules = roleModuleUseCase.getRoleModulesByRoleId(roleId);
        
        // Obtener las acciones para cada módulo
        Map<Long, List<RoleModuleAction>> moduleActionsMap = new HashMap<>();
        
        for (RoleModule roleModule : roleModules) {
            List<RoleModuleAction> actions = roleModuleActionUseCase.getRoleModuleActionsByRoleModuleId(roleModule.getId());
            moduleActionsMap.put(roleModule.getId(), actions);
        }
        
        // Crear el mapa de respuesta
        Map<String, Object> response = new HashMap<>();
        response.put("role", role);
        response.put("roleModules", roleModules);
        response.put("moduleActions", moduleActionsMap);
        
        return response;
    }
    
    /**
     * Sincroniza roles de Keycloak con la base de datos
     * 
     * @param keycloakRoles Lista de nombres de roles de Keycloak
     * @return Lista de roles sincronizados
     */
    @Transactional
    public List<Role> syncKeycloakRoles(List<String> keycloakRoles) {
        log.info("Sincronizando roles de Keycloak con la base de datos");
        return roleService.syncKeycloakRoles(keycloakRoles);
    }
    
    /**
     * Sincroniza roles de la base de datos con Keycloak
     * 
     * @return Lista de roles sincronizados
     */
    @Transactional
    public List<Role> syncDatabaseRolesToKeycloak() {
        log.info("Sincronizando roles de la base de datos con Keycloak");
        return roleService.syncDatabaseRolesToKeycloak();
    }
    
    /**
     * Realiza una sincronización bidireccional de roles
     * 
     * @return Lista de roles sincronizados
     */
    @Transactional
    public List<Role> syncBidirectional() {
        log.info("Realizando sincronización bidireccional de roles");
        return roleService.syncBidirectional();
    }
    
    /**
     * Actualiza las asignaciones de módulos y acciones para un rol
     * 
     * @param roleId ID del rol a actualizar
     * @param modules Lista de módulos con su estado de asignación y acciones
     * @return Mapa con el rol actualizado, sus módulos y acciones
     */
    @Transactional
    public Map<String, Object> updateRoleModulesAndActions(Long roleId, List<RoleWithModulesAndActionsDTO.ModuleWithActionsDTO> modules) {
        log.info("Actualizando asignaciones de módulos y acciones para el rol con ID: {}", roleId);
        
        // Obtener el rol
        Role role = roleService.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado con ID: " + roleId));
        
        // Procesar cada módulo del DTO usando el roleModuleId para operaciones más eficientes
        for (RoleWithModulesAndActionsDTO.ModuleWithActionsDTO moduleDto : modules) {
            Long moduleId = moduleDto.getId();
            Boolean assigned = moduleDto.getAssigned() != null ? moduleDto.getAssigned() : false;
            Long roleModuleId = moduleDto.getRoleModuleId();
            
            // Si tiene ID de relación, es una asignación existente
            if (roleModuleId != null) {
                // Si assigned es false, eliminar la asignación
                if (!assigned) {
                    roleModuleUseCase.deleteRoleModule(roleModuleId);
                    log.info("Módulo {} desasignado del rol {} usando ID de relación {}", 
                            moduleId, roleId, roleModuleId);
                } else {
                    // Procesar las acciones del módulo usando el ID de relación existente
                    RoleModule roleModule = roleModuleUseCase.getRoleModuleById(roleModuleId)
                        .orElseThrow(() -> new IllegalArgumentException("RoleModule no encontrado con ID: " + roleModuleId));
                    processActionsForModule(roleModule, moduleDto.getActions());
                }
            } 
            // Si no tiene ID de relación pero assigned es true, crear nueva asignación
            else if (assigned) {
                // Crear la asignación del módulo al rol
                Module module = new Module();
                module.setId(moduleId);
                
                RoleModule newRoleModule = roleModuleUseCase.assignRoleToModule(module, role);
                log.info("Módulo {} asignado al rol {}", moduleId, roleId);
                
                // Procesar las acciones del módulo
                processActionsForModule(newRoleModule, moduleDto.getActions());
            }
        }
        
        // Retornar los datos actualizados
        return getRoleWithModulesAndActions(roleId);
    }
    
    /**
     * Procesa las asignaciones de acciones para un módulo específico de un rol
     * 
     * @param roleModule La asignación de módulo-rol
     * @param actionDtos Lista de acciones con su estado de asignación
     */
    private void processActionsForModule(RoleModule roleModule, List<ActionDTO> actionDtos) {
        if (actionDtos == null || actionDtos.isEmpty()) {
            return;
        }
        
        // Procesar cada acción del DTO usando el moduleRoleActionId para operaciones más eficientes
        for (ActionDTO actionDto : actionDtos) {
            Long actionId = actionDto.getId();
            Boolean assigned = actionDto.getAssigned() != null ? actionDto.getAssigned() : false;
            Long moduleRoleActionId = actionDto.getModuleRoleActionId();
            
            // Si tiene ID de relación, es una asignación existente
            if (moduleRoleActionId != null) {
                // Si assigned es false, eliminar la asignación
                if (!assigned) {
                    roleModuleActionUseCase.deleteRoleModuleAction(moduleRoleActionId);
                    log.info("Acción {} desasignada del módulo-rol {} usando ID de relación {}", 
                            actionId, roleModule.getId(), moduleRoleActionId);
                }
                // Si assigned es true, no hacemos nada (mantener la asignación)
            } 
            // Si no tiene ID de relación pero assigned es true, crear nueva asignación
            else if (assigned) {
                roleModuleActionUseCase.assignActionToRoleModule(roleModule.getId(), actionId);
                log.info("Acción {} asignada al módulo-rol {}", actionId, roleModule.getId());
            }
        }
    }
}
