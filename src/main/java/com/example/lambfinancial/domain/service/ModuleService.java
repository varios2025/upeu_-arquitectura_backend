package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.Module;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de servicio para la gestión de módulos en el dominio.
 * Define las operaciones de negocio relacionadas con los módulos,
 * independientemente de la implementación.
 */
public interface ModuleService {
    /**
     * Encuentra un módulo por su nombre
     * 
     * @param name Nombre del módulo
     * @return Optional que contiene el módulo si se encuentra
     */
    Optional<Module> findByName(String name);
    
    /**
     * Encuentra todos los módulos en la base de datos
     * 
     * @return Lista de todos los módulos
     */
    List<Module> findAll();
    
    /**
     * Guarda un módulo en la base de datos
     * 
     * @param module El módulo a guardar
     * @return El módulo guardado
     */
    Module save(Module module);
    
    /**
     * Elimina un módulo de la base de datos
     *
     * @param id El ID del módulo a eliminar
     */
    void delete(Long id);
    
    /**
     * Crea un nuevo módulo
     * 
     * @param module El módulo a crear
     * @return El módulo creado
     */
    Module createModule(Module module);
    
    /**
     * Actualiza un módulo existente
     * 
     * @param id El ID del módulo a actualizar
     * @param module Los detalles actualizados del módulo
     * @return El módulo actualizado
     */
    Module updateModule(Long id, Module module);
    
    /**
     * Encuentra un módulo por su ID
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
    List<Module> findParentModules();
    
    /**
     * Encuentra todos los módulos hijo de un módulo padre
     * 
     * @param parentId ID del módulo padre
     * @return Lista de módulos hijo
     */
    List<Module> findChildModules(Long parentId);
    
    /**
     * Obtiene la estructura completa de módulos en forma de árbol
     * 
     * @return Lista de módulos padre con sus hijos
     */
    List<Module> getModuleTree();
}
