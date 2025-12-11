package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.infrastructure.persistence.entity.CasbinRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad CasbinRuleEntity.
 * Proporciona operaciones CRUD básicas utilizando Spring Data JPA.
 */
@Repository
public interface CasbinRuleJpaRepository extends JpaRepository<CasbinRuleEntity, Long> {
    /**
     * Verifica si existe una regla con el tipo y valor v1 especificados
     * 
     * @param ptype Tipo de regla
     * @param v1 Valor v1 de la regla
     * @return true si existe la regla, false en caso contrario
     */
    boolean existsByPtypeAndV1(String ptype, String v1);
    
    /**
     * Busca reglas por tipo y valores
     * 
     * @param ptype Tipo de regla
     * @param v0 Valor v0 de la regla
     * @param v1 Valor v1 de la regla
     * @return Lista de reglas que coinciden con los criterios
     */
    List<CasbinRuleEntity> findByPtypeAndV0AndV1(String ptype, String v0, String v1);
    
    /**
     * Busca reglas por tipo
     * 
     * @param ptype Tipo de regla
     * @return Lista de reglas que coinciden con el tipo
     */
    List<CasbinRuleEntity> findByPtype(String ptype);
    
    /**
     * Busca reglas por tipo y valor v1 (recurso/objeto)
     * 
     * @param ptype Tipo de regla
     * @param v1 Valor v1 de la regla (recurso/objeto)
     * @return Lista de reglas que coinciden con los criterios
     */
    List<CasbinRuleEntity> findByPtypeAndV1(String ptype, String v1);
    
    /**
     * Elimina reglas por tipo y valores
     * 
     * @param ptype Tipo de regla
     * @param v0 Valor v0 de la regla
     * @param v1 Valor v1 de la regla
     */
    void deleteByPtypeAndV0AndV1(String ptype, String v0, String v1);
    
    /**
     * Busca una regla por tipo y valores
     * 
     * @param ptype Tipo de regla
     * @param v0 Valor v0 de la regla (sujeto)
     * @param v1 Valor v1 de la regla (objeto)
     * @param v2 Valor v2 de la regla (acción)
     * @return Optional que contiene la regla si se encuentra
     */
    Optional<CasbinRuleEntity> findByPtypeAndV0AndV1AndV2(String ptype, String v0, String v1, String v2);
}
