package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.model.RoleModuleAction;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de servicio para operaciones relacionadas con las asignaciones de acciones a rol-módulos.
 */
public interface RoleModuleActionService {
    
    /**
     * Asigna una acción a un rol-módulo.
     * 
     * @param roleModuleAction La asignación a crear
     * @return La asignación creada
     */
    RoleModuleAction assignActionToRoleModule(RoleModuleAction roleModuleAction);
    
    /**
     * Obtiene todas las asignaciones de acciones a rol-módulos.
     * 
     * @return Lista de todas las asignaciones
     */
    List<RoleModuleAction> getAllRoleModuleActions();
    
    /**
     * Obtiene una asignación por su ID.
     * 
     * @param id El ID de la asignación
     * @return La asignación si existe
     */
    Optional<RoleModuleAction> getRoleModuleActionById(Long id);
    
    /**
     * Obtiene todas las acciones asignadas a un rol-módulo específico.
     * 
     * @param roleModule El rol-módulo
     * @return Lista de asignaciones
     */
    List<RoleModuleAction> getActionsByRoleModule(RoleModule roleModule);
    
    /**
     * Obtiene todas las asignaciones para una acción específica.
     * 
     * @param action La acción
     * @return Lista de asignaciones
     */
    List<RoleModuleAction> getRoleModulesByAction(Action action);
    
    /**
     * Verifica si una acción está asignada a un rol-módulo específico.
     * 
     * @param roleModule El rol-módulo
     * @param action La acción
     * @return true si la acción está asignada, false en caso contrario
     */
    boolean isActionAssignedToRoleModule(RoleModule roleModule, Action action);
    
    /**
     * Elimina una asignación.
     * 
     * @param roleModuleAction La asignación a eliminar
     */
    void removeRoleModuleAction(RoleModuleAction roleModuleAction);
    
    /**
     * Elimina una asignación por su ID.
     * 
     * @param id El ID de la asignación a eliminar
     */
    void removeRoleModuleActionById(Long id);
    
    /**
     * Elimina todas las asignaciones para un rol-módulo específico.
     * 
     * @param roleModule El rol-módulo
     */
    void removeAllActionsFromRoleModule(RoleModule roleModule);
}
