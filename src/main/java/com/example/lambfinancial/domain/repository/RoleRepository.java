package com.example.lambfinancial.domain.repository;

import com.example.lambfinancial.domain.model.Role;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de repositorio para el modelo de dominio Role.
 * Define las operaciones disponibles para acceder y manipular roles
 * sin exponer detalles de implementación.
 */
public interface RoleRepository {
    /**
     * Busca un rol por su nombre
     * 
     * @param name Nombre del rol
     * @return Optional que contiene el rol si se encuentra
     */
    Optional<Role> findByName(String name);
    
    /**
     * Obtiene todos los roles
     * 
     * @return Lista de todos los roles
     */
    List<Role> findAll();
    
    /**
     * Guarda un rol
     * 
     * @param role Rol a guardar
     * @return Rol guardado
     */
    Role save(Role role);
    
    /**
     * Elimina un rol por su ID
     * 
     * @param id ID del rol a eliminar
     */
    void deleteById(Long id);
    
    /**
     * Busca un rol por su ID
     * 
     * @param id ID del rol
     * @return Optional que contiene el rol si se encuentra
     */
    Optional<Role> findById(Long id);
}
