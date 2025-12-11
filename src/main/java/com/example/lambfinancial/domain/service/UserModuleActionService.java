package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.UserModuleAction;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de servicio para gestionar las asignaciones de acciones a usuarios específicos.
 */
public interface UserModuleActionService {
    
    /**
     * Asigna una acción a un usuario específico en un módulo.
     * 
     * @param userModuleAction La asignación a guardar
     * @return La asignación guardada con su ID asignado
     */
    UserModuleAction assignActionToUser(UserModuleAction userModuleAction);
    
    /**
     * Obtiene todas las asignaciones de acciones a usuarios.
     * 
     * @return Lista de todas las asignaciones
     */
    List<UserModuleAction> getAllUserModuleActions();
    
    /**
     * Busca una asignación por su ID.
     * 
     * @param id ID de la asignación
     * @return La asignación si existe
     */
    Optional<UserModuleAction> getUserModuleActionById(Long id);
    
    /**
     * Busca todas las asignaciones para un usuario específico.
     * Este método ahora debe obtener primero los userModuleIds asociados al usuario
     * y luego buscar las acciones por esos userModuleIds.
     * 
     * @param userId ID del usuario
     * @return Lista de asignaciones para el usuario
     */
    List<UserModuleAction> getActionsByUserId(String userId);
    
    /**
     * Busca todas las asignaciones para un conjunto de userModuleIds.
     * 
     * @param userModuleIds Lista de IDs de relaciones usuario-módulo
     * @return Lista de asignaciones para los userModuleIds
     */
    List<UserModuleAction> getActionsByUserModuleIds(List<Long> userModuleIds);
    
    /**
     * Busca todas las asignaciones para un módulo específico.
     * 
     * @param module El módulo
     * @return Lista de asignaciones para el módulo
     */
    List<UserModuleAction> getActionsByModule(Module module);
    
    /**
     * Busca todas las asignaciones para una acción específica.
     * 
     * @param action La acción
     * @return Lista de asignaciones para la acción
     */
    List<UserModuleAction> getUsersByAction(Action action);
    
    /**
     * Busca una asignación específica por usuario, módulo y acción.
     * 
     * @param userId ID del usuario
     * @param module El módulo
     * @param action La acción
     * @return La asignación si existe
     */
    Optional<UserModuleAction> findByUserIdAndModuleAndAction(String userId, Module module, Action action);
    
    /**
     * Elimina una asignación.
     * 
     * @param userModuleAction La asignación a eliminar
     */
    void removeUserModuleAction(UserModuleAction userModuleAction);
    
    /**
     * Elimina una asignación por su ID.
     * 
     * @param id ID de la asignación a eliminar
     */
    void removeUserModuleActionById(Long id);
    
    /**
     * Elimina todas las asignaciones para un usuario específico.
     * 
     * @param userId ID del usuario
     */
    void removeAllActionsFromUser(String userId);
    
    /**
     * Busca todas las asignaciones para un usuario y módulo específicos.
     * 
     * @param userId ID del usuario
     * @param moduleId ID del módulo
     * @return Lista de asignaciones para el usuario y módulo
     */
    List<UserModuleAction> getActionsByUserIdAndModuleId(String userId, Long moduleId);
    
    /**
     * Busca todas las asignaciones para un userModuleId específico.
     * 
     * @param userModuleId ID de la relación usuario-módulo
     * @return Lista de asignaciones para el userModuleId
     */
    List<UserModuleAction> getActionsByUserModuleId(Long userModuleId);
    
    /**
     * Obtiene los IDs de todos los módulos que tienen acciones asignadas.
     * 
     * @return Lista de IDs de módulos con acciones asignadas
     */
    List<Long> getModuleIdsWithAssignedActions();
}
