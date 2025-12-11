package com.example.lambfinancial.domain.repository;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.UserModuleAction;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de repositorio para el modelo UserModuleAction.
 * Define las operaciones de acceso a datos para las asignaciones de acciones a usuarios específicos.
 */
public interface UserModuleActionRepository {
    
    /**
     * Guarda una asignación de acción a un usuario específico.
     * 
     * @param userModuleAction La asignación a guardar
     * @return La asignación guardada con su ID asignado
     */
    UserModuleAction save(UserModuleAction userModuleAction);
    
    /**
     * Obtiene todas las asignaciones de acciones a usuarios.
     * 
     * @return Lista de todas las asignaciones
     */
    List<UserModuleAction> findAll();
    
    /**
     * Busca una asignación por su ID.
     * 
     * @param id ID de la asignación
     * @return La asignación si existe
     */
    Optional<UserModuleAction> findById(Long id);
    
    /**
     * Busca todas las asignaciones para un conjunto de userModuleIds.
     * 
     * @param userModuleIds Lista de IDs de relaciones usuario-módulo
     * @return Lista de asignaciones para los userModuleIds
     */
    List<UserModuleAction> findByUserModuleIds(List<Long> userModuleIds);
    
    /**
     * Busca todas las asignaciones para un módulo específico.
     * 
     * @param module El módulo
     * @return Lista de asignaciones para el módulo
     */
    List<UserModuleAction> findByModule(Module module);
    
    /**
     * Busca todas las asignaciones para una acción específica.
     * 
     * @param action La acción
     * @return Lista de asignaciones para la acción
     */
    List<UserModuleAction> findByAction(Action action);
    
    /**
     * Busca una asignación específica por usuario, módulo y acción.
     * Este método ahora debe buscar primero el userModuleId correspondiente
     * y luego buscar la asignación por userModuleId y action.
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
    void delete(UserModuleAction userModuleAction);
    
    /**
     * Elimina una asignación por su ID.
     * 
     * @param id ID de la asignación a eliminar
     */
    void deleteById(Long id);
    
    /**
     * Elimina todas las asignaciones para un usuario específico.
     * Este método ahora debe obtener primero los userModuleIds asociados al usuario
     * y luego eliminar las asignaciones por esos userModuleIds.
     * 
     * @param userId ID del usuario
     */
    void deleteByUserId(String userId);
    
    /**
     * Busca todas las asignaciones para un usuario y módulo específicos.
     * Este método ahora debe obtener primero el userModuleId correspondiente
     * y luego buscar las asignaciones por ese userModuleId.
     * 
     * @param userId ID del usuario
     * @param moduleId ID del módulo
     * @return Lista de asignaciones para el usuario y módulo
     */
    List<UserModuleAction> findByUserIdAndModuleId(String userId, Long moduleId);
    
    /**
     * Busca todas las asignaciones para un userModuleId específico.
     * 
     * @param userModuleId ID de la relación usuario-módulo
     * @return Lista de asignaciones para el userModuleId
     */
    List<UserModuleAction> findByUserModuleId(Long userModuleId);
    
    /**
     * Obtiene los IDs de todos los módulos que tienen acciones asignadas.
     * 
     * @return Lista de IDs de módulos con acciones asignadas
     */
    List<Long> findModuleIdsWithAssignedActions();
}
