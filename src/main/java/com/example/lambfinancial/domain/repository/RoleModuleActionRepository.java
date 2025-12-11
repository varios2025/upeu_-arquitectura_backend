package com.example.lambfinancial.domain.repository;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.model.RoleModuleAction;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de repositorio para el modelo de dominio RoleModuleAction.
 * Define las operaciones disponibles para manipular las asignaciones de acciones
 * a combinaciones de rol-módulo.
 */
public interface RoleModuleActionRepository {
    
    /**
     * Guarda una asignación de acción a un rol-módulo.
     * 
     * @param roleModuleAction La asignación a guardar
     * @return La asignación guardada
     */
    RoleModuleAction save(RoleModuleAction roleModuleAction);
    
    /**
     * Busca todas las asignaciones de acciones.
     * 
     * @return Lista de todas las asignaciones
     */
    List<RoleModuleAction> findAll();
    
    /**
     * Busca una asignación por su ID.
     * 
     * @param id El ID de la asignación
     * @return La asignación si existe
     */
    Optional<RoleModuleAction> findById(Long id);
    
    /**
     * Busca todas las asignaciones para un rol-módulo específico.
     * 
     * @param roleModule El rol-módulo
     * @return Lista de asignaciones
     */
    List<RoleModuleAction> findByRoleModule(RoleModule roleModule);
    
    /**
     * Busca todas las asignaciones para una acción específica.
     * 
     * @param action La acción
     * @return Lista de asignaciones
     */
    List<RoleModuleAction> findByAction(Action action);
    
    /**
     * Busca una asignación específica de acción a un rol-módulo.
     * 
     * @param roleModule El rol-módulo
     * @param action La acción
     * @return La asignación si existe
     */
    Optional<RoleModuleAction> findByRoleModuleAndAction(RoleModule roleModule, Action action);
    
    /**
     * Elimina una asignación.
     * 
     * @param roleModuleAction La asignación a eliminar
     */
    void delete(RoleModuleAction roleModuleAction);
    
    /**
     * Elimina una asignación por su ID.
     * 
     * @param id El ID de la asignación a eliminar
     */
    void deleteById(Long id);
    
    /**
     * Elimina todas las asignaciones para un rol-módulo específico.
     * 
     * @param roleModule El rol-módulo
     */
    void deleteByRoleModule(RoleModule roleModule);
    
    /**
     * Busca todas las asignaciones para un módulo específico por su ID.
     * 
     * @param moduleId El ID del módulo
     * @return Lista de asignaciones para el módulo
     */
    List<RoleModuleAction> findByRoleModuleModuleId(Long moduleId);
}
