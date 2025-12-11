package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.model.Module;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de servicio para operaciones relacionadas con RoleModule.
 * Define las operaciones de negocio para la relación entre roles y módulos.
 */
public interface RoleModuleService {
    List<RoleModule> getAllRoleModules();
    Optional<RoleModule> getRoleModuleById(Long id);
    RoleModule createRoleModule(RoleModule roleModule);
    RoleModule updateRoleModule(Long id, RoleModule roleModule);
    void deleteRoleModule(Long id);
    
    /**
     * Obtiene todos los RoleModule asociados a un rol específico.
     * 
     * @param roleId ID del rol
     * @return Lista de RoleModule asociados al rol
     */
    List<RoleModule> getRoleModulesByRoleId(Long roleId);
    
    /**
     * Obtiene todos los RoleModule asociados a un módulo específico.
     * 
     * @param moduleId ID del módulo
     * @return Lista de RoleModule asociados al módulo
     */
    List<RoleModule> getRoleModulesByModuleId(Long moduleId);
    
    /**
     * Obtiene todos los módulos activos asociados a un rol específico.
     * 
     * @param roleId ID del rol
     * @return Lista de módulos activos asociados al rol
     */
    List<Module> getActiveModulesByRoleId(Long roleId);
    
    /**
     * Obtiene todos los módulos activos asociados a un nombre de rol específico.
     * 
     * @param roleName Nombre del rol
     * @return Lista de módulos activos asociados al nombre del rol
     */
    List<Module> getActiveModulesByRoleName(String roleName);
    
    /**
     * Obtiene todos los módulos activos asociados a una lista de nombres de roles.
     * 
     * @param roleNames Lista de nombres de roles
     * @return Lista de módulos activos asociados a los nombres de roles
     */
    List<Module> getActiveModulesByRoleNames(List<String> roleNames);
    
    /**
     * Asigna múltiples módulos a un rol.
     * 
     * @param roleId ID del rol
     * @param moduleIds Lista de IDs de módulos
     * @return Lista de RoleModule creados
     */
    List<RoleModule> assignModulesToRole(Long roleId, List<Long> moduleIds);
    
    /**
     * Elimina todas las asignaciones de módulos para un rol específico.
     * 
     * @param roleId ID del rol
     */
    void removeAllModulesFromRole(Long roleId);
    
    /**
     * Busca un RoleModule por el nombre del rol y el nombre del módulo.
     * 
     * @param roleName Nombre del rol
     * @param moduleName Nombre del módulo
     * @return RoleModule si se encuentra
     */
    Optional<RoleModule> findByRoleNameAndModuleName(String roleName, String moduleName);
}
