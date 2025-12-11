package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.infrastructure.persistence.entity.ModuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad ModuleEntity.
 * Proporciona operaciones CRUD básicas utilizando Spring Data JPA.
 */
@Repository
public interface ModuleJpaRepository extends JpaRepository<ModuleEntity, Long> {
    /**
     * Busca una entidad de módulo por su nombre
     * 
     * @param name Nombre del módulo
     * @return Optional que contiene la entidad si se encuentra
     */
    Optional<ModuleEntity> findByName(String name);
    
    /**
     * Encuentra todos los módulos padre (sin módulo padre)
     * 
     * @return Lista de módulos padre
     */
    List<ModuleEntity> findByParentIsNull();
    
    /**
     * Encuentra todos los módulos hijo de un módulo padre
     * 
     * @param parentId ID del módulo padre
     * @return Lista de módulos hijo
     */
    List<ModuleEntity> findByParentId(Long parentId);
    
    /**
     * Busca una entidad de módulo por su código
     * 
     * @param code Código del módulo
     * @return Optional que contiene la entidad si se encuentra
     */
    Optional<ModuleEntity> findByCode(String code);
}
