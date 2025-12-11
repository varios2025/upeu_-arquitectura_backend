package com.example.lambfinancial.domain.repository;

import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.model.Module;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de repositorio para operaciones relacionadas con RoleModule.
 * Define las operaciones de persistencia para el modelo de dominio RoleModule.
 */
public interface RoleModuleRepository {
    List<RoleModule> findAll();
    Optional<RoleModule> findById(Long id);
    RoleModule save(RoleModule roleModule);
    void deleteById(Long id);
    
    /**
     * Encuentra todos los RoleModule asociados a un rol específico.
     * 
     * @param roleId ID del rol
     * @return Lista de RoleModule asociados al rol
     */
    List<RoleModule> findByRoleId(Long roleId);
    
    /**
     * Encuentra todos los RoleModule asociados a un módulo específico.
     * 
     * @param moduleId ID del módulo
     * @return Lista de RoleModule asociados al módulo
     */
    List<RoleModule> findByModuleId(Long moduleId);
    
    /**
     * Encuentra todos los módulos activos asociados a un rol específico.
     * 
     * @param roleId ID del rol
     * @return Lista de módulos activos asociados al rol
     */
    List<Module> findActiveModulesByRoleId(Long roleId);
    
    /**
     * Encuentra todos los módulos activos asociados a un nombre de rol específico.
     * 
     * @param roleName Nombre del rol
     * @return Lista de módulos activos asociados al nombre del rol
     */
    List<Module> findActiveModulesByRoleName(String roleName);
    
    /**
     * Encuentra todos los módulos activos asociados a una lista de nombres de roles.
     * 
     * @param roleNames Lista de nombres de roles
     * @return Lista de módulos activos asociados a los nombres de roles
     */
    List<Module> findActiveModulesByRoleNames(List<String> roleNames);
    
    /**
     * Elimina todas las asociaciones de RoleModule para un rol específico.
     * 
     * @param roleId ID del rol
     */
    void deleteByRoleId(Long roleId);
    
    /**
     * Encuentra un RoleModule por su roleId y moduleId.
     * 
     * @param roleId ID del rol
     * @param moduleId ID del módulo
     * @return Optional que contiene el RoleModule si se encuentra
     */
    Optional<RoleModule> findByRoleIdAndModuleId(Long roleId, Long moduleId);
    
    /**
     * Encuentra un RoleModule por el nombre del rol y el nombre del módulo.
     * 
     * @param roleName Nombre del rol
     * @param moduleName Nombre del módulo
     * @return Optional que contiene el RoleModule si se encuentra
     */
    Optional<RoleModule> findByRoleNameAndModuleName(String roleName, String moduleName);
}
