package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.infrastructure.persistence.entity.ActionEntity;
import com.example.lambfinancial.infrastructure.persistence.entity.UserModuleActionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad UserModuleActionEntity.
 */
@Repository
public interface UserModuleActionJpaRepository extends JpaRepository<UserModuleActionEntity, Long> {
    
    // Ya no se busca directamente por userId, ahora se debe buscar por userModuleId
    
    /**
     * Busca todas las asignaciones para un userModuleId específico.
     * 
     * @param userModuleId ID de la relación usuario-módulo
     * @return Lista de asignaciones para el userModuleId
     */
    List<UserModuleActionEntity> findByUserModuleId(Long userModuleId);
    
    /**
     * Busca todas las asignaciones para una acción específica.
     * 
     * @param action La acción
     * @return Lista de asignaciones para la acción
     */
    List<UserModuleActionEntity> findByAction(ActionEntity action);
    
    /**
     * Busca una asignación específica por userModuleId y acción.
     * 
     * @param userModuleId ID de la relación usuario-módulo
     * @param action La acción
     * @return La asignación si existe
     */
    Optional<UserModuleActionEntity> findByUserModuleIdAndAction(Long userModuleId, ActionEntity action);
    
    // Ya no se elimina directamente por userId, ahora se debe eliminar por userModuleId
    
    /**
     * Busca todas las asignaciones para un conjunto de userModuleIds.
     * 
     * @param userModuleIds Lista de IDs de relaciones usuario-módulo
     * @return Lista de asignaciones para los userModuleIds
     */
    List<UserModuleActionEntity> findByUserModuleIdIn(List<Long> userModuleIds);
    
    /**
     * Obtiene los IDs de todos los módulos que tienen acciones asignadas.
     * Utiliza una consulta JPQL para obtener los IDs de módulos únicos desde UserModule.
     * 
     * @return Lista de IDs de módulos con acciones asignadas
     */
    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT um.module.id FROM UserModuleEntity um JOIN UserModuleActionEntity uma ON uma.userModuleId = um.id")
    List<Long> findModuleIdsWithAssignedActions();
    

}
