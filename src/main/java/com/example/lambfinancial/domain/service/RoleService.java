package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.Role;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de servicio para la gestión de roles en el dominio.
 * Define las operaciones de negocio relacionadas con los roles,
 * independientemente de la implementación.
 */
public interface RoleService {
    /**
     * Encuentra un rol por su nombre
     * 
     * @param name Nombre del rol
     * @return Optional que contiene el rol si se encuentra
     */
    Optional<Role> findByName(String name);
    
    /**
     * Encuentra un rol por su ID
     * 
     * @param id ID del rol
     * @return Optional que contiene el rol si se encuentra
     */
    Optional<Role> findById(Long id);
    
    /**
     * Encuentra todos los roles en la base de datos
     * 
     * @return Lista de todos los roles
     */
    List<Role> findAll();
    
    /**
     * Guarda un rol en la base de datos y en Keycloak
     * 
     * @param role El rol a guardar
     * @return El rol guardado
     */
    Role save(Role role);
    
    /**
     * Elimina un rol de la base de datos y de Keycloak
     *
     * @param id El ID del rol a eliminar
     */
    void delete(Long id);
    
    /**
     * Sincroniza los roles de Keycloak con los roles de la base de datos
     * 
     * @param keycloakRoles Lista de nombres de roles de Keycloak
     * @return Lista de roles sincronizados
     */
    List<Role> syncKeycloakRoles(List<String> keycloakRoles);
    
    /**
     * Sincroniza los roles de la base de datos con Keycloak
     * Añade roles de la base de datos a Keycloak si no existen
     * 
     * @return Lista de roles sincronizados
     */
    List<Role> syncDatabaseRolesToKeycloak();
    
    /**
     * Realiza una sincronización bidireccional entre los roles de Keycloak y la base de datos
     * Esto asegura que ambos sistemas tengan los mismos roles
     *
     * @return Lista de todos los roles sincronizados
     */
    List<Role> syncBidirectional();
    
    /**
     * Crea un nuevo rol tanto en la base de datos como en Keycloak
     * 
     * @param role El rol a crear
     * @return El rol creado
     */
    Role createRole(Role role);
    
    /**
     * Actualiza un rol existente tanto en la base de datos como en Keycloak
     * 
     * @param id El ID del rol a actualizar
     * @param role Los detalles actualizados del rol
     * @return El rol actualizado
     */
    Role updateRole(Long id, Role role);
}
