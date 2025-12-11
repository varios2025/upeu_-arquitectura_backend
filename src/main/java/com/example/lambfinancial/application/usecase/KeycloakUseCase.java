package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.model.KeycloakToken;
import com.example.lambfinancial.domain.model.KeycloakUser;
import com.example.lambfinancial.domain.service.KeycloakService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Caso de uso para la gestión de usuarios y autenticación con Keycloak.
 * Implementa la lógica de negocio relacionada con Keycloak,
 * orquestando las operaciones entre el dominio y la infraestructura.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KeycloakUseCase {
    
    private final KeycloakService keycloakService;
    
    /**
     * Autentica un usuario en Keycloak
     * 
     * @param username Nombre de usuario
     * @param password Contraseña
     * @return Token de autenticación
     */
    public KeycloakToken login(String username, String password) {
        log.info("Autenticando usuario: {}", username);
        return keycloakService.login(username, password);
    }
    
    /**
     * Refresca un token de autenticación
     * 
     * @param refreshToken Token de refresco
     * @return Nuevo token de autenticación
     */
    public KeycloakToken refreshToken(String refreshToken) {
        log.info("Refrescando token de autenticación");
        return keycloakService.refreshToken(refreshToken);
    }
    
    /**
     * Cierra la sesión de un usuario
     * 
     * @param refreshToken Token de refresco
     * @return true si la operación fue exitosa
     */
    public boolean logout(String refreshToken) {
        log.info("Cerrando sesión de usuario");
        return keycloakService.logout(refreshToken);
    }
    
    /**
     * Obtiene todos los usuarios de Keycloak
     * 
     * @return Lista de usuarios
     */
    public List<KeycloakUser> getAllUsers() {
        log.info("Obteniendo todos los usuarios");
        return keycloakService.getAllUsers();
    }
    
    /**
     * Busca un usuario por su ID
     * 
     * @param id ID del usuario
     * @return Usuario si se encuentra
     */
    public Optional<KeycloakUser> getUserById(String id) {
        log.info("Buscando usuario por ID: {}", id);
        return keycloakService.getUserById(id);
    }
    
    /**
     * Busca un usuario por su nombre de usuario
     * 
     * @param username Nombre de usuario
     * @return Usuario si se encuentra
     */
    public Optional<KeycloakUser> getUserByUsername(String username) {
        log.info("Buscando usuario por nombre de usuario: {}", username);
        return keycloakService.getUserByUsername(username);
    }
    
    /**
     * Crea un nuevo usuario en Keycloak
     * 
     * @param user Usuario a crear
     * @param password Contraseña inicial
     * @return Usuario creado
     */
    public KeycloakUser createUser(KeycloakUser user, String password) {
        log.info("Creando nuevo usuario: {}", user.getUsername());
        return keycloakService.createUser(user, password);
    }
    
    /**
     * Actualiza un usuario existente en Keycloak
     * 
     * @param id ID del usuario
     * @param user Datos actualizados del usuario
     * @return Usuario actualizado
     */
    public KeycloakUser updateUser(String id, KeycloakUser user) {
        log.info("Actualizando usuario con ID: {}", id);
        return keycloakService.updateUser(id, user, null);
    }

    /**
     * Actualiza un usuario existente en Keycloak, incluyendo su contraseña
     * 
     * @param id ID del usuario
     * @param user Datos actualizados del usuario
     * @param password Nueva contraseña (opcional)
     * @return Usuario actualizado
     */
    public KeycloakUser updateUser(String id, KeycloakUser user, String password) {
        log.info("Actualizando usuario con ID: {} y contraseña", id);
        return keycloakService.updateUser(id, user, password);
    }
    
    /**
     * Elimina un usuario de Keycloak
     * 
     * @param id ID del usuario
     * @return true si la operación fue exitosa
     */
    public boolean deleteUser(String id) {
        log.info("Eliminando usuario con ID: {}", id);
        return keycloakService.deleteUser(id);
    }
    
    /**
     * Asigna roles a un usuario
     * 
     * @param userId ID del usuario
     * @param roles Lista de nombres de roles
     * @return Usuario actualizado con los nuevos roles
     */
    public KeycloakUser assignRoles(String userId, List<String> roles) {
        log.info("Asignando roles a usuario con ID: {}", userId);
        return keycloakService.assignRoles(userId, roles);
    }
    
    /**
     * Revoca roles de un usuario
     * 
     * @param userId ID del usuario
     * @param roles Lista de nombres de roles
     * @return Usuario actualizado sin los roles revocados
     */
    public KeycloakUser revokeRoles(String userId, List<String> roles) {
        log.info("Revocando roles a usuario con ID: {}", userId);
        return keycloakService.revokeRoles(userId, roles);
    }
    
    /**
     * Obtiene todos los roles disponibles en Keycloak
     * 
     * @return Lista de nombres de roles
     */
    public List<String> getAllRoles() {
        log.info("Obteniendo todos los roles");
        return keycloakService.getAllRoles();
    }
    
    /**
     * Crea un nuevo rol en Keycloak
     * 
     * @param roleName Nombre del rol
     * @param description Descripción del rol
     * @return true si la operación fue exitosa
     */
    public boolean createRole(String roleName, String description) {
        log.info("Creando nuevo rol: {}", roleName);
        return keycloakService.createRole(roleName, description);
    }
    
    /**
     * Elimina un rol de Keycloak
     * 
     * @param roleName Nombre del rol
     * @return true si la operación fue exitosa
     */
    public boolean deleteRole(String roleName) {
        log.info("Eliminando rol: {}", roleName);
        return keycloakService.deleteRole(roleName);
    }
}
