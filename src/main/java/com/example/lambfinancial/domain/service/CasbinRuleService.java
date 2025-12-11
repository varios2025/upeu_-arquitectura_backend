package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.CasbinRule;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de servicio para la gestión de reglas Casbin en el dominio.
 * Define las operaciones de negocio relacionadas con las reglas de autorización,
 * independientemente de la implementación.
 */
public interface CasbinRuleService {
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
     * Busca reglas por tipo y valor v1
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
     * Busca una regla por tipo y valores
     * 
     * @param ptype Tipo de regla
     * @param v0 Valor v0 de la regla
     * @param v1 Valor v1 de la regla
     * @param v2 Valor v2 de la regla
     * @return Optional que contiene la regla si se encuentra
     */
    Optional<CasbinRule> findByPtypeAndV0AndV1AndV2(String ptype, String v0, String v1, String v2);
    
    /**
     * Añade una política de permiso
     * 
     * @param subject Sujeto (rol o usuario)
     * @param resource Recurso
     * @param action Acción
     * @return Regla creada
     */
    CasbinRule addPolicy(String subject, String resource, String action);
    
    /**
     * Elimina una política de permiso
     * 
     * @param subject Sujeto (rol o usuario)
     * @param resource Recurso
     * @param action Acción
     */
    void removePolicy(String subject, String resource, String action);
}
