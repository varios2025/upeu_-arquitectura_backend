package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.service.RoleModuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Caso de uso para operaciones relacionadas con la asignación de módulos a roles.
 * Orquesta las operaciones de negocio utilizando el servicio de dominio.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RoleModuleUseCase {

    private final RoleModuleService roleModuleService;

    /**
     * Obtiene todas las asignaciones de módulos a roles.
     *
     * @return Lista de todas las asignaciones de módulos a roles
     */
    public List<RoleModule> getAllRoleModules() {
        log.info("Caso de uso: Obteniendo todas las asignaciones de módulos a roles");
        return roleModuleService.getAllRoleModules();
    }

    /**
     * Obtiene una asignación de módulo a rol por su ID.
     *
     * @param id ID de la asignación a obtener
     * @return Optional con la asignación si existe, o vacío si no existe
     */
    public Optional<RoleModule> getRoleModuleById(Long id) {
        log.info("Caso de uso: Obteniendo asignación de módulo a rol con ID: {}", id);
        return roleModuleService.getRoleModuleById(id);
    }

    /**
     * Crea una nueva asignación de módulo a rol.
     *
     * @param roleModule Datos de la asignación a crear
     * @return La asignación creada
     */
    public RoleModule createRoleModule(RoleModule roleModule) {
        log.info("Caso de uso: Creando nueva asignación de módulo a rol");
        return roleModuleService.createRoleModule(roleModule);
    }

    /**
     * Actualiza una asignación de módulo a rol existente.
     *
     * @param id ID de la asignación a actualizar
     * @param roleModule Datos actualizados de la asignación
     * @return La asignación actualizada
     */
    public RoleModule updateRoleModule(Long id, RoleModule roleModule) {
        log.info("Caso de uso: Actualizando asignación de módulo a rol con ID: {}", id);
        return roleModuleService.updateRoleModule(id, roleModule);
    }

    /**
     * Elimina una asignación de módulo a rol por su ID.
     *
     * @param id ID de la asignación a eliminar
     */
    public void deleteRoleModule(Long id) {
        log.info("Caso de uso: Eliminando asignación de módulo a rol con ID: {}", id);
        roleModuleService.deleteRoleModule(id);
    }

    /**
     * Obtiene todas las asignaciones de módulos para un rol específico.
     *
     * @param roleId ID del rol
     * @return Lista de asignaciones para el rol especificado
     */
    public List<RoleModule> getRoleModulesByRoleId(Long roleId) {
        log.info("Caso de uso: Obteniendo asignaciones de módulos para el rol con ID: {}", roleId);
        return roleModuleService.getRoleModulesByRoleId(roleId);
    }

    /**
     * Obtiene todas las asignaciones de roles para un módulo específico.
     *
     * @param moduleId ID del módulo
     * @return Lista de asignaciones para el módulo especificado
     */
    public List<RoleModule> getRoleModulesByModuleId(Long moduleId) {
        log.info("Caso de uso: Obteniendo asignaciones de roles para el módulo con ID: {}", moduleId);
        return roleModuleService.getRoleModulesByModuleId(moduleId);
    }

    /**
     * Obtiene todos los módulos activos para un rol específico.
     *
     * @param roleId ID del rol
     * @return Lista de módulos activos para el rol especificado
     */
    public List<Module> getActiveModulesByRoleId(Long roleId) {
        log.info("Caso de uso: Obteniendo módulos activos para el rol con ID: {}", roleId);
        return roleModuleService.getActiveModulesByRoleId(roleId);
    }

    /**
     * Obtiene todos los módulos activos para un rol específico por su nombre.
     *
     * @param roleName Nombre del rol
     * @return Lista de módulos activos para el rol especificado
     */
    public List<Module> getActiveModulesByRoleName(String roleName) {
        log.info("Caso de uso: Obteniendo módulos activos para el rol con nombre: {}", roleName);
        return roleModuleService.getActiveModulesByRoleName(roleName);
    }

    /**
     * Obtiene todos los módulos activos para una lista de roles por sus nombres.
     *
     * @param roleNames Lista de nombres de roles
     * @return Lista de módulos activos para los roles especificados
     */
    public List<Module> getActiveModulesByRoleNames(List<String> roleNames) {
        log.info("Caso de uso: Obteniendo módulos activos para los roles con nombres: {}", roleNames);
        return roleModuleService.getActiveModulesByRoleNames(roleNames);
    }

    /**
     * Asigna múltiples módulos a un rol.
     *
     * @param roleId ID del rol
     * @param moduleIds Lista de IDs de módulos
     * @return Lista de asignaciones creadas
     */
    public List<RoleModule> assignModulesToRole(Long roleId, List<Long> moduleIds) {
        log.info("Caso de uso: Asignando módulos {} al rol con ID: {}", moduleIds, roleId);
        return roleModuleService.assignModulesToRole(roleId, moduleIds);
    }

    /**
     * Elimina todas las asignaciones de módulos para un rol específico.
     *
     * @param roleId ID del rol
     */
    public void removeAllModulesFromRole(Long roleId) {
        log.info("Caso de uso: Eliminando todas las asignaciones de módulos para el rol con ID: {}", roleId);
        roleModuleService.removeAllModulesFromRole(roleId);
    }
    
    /**
     * Asigna un rol a un módulo.
     * 
     * @param module El módulo al que se asignará el rol
     * @param role El rol que se asignará al módulo
     * @return La asignación creada
     */
    @Transactional
    public RoleModule assignRoleToModule(Module module, Role role) {
        log.info("Caso de uso: Asignando rol {} al módulo {}", role.getName(), module.getName());
        
        // Verificar si ya existe la asignación
        List<RoleModule> existingAssignments = roleModuleService.getRoleModulesByModuleId(module.getId());
        Optional<RoleModule> existingAssignment = existingAssignments.stream()
                .filter(rm -> rm.getRole().getId().equals(role.getId()))
                .findFirst();
        
        if (existingAssignment.isPresent()) {
            log.info("La asignación ya existe, devolviendo la existente");
            return existingAssignment.get();
        }
        
        // Crear nueva asignación
        RoleModule roleModule = new RoleModule();
        roleModule.setModule(module);
        roleModule.setRole(role);
        
        return roleModuleService.createRoleModule(roleModule);
    }
}
