package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.infrastructure.persistence.entity.ActionEntity;
import com.example.lambfinancial.infrastructure.persistence.entity.RoleModuleActionEntity;
import com.example.lambfinancial.infrastructure.persistence.entity.RoleModuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad RoleModuleActionEntity.
 */
@Repository
public interface RoleModuleActionJpaRepository extends JpaRepository<RoleModuleActionEntity, Long> {
    
    /**
     * Busca todas las acciones asignadas a un rol-módulo específico.
     * 
     * @param roleModule El rol-módulo para el cual buscar acciones
     * @return Lista de entidades RoleModuleActionEntity
     */
    List<RoleModuleActionEntity> findByRoleModule(RoleModuleEntity roleModule);
    
    /**
     * Busca todas las asignaciones para una acción específica.
     * 
     * @param action La acción para la cual buscar asignaciones
     * @return Lista de entidades RoleModuleActionEntity
     */
    List<RoleModuleActionEntity> findByAction(ActionEntity action);
    
    /**
     * Busca una asignación específica de acción a un rol-módulo.
     * 
     * @param roleModule El rol-módulo
     * @param action La acción
     * @return La entidad RoleModuleActionEntity si existe
     */
    Optional<RoleModuleActionEntity> findByRoleModuleAndAction(RoleModuleEntity roleModule, ActionEntity action);
    
    /**
     * Elimina todas las asignaciones para un rol-módulo específico.
     * 
     * @param roleModule El rol-módulo para el cual eliminar asignaciones
     */
    void deleteByRoleModule(RoleModuleEntity roleModule);
    
    /**
     * Busca todas las asignaciones para un módulo específico por su ID.
     * 
     * @param moduleId El ID del módulo
     * @return Lista de entidades RoleModuleActionEntity
     */
    @Query("SELECT rma FROM RoleModuleActionEntity rma WHERE rma.roleModule.module.id = :moduleId")
    List<RoleModuleActionEntity> findByRoleModuleModuleId(@Param("moduleId") Long moduleId);
}
