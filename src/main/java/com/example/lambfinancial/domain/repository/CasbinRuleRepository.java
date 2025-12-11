package com.example.lambfinancial.domain.repository;

import com.example.lambfinancial.domain.model.CasbinRule;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de repositorio para el modelo de dominio CasbinRule.
 * Define las operaciones disponibles para acceder y manipular reglas de Casbin
 * sin exponer detalles de implementación.
 */
public interface CasbinRuleRepository {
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
    List<CasbinRule> findByPtypeAndV0AndV1(String ptype, String v0, String v1);
    
    /**
     * Obtiene todas las reglas
     * 
     * @return Lista de todas las reglas
     */
    List<CasbinRule> findAll();
    
    /**
     * Guarda una regla
     * 
     * @param rule Regla a guardar
     * @return Regla guardada
     */
    CasbinRule save(CasbinRule rule);
    
    /**
     * Elimina una regla por su ID
     * 
     * @param id ID de la regla a eliminar
     */
    void deleteById(Long id);
    
    /**
     * Busca una regla por su ID
     * 
     * @param id ID de la regla
     * @return Optional que contiene la regla si se encuentra
     */
    Optional<CasbinRule> findById(Long id);
    
    /**
     * Busca reglas por tipo
     * 
     * @param ptype Tipo de regla
     * @return Lista de reglas que coinciden con el tipo
     */
    List<CasbinRule> findByPtype(String ptype);
    
    /**
     * Busca reglas por tipo y valor v1 (recurso/objeto)
     * 
     * @param ptype Tipo de regla
     * @param v1 Valor v1 de la regla (recurso/objeto)
     * @return Lista de reglas que coinciden con los criterios
     */
    List<CasbinRule> findByPtypeAndV1(String ptype, String v1);
    
    /**
     * Elimina reglas por tipo y valores
     * 
     * @param ptype Tipo de regla
     * @param v0 Valor v0 de la regla
     * @param v1 Valor v1 de la regla
     */
    void deleteByPtypeAndV0AndV1(String ptype, String v0, String v1);
    
    /**
     * Busca reglas por tipo y valores
     * 
     * @param ptype Tipo de regla
     * @param v0 Valor v0 de la regla (sujeto)
     * @param v1 Valor v1 de la regla (objeto)
     * @param v2 Valor v2 de la regla (acción)
     * @return Optional que contiene la regla si se encuentra
     */

    Optional<CasbinRule> findByPtypeAndV0AndV1AndV2(String ptype, String v0, String v1, String v2);
}
