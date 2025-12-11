package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.infrastructure.persistence.entity.ModuleEntity;
import com.example.lambfinancial.infrastructure.persistence.entity.RoleModuleEntity;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio JPA para operaciones CRUD en la entidad RoleModuleEntity.
 */
@Repository
public interface RoleModuleJpaRepository extends JpaRepository<RoleModuleEntity, Long> {
    
    /**
     * Encuentra todos los RoleModuleEntity asociados a un rol específico.
     * 
     * @param roleId ID del rol
     * @return Lista de RoleModuleEntity asociados al rol
     */
    List<RoleModuleEntity> findByRoleId(Long roleId);
    
    /**
     * Encuentra todos los RoleModuleEntity asociados a un módulo específico.
     * 
     * @param moduleId ID del módulo
     * @return Lista de RoleModuleEntity asociados al módulo
     */
    List<RoleModuleEntity> findByModuleId(Long moduleId);
    
    /**
     * Encuentra todos los módulos activos asociados a un rol específico.
     * 
     * @param roleId ID del rol
     * @return Lista de ModuleEntity activos asociados al rol
     */
    @Query("SELECT DISTINCT m FROM ModuleEntity m " +
           "JOIN RoleModuleEntity rm ON m.id = rm.module.id " +
           "WHERE rm.role.id = :roleId " +
           "ORDER BY m.id")
    List<ModuleEntity> findActiveModulesByRoleId(@Param("roleId") Long roleId);
    
    /**
     * Encuentra todos los módulos activos asociados a un nombre de rol específico.
     * 
     * @param roleName Nombre del rol
     * @return Lista de ModuleEntity activos asociados al nombre del rol
     */
    @Query("SELECT DISTINCT m FROM ModuleEntity m " +
           "JOIN RoleModuleEntity rm ON m.id = rm.module.id " +
           "JOIN rm.role r " +
           "WHERE r.name = :roleName " +
           "ORDER BY m.id")
    List<ModuleEntity> findActiveModulesByRoleName(@Param("roleName") String roleName);
    
    /**
     * Encuentra todos los módulos activos asociados a una lista de nombres de roles.
     * 
     * @param roleNames Lista de nombres de roles
     * @return Lista de ModuleEntity activos asociados a los nombres de roles
     */
    @Query("SELECT DISTINCT m FROM ModuleEntity m " +
           "JOIN RoleModuleEntity rm ON m.id = rm.module.id " +
           "JOIN rm.role r " +
           "WHERE r.name IN :roleNames " +
           "ORDER BY m.id")
    List<ModuleEntity> findActiveModulesByRoleNames(@Param("roleNames") List<String> roleNames);
    
    /**
     * Elimina todas las asociaciones de RoleModuleEntity para un rol específico.
     * 
     * @param roleId ID del rol
     */
    @Modifying
    @Query("DELETE FROM RoleModuleEntity rm WHERE rm.role.id = :roleId")
    void deleteByRoleId(@Param("roleId") Long roleId);
    
    /**
     * Encuentra un RoleModuleEntity por su roleId y moduleId.
     * 
     * @param roleId ID del rol
     * @param moduleId ID del módulo
     * @return Optional que contiene el RoleModuleEntity si se encuentra
     */
    Optional<RoleModuleEntity> findByRoleIdAndModuleId(Long roleId, Long moduleId);
    
    /**
     * Encuentra un RoleModuleEntity por el nombre del rol y el nombre del módulo.
     * 
     * @param roleName Nombre del rol
     * @param moduleName Nombre del módulo
     * @return Optional que contiene el RoleModuleEntity si se encuentra
     */
    @Query("SELECT rm FROM RoleModuleEntity rm " +
           "JOIN rm.role r " +
           "JOIN rm.module m " +
           "WHERE r.name = :roleName AND m.name = :moduleName")
    Optional<RoleModuleEntity> findByRoleNameAndModuleName(
            @Param("roleName") String roleName, 
            @Param("moduleName") String moduleName);
}
