package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.infrastructure.persistence.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio JPA para la entidad RoleEntity.
 * Proporciona operaciones CRUD básicas utilizando Spring Data JPA.
 */
@Repository
public interface RoleJpaRepository extends JpaRepository<RoleEntity, Long> {
    /**
     * Busca una entidad de rol por su nombre
     * 
     * @param name Nombre del rol
     * @return Optional que contiene la entidad si se encuentra
     */
    Optional<RoleEntity> findByName(String name);
}
