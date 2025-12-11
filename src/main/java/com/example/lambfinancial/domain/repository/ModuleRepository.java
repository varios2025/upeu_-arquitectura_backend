package com.example.lambfinancial.domain.repository;

import com.example.lambfinancial.domain.model.Module;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de repositorio para el modelo de dominio Module.
 * Define las operaciones disponibles para acceder y manipular módulos
 * sin exponer detalles de implementación.
 */
public interface ModuleRepository {
    /**
     * Busca un módulo por su nombre
     * 
     * @param name Nombre del módulo
     * @return Optional que contiene el módulo si se encuentra
     */
    Optional<Module> findByName(String name);
    
    /**
     * Obtiene todos los módulos
     * 
     * @return Lista de todos los módulos
     */
    List<Module> findAll();
    
    /**
     * Guarda un módulo
     * 
     * @param module Módulo a guardar
     * @return Módulo guardado
     */
    Module save(Module module);
    
    /**
     * Elimina un módulo por su ID
     * 
     * @param id ID del módulo a eliminar
     */
    void deleteById(Long id);
    
    /**
     * Busca un módulo por su ID
     * 
     * @param id ID del módulo
     * @return Optional que contiene el módulo si se encuentra
     */
    Optional<Module> findById(Long id);
    
    /**
     * Encuentra todos los módulos padre (sin módulo padre)
     * 
     * @return Lista de módulos padre
     */
    List<Module> findByParentIsNull();
    
    /**
     * Encuentra todos los módulos hijo de un módulo padre
     * 
     * @param parentId ID del módulo padre
     * @return Lista de módulos hijo
     */
    List<Module> findByParentId(Long parentId);
    
    /**
     * Busca un módulo por su código
     * 
     * @param code Código del módulo
     * @return Optional que contiene el módulo si se encuentra
     */
    Optional<Module> findByCode(String code);
    
    /**
     * Encuentra todos los módulos visibles asociados a un rol específico
     * 
     * @param roleName Nombre del rol
     * @return Lista de módulos visibles para el rol
     */
    List<Module> findVisibleModulesByRoleName(String roleName);
    
    /**
     * Encuentra todos los módulos visibles asociados a una lista de roles
     * 
     * @param roleNames Lista de nombres de roles
     * @return Lista de módulos visibles para los roles
     */
    List<Module> findVisibleModulesByRoleNames(List<String> roleNames);
}
