package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.ModuleAction;

import java.util.List;
import java.util.Optional;

/**
 * Servicio de dominio para la gestión de ModuleAction.
 */
public interface ModuleActionService {
    
    /**
     * Asigna una acción a un módulo.
     * 
     * @param moduleAction El moduleAction a crear
     * @return El moduleAction creado
     */
    ModuleAction assignActionToModule(ModuleAction moduleAction);
    
    /**
     * Busca un ModuleAction por su ID.
     * 
     * @param id El ID del ModuleAction
     * @return El ModuleAction si existe
     */
    Optional<ModuleAction> findById(Long id);
    
    /**
     * Obtiene todas las acciones asignadas a un módulo.
     * 
     * @param moduleId El ID del módulo
     * @return Lista de acciones asignadas al módulo
     */
    List<Action> getActionsByModuleId(Long moduleId);
    
    /**
     * Obtiene todas las relaciones ModuleAction para un módulo.
     * 
     * @param moduleId El ID del módulo
     * @return Lista de ModuleAction para el módulo
     */
    List<ModuleAction> getModuleActionsByModuleId(Long moduleId);
    
    /**
     * Elimina la asignación de una acción a un módulo.
     * 
     * @param moduleId El ID del módulo
     * @param actionId El ID de la acción
     * @return true si se eliminó la asignación, false si no existía
     */
    boolean removeActionFromModule(Long moduleId, Long actionId);
    
    /**
     * Elimina una relación ModuleAction.
     * 
     * @param moduleAction El moduleAction a eliminar
     */
    void removeModuleAction(ModuleAction moduleAction);
    
    /**
     * Verifica si una acción está asignada a un módulo.
     * 
     * @param module El módulo
     * @param action La acción
     * @return true si la acción está asignada al módulo, false en caso contrario
     */
    boolean isActionAssignedToModule(Module module, Action action);
}
