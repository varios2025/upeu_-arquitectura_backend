package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.KeycloakToken;
import com.example.lambfinancial.domain.model.KeycloakUser;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de servicio para la gestión de usuarios y autenticación con Keycloak.
 * Define las operaciones de negocio relacionadas con Keycloak,
 * independientemente de la implementación.
 */
public interface KeycloakService {
    /**
     * Autentica un usuario en Keycloak
     * 
     * @param username Nombre de usuario
     * @param password Contraseña
     * @return Token de autenticación
     */
    KeycloakToken login(String username, String password);
    
    /**
     * Refresca un token de autenticación
     * 
     * @param refreshToken Token de refresco
     * @return Nuevo token de autenticación
     */
    KeycloakToken refreshToken(String refreshToken);
    
    /**
     * Cierra la sesión de un usuario
     * 
     * @param refreshToken Token de refresco
     * @return true si la operación fue exitosa
     */
    boolean logout(String refreshToken);
    
    /**
     * Obtiene todos los usuarios de Keycloak
     * 
     * @return Lista de usuarios
     */
    List<KeycloakUser> getAllUsers();
    
    /**
     * Busca un usuario por su ID
     * 
     * @param id ID del usuario
     * @return Usuario si se encuentra
     */
    Optional<KeycloakUser> getUserById(String id);
    
    /**
     * Busca un usuario por su nombre de usuario
     * 
     * @param username Nombre de usuario
     * @return Usuario si se encuentra
     */
    Optional<KeycloakUser> getUserByUsername(String username);
    
    /**
     * Crea un nuevo usuario en Keycloak
     * 
     * @param user Usuario a crear
     * @param password Contraseña inicial
     * @return Usuario creado
     */
    KeycloakUser createUser(KeycloakUser user, String password);
    
    /**
     * Actualiza un usuario existente en Keycloak
     * 
     * @param id ID del usuario
     * @param user Datos actualizados del usuario
     * @return Usuario actualizado
     */
    KeycloakUser updateUser(String id, KeycloakUser user);
    
    /**
     * Actualiza un usuario existente en Keycloak, incluyendo su contraseña
     * 
     * @param id ID del usuario
     * @param user Datos actualizados del usuario
     * @param password Nueva contraseña (opcional)
     * @return Usuario actualizado
     */
    KeycloakUser updateUser(String id, KeycloakUser user, String password);
    
    /**
     * Elimina un usuario de Keycloak
     * 
     * @param id ID del usuario
     * @return true si la operación fue exitosa
     */
    boolean deleteUser(String id);
    
    /**
     * Asigna roles a un usuario
     * 
     * @param userId ID del usuario
     * @param roles Lista de nombres de roles
     * @return Usuario actualizado con los nuevos roles
     */
    KeycloakUser assignRoles(String userId, List<String> roles);
    
    /**
     * Revoca roles de un usuario
     * 
     * @param userId ID del usuario
     * @param roles Lista de nombres de roles
     * @return Usuario actualizado sin los roles revocados
     */
    KeycloakUser revokeRoles(String userId, List<String> roles);
    
    /**
     * Obtiene todos los roles disponibles en Keycloak
     * 
     * @return Lista de nombres de roles
     */
    List<String> getAllRoles();
    
    /**
     * Crea un nuevo rol en Keycloak
     * 
     * @param roleName Nombre del rol
     * @param description Descripción del rol
     * @return true si la operación fue exitosa
     */
    boolean createRole(String roleName, String description);
    
    /**
     * Elimina un rol de Keycloak
     * 
     * @param roleName Nombre del rol
     * @return true si la operación fue exitosa
     */
    boolean deleteRole(String roleName);
    
    /**
     * Crea un nuevo usuario en Keycloak con los datos proporcionados
     * 
     * @param username Nombre de usuario
     * @param email Correo electrónico
     * @param password Contraseña
     * @param firstName Nombre
     * @param lastName Apellido
     * @param enabled Si el usuario está habilitado
     * @param roles Lista de roles a asignar
     * @return ID del usuario creado
     */
    String createUser(String username, String email, String password, String firstName, String lastName, boolean enabled, List<String> roles);
    
    /**
     * Restablece la contraseña de un usuario
     * 
     * @param id ID del usuario
     * @param newPassword Nueva contraseña
     * @return true si la operación fue exitosa
     */
    boolean resetPassword(String id, String newPassword);

    /**
     * Obtiene los roles de un usuario
     * 
     * @param id ID del usuario
     * @return Lista de nombres de roles
     */
    List<String> getUserRoles(String id);
    
    /**
     * Asigna un rol a un usuario
     * 
     * @param id ID del usuario
     * @param roleName Nombre del rol
     * @return true si la operación fue exitosa
     */
    boolean addUserRole(String id, String roleName);
    
    /**
     * Elimina un rol de un usuario
     * 
     * @param id ID del usuario
     * @param roleName Nombre del rol
     * @return true si la operación fue exitosa
     */
    boolean removeUserRole(String id, String roleName);
}
