package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.infrastructure.persistence.entity.ActionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio JPA para la entidad ActionEntity.
 * Proporciona operaciones CRUD básicas utilizando Spring Data JPA.
 */
@Repository
public interface ActionJpaRepository extends JpaRepository<ActionEntity, Long> {
    /**
     * Busca una entidad de acción por su nombre
     * 
     * @param name Nombre de la acción
     * @return Optional que contiene la entidad si se encuentra
     */
    Optional<ActionEntity> findByName(String name);
}
