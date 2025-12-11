package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.infrastructure.persistence.entity.ModuleActionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio JPA para operaciones CRUD en la entidad ModuleActionEntity.
 */
public interface ModuleActionJpaRepository extends JpaRepository<ModuleActionEntity, Long> {
    
    /**
     * Encuentra todas las relaciones ModuleAction para un módulo específico.
     * 
     * @param moduleId ID del módulo
     * @return Lista de entidades ModuleAction
     */
    List<ModuleActionEntity> findByModuleId(Long moduleId);
    
    /**
     * Encuentra todas las relaciones ModuleAction para una acción específica.
     * 
     * @param actionId ID de la acción
     * @return Lista de entidades ModuleAction
     */
    List<ModuleActionEntity> findByActionId(Long actionId);
    
    /**
     * Verifica si existe una relación entre un módulo y una acción específicos.
     * 
     * @param moduleId ID del módulo
     * @param actionId ID de la acción
     * @return true si existe la relación, false en caso contrario
     */
    boolean existsByModuleIdAndActionId(Long moduleId, Long actionId);
}
