package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.CasbinRule;
import com.example.lambfinancial.domain.model.RoleModuleAction;

/**
 * Servicio para sincronizar permisos entre la tabla role_module_action y Casbin.
 */
public interface PermissionSyncService {
    
    /**
     * Sincroniza todas las políticas de Casbin desde la tabla role_module_action.
     * 
     * @return Número de políticas creadas
     */
    int syncAllPermissions();
    
    /**
     * Sincroniza directamente desde role_module_action usando el código del módulo como recurso.
     * 
     * @return Número de políticas creadas
     */
    int syncDirectlyFromRoleModuleAction();
    
    /**
     * Añade un permiso a Casbin basado en una relación role_module_action.
     * 
     * @param roleModuleAction La relación role_module_action
     * @return La regla Casbin creada
     */
    CasbinRule addPermission(RoleModuleAction roleModuleAction);
    
    /**
     * Elimina un permiso de Casbin basado en una relación role_module_action.
     * 
     * @param roleModuleAction La relación role_module_action
     * @return true si se eliminó el permiso, false en caso contrario
     */
    boolean removePermission(RoleModuleAction roleModuleAction);
    
    /**
     * Elimina un permiso de Casbin basado en el rol, módulo y acción.
     * 
     * @param roleName Nombre del rol
     * @param moduleCode Código del módulo
     * @param actionName Nombre de la acción
     * @return true si se eliminó el permiso, false en caso contrario
     */
    boolean removePermission(String roleName, String moduleCode, String actionName);
    
    /**
     * Recarga las políticas de Casbin.
     */
    void reloadPolicies();
}
