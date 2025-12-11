package com.example.lambfinancial.domain.repository;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.ModuleAction;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la gestión de ModuleAction.
 */
public interface ModuleActionRepository {
    
    /**
     * Guarda un ModuleAction en el repositorio.
     * 
     * @param moduleAction El ModuleAction a guardar
     * @return El ModuleAction guardado
     */
    ModuleAction save(ModuleAction moduleAction);
    
    /**
     * Encuentra un ModuleAction por su ID.
     * 
     * @param id El ID del ModuleAction
     * @return El ModuleAction encontrado, o un Optional vacío si no existe
     */
    Optional<ModuleAction> findById(Long id);
    
    /**
     * Lista todos los ModuleAction para un módulo específico.
     * 
     * @param moduleId El ID del módulo
     * @return Lista de ModuleAction para el módulo
     */
    List<ModuleAction> findByModuleId(Long moduleId);
    
    /**
     * Lista todos los ModuleAction para una acción específica.
     * 
     * @param actionId El ID de la acción
     * @return Lista de ModuleAction para la acción
     */
    List<ModuleAction> findByActionId(Long actionId);
    
    /**
     * Lista todos los ModuleAction.
     * 
     * @return Lista de todos los ModuleAction
     */
    List<ModuleAction> findAll();
    
    /**
     * Elimina un ModuleAction por su ID.
     * 
     * @param id El ID del ModuleAction a eliminar
     */
    void deleteById(Long id);
    
    /**
     * Verifica si existe una relación entre un módulo y una acción.
     * 
     * @param moduleId El ID del módulo
     * @param actionId El ID de la acción
     * @return true si existe la relación, false en caso contrario
     */
    boolean existsByModuleIdAndActionId(Long moduleId, Long actionId);
}
