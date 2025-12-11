package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.infrastructure.persistence.entity.UserModuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad UserModuleEntity.
 * Proporciona operaciones CRUD básicas y consultas personalizadas.
 */
@Repository
public interface UserModuleJpaRepository extends JpaRepository<UserModuleEntity, Long> {
    
    /**
     * Busca todas las relaciones usuario-módulo para un usuario específico.
     * 
     * @param userId ID del usuario
     * @return Lista de entidades UserModuleEntity para el usuario
     */
    List<UserModuleEntity> findByUserId(String userId);
    
    /**
     * Busca una relación usuario-módulo específica por usuario y módulo.
     * 
     * @param userId ID del usuario
     * @param moduleId ID del módulo
     * @return La entidad UserModuleEntity encontrada, o un Optional vacío si no existe
     */
    Optional<UserModuleEntity> findByUserIdAndModuleId(String userId, Long moduleId);
    
    /**
     * Elimina todas las relaciones usuario-módulo para un usuario específico.
     * 
     * @param userId ID del usuario
     */
    void deleteByUserId(String userId);
    
    /**
     * Busca todas las relaciones usuario-módulo para un módulo específico.
     * 
     * @param moduleId ID del módulo
     * @return Lista de entidades UserModuleEntity para el módulo
     */
    List<UserModuleEntity> findByModuleId(Long moduleId);
}
