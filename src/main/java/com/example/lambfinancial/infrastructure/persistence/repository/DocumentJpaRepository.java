package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.infrastructure.persistence.entity.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio JPA para la entidad DocumentEntity.
 * Proporciona operaciones CRUD básicas utilizando Spring Data JPA.
 */
@Repository
public interface DocumentJpaRepository extends JpaRepository<DocumentEntity, Long> {
    /**
     * Busca una entidad de documento por su nombre
     * 
     * @param name Nombre del documento
     * @return Optional que contiene la entidad si se encuentra
     */
    Optional<DocumentEntity> findByName(String name);
}
