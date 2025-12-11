package com.example.lambfinancial.infrastructure.service.impl;

import com.example.lambfinancial.domain.model.KeycloakToken;
import com.example.lambfinancial.domain.exception.KeycloakException;
import com.example.lambfinancial.domain.model.KeycloakUser;
import com.example.lambfinancial.domain.service.KeycloakService;
import com.example.lambfinancial.infrastructure.config.KeycloakClientConfig;
import com.example.lambfinancial.infrastructure.config.KeycloakAdminProvider;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.AccessTokenResponse;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de dominio para Keycloak.
 * Proporciona la lógica de negocio relacionada con la autenticación y gestión de usuarios en Keycloak.
 */
@Service
@Slf4j
public class KeycloakServiceImpl implements KeycloakService {

    private final RestTemplate restTemplate;
    private final KeycloakClientConfig keycloakClientConfig;
    
    public KeycloakServiceImpl(RestTemplate restTemplate, KeycloakClientConfig keycloakClientConfig) {
        this.restTemplate = restTemplate;
        this.keycloakClientConfig = keycloakClientConfig;
    }

    @Override
    public KeycloakToken login(String username, String password) {
        try {
            String tokenUrl = keycloakClientConfig.getAuthServerUrl() + "/realms/" + keycloakClientConfig.getRealm() + "/protocol/openid-connect/token";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("client_id", keycloakClientConfig.getResource());
            map.add("client_secret", keycloakClientConfig.getCredentials().getSecret());
            map.add("grant_type", "password");
            map.add("username", username);
            map.add("password", password);
            
            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
            
            ResponseEntity<AccessTokenResponse> response = restTemplate.postForEntity(tokenUrl, request, AccessTokenResponse.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                AccessTokenResponse tokenResponse = response.getBody();
                KeycloakToken token = new KeycloakToken();
                token.setAccessToken(tokenResponse.getToken());
                token.setRefreshToken(tokenResponse.getRefreshToken());
                token.setExpiresIn((int) tokenResponse.getExpiresIn());
                token.setRefreshExpiresIn((int) tokenResponse.getRefreshExpiresIn());
                token.setTokenType(tokenResponse.getTokenType());
                token.setScope(tokenResponse.getScope());
                return token;
            } else {
                throw new RuntimeException("Error en la autenticación");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error en la autenticación: " + e.getMessage());
        }
    }

    @Override
    public KeycloakToken refreshToken(String refreshToken) {
        try {
            String tokenUrl = keycloakClientConfig.getAuthServerUrl() + "/realms/" + keycloakClientConfig.getRealm() + "/protocol/openid-connect/token";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("client_id", keycloakClientConfig.getResource());
            map.add("client_secret", keycloakClientConfig.getCredentials().getSecret());
            map.add("grant_type", "refresh_token");
            map.add("refresh_token", refreshToken);
            
            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
            
            ResponseEntity<AccessTokenResponse> response = restTemplate.postForEntity(tokenUrl, request, AccessTokenResponse.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                AccessTokenResponse tokenResponse = response.getBody();
                KeycloakToken token = new KeycloakToken();
                token.setAccessToken(tokenResponse.getToken());
                token.setRefreshToken(tokenResponse.getRefreshToken());
                token.setExpiresIn((int) tokenResponse.getExpiresIn());
                token.setRefreshExpiresIn((int) tokenResponse.getRefreshExpiresIn());
                token.setTokenType(tokenResponse.getTokenType());
                token.setScope(tokenResponse.getScope());
                return token;
            } else {
                // Error("Error al refrescar el token: {}", response.getStatusCode());
                throw new RuntimeException("Error al refrescar el token");
            }
        } catch (Exception e) {
            // Error("Error al refrescar el token: {}", e.getMessage(), e);
            throw new RuntimeException("Error al refrescar el token: " + e.getMessage());
        }
    }

    @Override
    public boolean logout(String refreshToken) {
        try {
            String logoutUrl = keycloakClientConfig.getAuthServerUrl() + "/realms/" + keycloakClientConfig.getRealm() + "/protocol/openid-connect/logout";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("client_id", keycloakClientConfig.getResource());
            map.add("client_secret", keycloakClientConfig.getCredentials().getSecret());
            map.add("refresh_token", refreshToken);
            
            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
            
            ResponseEntity<Void> response = restTemplate.postForEntity(logoutUrl, request, Void.class);
            
            return response.getStatusCode() == HttpStatus.NO_CONTENT || response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            // Error("Error al cerrar sesión: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<KeycloakUser> getAllUsers() {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            UsersResource usersResource = realmResource.users();
            
            List<UserRepresentation> users = usersResource.list();
            return users.stream()
                    .map(this::mapToKeycloakUser)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            // Error("Error al obtener usuarios: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public Optional<KeycloakUser> getUserById(String id) {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            UserResource userResource = realmResource.users().get(id);
            UserRepresentation userRepresentation = userResource.toRepresentation();
            
            return Optional.of(mapToKeycloakUser(userRepresentation));
        } catch (Exception e) {
            // Error("Error al obtener usuario por ID: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public Optional<KeycloakUser> getUserByUsername(String username) {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            List<UserRepresentation> users = realmResource.users().search(username, true);
            
            if (users.isEmpty()) {
                return Optional.empty();
            }
            
            return Optional.of(mapToKeycloakUser(users.get(0)));
        } catch (Exception e) {
            // Error("Error al obtener usuario por nombre de usuario: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public KeycloakUser createUser(KeycloakUser user, String password) {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            UsersResource usersResource = realmResource.users();
            
            // Crear representación del usuario
            UserRepresentation userRepresentation = new UserRepresentation();
            userRepresentation.setUsername(user.getUsername());
            userRepresentation.setEmail(user.getEmail());
            userRepresentation.setFirstName(user.getFirstName());
            userRepresentation.setLastName(user.getLastName());
            userRepresentation.setEnabled(user.isEnabled());
            userRepresentation.setEmailVerified(true);
            
            // Crear usuario en Keycloak
            Response response = usersResource.create(userRepresentation);
            
            if (response.getStatus() < 200 || response.getStatus() >= 300) {
                // Extraer información detallada del error
                String errorMessage = "Error al crear usuario en Keycloak";
                
                try {
                    // Intentar leer el cuerpo de la respuesta para obtener detalles del error
                    if (response.hasEntity()) {
                        String errorBody = response.readEntity(String.class);
                        errorMessage += ": " + errorBody;
                    } else {
                        errorMessage += ": " + response.getStatusInfo().getReasonPhrase();
                    }
                } catch (Exception ex) {
                    // Si no se puede leer el cuerpo, usar el mensaje de estado
                    errorMessage += ": " + response.getStatusInfo().getReasonPhrase();
                }
                
                // Manejar códigos de error específicos
                switch (response.getStatus()) {
                    case 409:
                        throw new KeycloakException("El usuario ya existe. Intente con otro nombre de usuario o correo electrónico.", 409, "USER_EXISTS");
                    case 400:
                        throw new KeycloakException(errorMessage, 400, "INVALID_INPUT");
                    case 401:
                    case 403:
                        throw new KeycloakException("No tiene permisos para crear usuarios.", response.getStatus(), "UNAUTHORIZED");
                    default:
                        throw new KeycloakException(errorMessage, response.getStatus());
                }
            }
            
            // Obtener ID del usuario creado
            String userId = CreatedResponseUtil.getCreatedId(response);
            
            try {
                // Establecer contraseña
                UserResource userResource = usersResource.get(userId);
                CredentialRepresentation credential = new CredentialRepresentation();
                credential.setType(CredentialRepresentation.PASSWORD);
                credential.setValue(password);
                credential.setTemporary(false);
                userResource.resetPassword(credential);
                
                // Asignar roles si se especificaron
                if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                    RolesResource rolesResource = realmResource.roles();
                    List<RoleRepresentation> rolesToAdd = new ArrayList<>();
                    List<String> rolesNoEncontrados = new ArrayList<>();
                    
                    for (String roleName : user.getRoles()) {
                        try {
                            RoleRepresentation role = rolesResource.get(roleName).toRepresentation();
                            rolesToAdd.add(role);
                        } catch (Exception e) {
                            rolesNoEncontrados.add(roleName);
                        }
                    }
                    
                    if (!rolesNoEncontrados.isEmpty()) {
                        log.warn("Los siguientes roles no fueron encontrados: {}", String.join(", ", rolesNoEncontrados));
                    }
                    
                    if (!rolesToAdd.isEmpty()) {
                        userResource.roles().realmLevel().add(rolesToAdd);
                    }
                }
                
                // Devolver usuario creado con todos sus datos
                KeycloakUser createdUser = new KeycloakUser();
                createdUser.setId(userId);
                createdUser.setUsername(user.getUsername());
                createdUser.setEmail(user.getEmail());
                createdUser.setFirstName(user.getFirstName());
                createdUser.setLastName(user.getLastName());
                createdUser.setEnabled(user.isEnabled());
                
                // Obtener roles asignados
                List<String> assignedRoles = userResource.roles().realmLevel().listAll().stream()
                        .map(RoleRepresentation::getName)
                        .collect(Collectors.toList());
                createdUser.setRoles(assignedRoles);
                
                return createdUser;
            } catch (Exception e) {
                // Si hay un error después de crear el usuario, intentar eliminarlo para evitar usuarios huérfanos
                try {
                    usersResource.get(userId).remove();
                } catch (Exception ex) {
                    log.error("No se pudo eliminar el usuario parcialmente creado: {}", ex.getMessage());
                }
                throw new KeycloakException("Error al configurar el usuario: " + e.getMessage(), e);
            }
        } catch (KeycloakException ke) {
            // Reenviar excepciones de Keycloak
            throw ke;
        } catch (Exception e) {
            log.error("Error al crear usuario: {}", e.getMessage(), e);
            throw new KeycloakException("Error al crear usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public KeycloakUser updateUser(String id, KeycloakUser user) {
        return updateUser(id, user, null);
    }
    
    @Override
    public KeycloakUser updateUser(String id, KeycloakUser user, String password) {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            UserResource userResource;
            
            try {
                userResource = realmResource.users().get(id);
                // Verificar si el usuario existe intentando obtener su representación
                userResource.toRepresentation();
            } catch (Exception e) {
                // Verificar si es un error de "no encontrado"
                if (e.getMessage() != null && e.getMessage().contains("404")) {
                    log.error("Usuario no encontrado con ID: {}", id);
                    throw new KeycloakException("Usuario no encontrado con ID: " + id, 404, "USER_NOT_FOUND");
                }
                // Relanzar cualquier otra excepción
                throw e;
            }
            
            // Verificar si el nombre de usuario o email ya están en uso por otro usuario
            try {
                List<UserRepresentation> existingUsers = realmResource.users().search(user.getUsername());
                for (UserRepresentation existingUser : existingUsers) {
                    if (!existingUser.getId().equals(id) && existingUser.getUsername().equalsIgnoreCase(user.getUsername())) {
                        log.error("El nombre de usuario {} ya está en uso por otro usuario", user.getUsername());
                        throw new KeycloakException("El nombre de usuario ya está en uso por otro usuario", 409, "USERNAME_EXISTS");
                    }
                }
                
                existingUsers = realmResource.users().searchByEmail(user.getEmail(), true);
                for (UserRepresentation existingUser : existingUsers) {
                    if (!existingUser.getId().equals(id) && existingUser.getEmail().equalsIgnoreCase(user.getEmail())) {
                        log.error("El correo electrónico {} ya está en uso por otro usuario", user.getEmail());
                        throw new KeycloakException("El correo electrónico ya está en uso por otro usuario", 409, "EMAIL_EXISTS");
                    }
                }
            } catch (KeycloakException ke) {
                throw ke; // Relanzar excepciones de Keycloak
            } catch (Exception e) {
                log.warn("Error al verificar duplicados: {}", e.getMessage());
                // Continuar con la actualización si hay un error en la verificación
            }
            
            // Obtener representación actual
            UserRepresentation userRepresentation = userResource.toRepresentation();
            
            // Actualizar campos
            userRepresentation.setUsername(user.getUsername());
            userRepresentation.setEmail(user.getEmail());
            userRepresentation.setFirstName(user.getFirstName());
            userRepresentation.setLastName(user.getLastName());
            userRepresentation.setEnabled(user.isEnabled());
            
            // Actualizar usuario en Keycloak
            try {
                userResource.update(userRepresentation);
            } catch (Exception e) {
                log.error("Error al actualizar usuario en Keycloak: {}", e.getMessage());
                throw new KeycloakException("Error al actualizar usuario en Keycloak: " + e.getMessage(), 400, "UPDATE_ERROR");
            }
            
            // Actualizar contraseña si se proporcionó
            if (password != null && !password.isEmpty()) {
                try {
                    CredentialRepresentation credential = new CredentialRepresentation();
                    credential.setType(CredentialRepresentation.PASSWORD);
                    credential.setValue(password);
                    credential.setTemporary(false);
                    
                    userResource.resetPassword(credential);
                    log.info("Contraseña actualizada para el usuario con ID: {}", id);
                } catch (Exception e) {
                    log.error("Error al actualizar contraseña: {}", e.getMessage());
                    throw new KeycloakException("Error al actualizar contraseña: " + e.getMessage(), 400, "PASSWORD_UPDATE_ERROR");
                }
            }
            
            // Actualizar roles si se especificaron
            if (user.getRoles() != null) {
                RolesResource rolesResource = realmResource.roles();
                
                // Obtener roles actuales
                List<RoleRepresentation> currentRoles = userResource.roles().realmLevel().listAll();
                
                // Eliminar roles actuales
                userResource.roles().realmLevel().remove(currentRoles);
                
                // Asignar nuevos roles
                List<RoleRepresentation> rolesToAdd = new ArrayList<>();
                for (String roleName : user.getRoles()) {
                    try {
                        RoleRepresentation role = rolesResource.get(roleName).toRepresentation();
                        rolesToAdd.add(role);
                    } catch (Exception e) {
                        log.warn("Rol no encontrado: {}", roleName);
                    }
                }
                
                userResource.roles().realmLevel().add(rolesToAdd);
            }
            
            // Obtener el usuario actualizado para devolverlo
            UserRepresentation updatedUserRep = userResource.toRepresentation();
            KeycloakUser updatedUser = new KeycloakUser();
            updatedUser.setId(updatedUserRep.getId());
            updatedUser.setUsername(updatedUserRep.getUsername());
            updatedUser.setEmail(updatedUserRep.getEmail());
            updatedUser.setFirstName(updatedUserRep.getFirstName());
            updatedUser.setLastName(updatedUserRep.getLastName());
            updatedUser.setEnabled(updatedUserRep.isEnabled());
            
            // Obtener roles asignados
            List<RoleRepresentation> assignedRoles = userResource.roles().realmLevel().listAll();
            List<String> roleNames = assignedRoles.stream()
                    .map(RoleRepresentation::getName)
                    .collect(Collectors.toList());
            updatedUser.setRoles(roleNames);
            
            return updatedUser;
        } catch (KeycloakException ke) {
            throw ke; // Relanzar excepciones de Keycloak
        } catch (Exception e) {
            log.error("Error inesperado al actualizar usuario: {}", e.getMessage(), e);
            throw new KeycloakException("Error al actualizar usuario: " + e.getMessage(), 500, "UNEXPECTED_ERROR");
        }
    }

    @Override
    public boolean deleteUser(String id) {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            UserResource userResource = realmResource.users().get(id);
            
            userResource.remove();
            return true;
        } catch (Exception e) {
            // Error("Error al eliminar usuario: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean resetPassword(String id, String newPassword) {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            UserResource userResource = realmResource.users().get(id);
            
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(newPassword);
            credential.setTemporary(false);
            
            userResource.resetPassword(credential);
            return true;
        } catch (Exception e) {
            // Error("Error al restablecer contraseña: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<String> getUserRoles(String id) {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            UserResource userResource = realmResource.users().get(id);
            
            List<RoleRepresentation> roles = userResource.roles().realmLevel().listAll();
            return roles.stream()
                    .map(RoleRepresentation::getName)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            // Error("Error al obtener roles del usuario: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public boolean addUserRole(String id, String roleName) {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            UserResource userResource = realmResource.users().get(id);
            RolesResource rolesResource = realmResource.roles();
            
            RoleRepresentation role = rolesResource.get(roleName).toRepresentation();
            userResource.roles().realmLevel().add(Collections.singletonList(role));
            return true;
        } catch (Exception e) {
            // Error("Error al agregar rol al usuario: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean removeUserRole(String id, String roleName) {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            UserResource userResource = realmResource.users().get(id);
            RolesResource rolesResource = realmResource.roles();
            
            RoleRepresentation role = rolesResource.get(roleName).toRepresentation();
            userResource.roles().realmLevel().remove(Collections.singletonList(role));
            return true;
        } catch (Exception e) {
            // Error("Error al eliminar rol del usuario: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public String createUser(String username, String email, String password, String firstName, String lastName, boolean enabled, List<String> roles) {
        KeycloakUser user = new KeycloakUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEnabled(enabled);
        user.setRoles(roles);
        
        KeycloakUser createdUser = createUser(user, password);
        return createdUser.getId();
    }
    
    @Override
    public KeycloakUser assignRoles(String userId, List<String> roles) {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            UserResource userResource = realmResource.users().get(userId);
            RolesResource rolesResource = realmResource.roles();
            
            // Obtener representaciones de roles a partir de los nombres
            List<RoleRepresentation> roleRepresentations = roles.stream()
                    .map(roleName -> rolesResource.get(roleName).toRepresentation())
                    .collect(Collectors.toList());
            
            // Asignar roles al usuario
            userResource.roles().realmLevel().add(roleRepresentations);
            
            // Obtener el usuario actualizado
            UserRepresentation userRepresentation = userResource.toRepresentation();
            return mapToKeycloakUser(userRepresentation);
        } catch (Exception e) {
            // Error("Error al asignar roles al usuario: {}", e.getMessage(), e);
            throw new RuntimeException("Error al asignar roles al usuario: " + e.getMessage());
        }
    }
    
    @Override
    public KeycloakUser revokeRoles(String userId, List<String> roles) {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            UserResource userResource = realmResource.users().get(userId);
            RolesResource rolesResource = realmResource.roles();
            
            // Obtener representaciones de roles a partir de los nombres
            List<RoleRepresentation> roleRepresentations = roles.stream()
                    .map(roleName -> rolesResource.get(roleName).toRepresentation())
                    .collect(Collectors.toList());
            
            // Revocar roles del usuario
            userResource.roles().realmLevel().remove(roleRepresentations);
            
            // Obtener el usuario actualizado
            UserRepresentation userRepresentation = userResource.toRepresentation();
            return mapToKeycloakUser(userRepresentation);
        } catch (Exception e) {
            // Error("Error al revocar roles del usuario: {}", e.getMessage(), e);
            throw new RuntimeException("Error al revocar roles del usuario: " + e.getMessage());
        }
    }
    
    @Override
    public List<String> getAllRoles() {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            RolesResource rolesResource = realmResource.roles();
            
            List<RoleRepresentation> roles = rolesResource.list();
            return roles.stream()
                    .map(RoleRepresentation::getName)
                    .filter(name -> !name.startsWith("default-roles") && 
                           !name.equals("offline_access") && 
                           !name.equals("uma_authorization"))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            // Error("Error al obtener roles: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    @Override
    public boolean createRole(String roleName, String description) {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            RolesResource rolesResource = realmResource.roles();
            
            // Verificar si el rol ya existe
            try {
                rolesResource.get(roleName).toRepresentation();
                // Warning("El rol {} ya existe en Keycloak", roleName);
                return false;
            } catch (Exception e) {
                // El rol no existe, se puede crear
            }
            
            // Crear nuevo rol
            RoleRepresentation role = new RoleRepresentation();
            role.setName(roleName);
            role.setDescription(description);
            
            rolesResource.create(role);
            // Info("Rol creado en Keycloak: {}", roleName);
            return true;
        } catch (Exception e) {
            // Error("Error al crear rol: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean deleteRole(String roleName) {
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            RolesResource rolesResource = realmResource.roles();
            
            // Intentar eliminar el rol
            try {
                rolesResource.get(roleName).remove();
                // Info("Rol eliminado de Keycloak: {}", roleName);
                return true;
            } catch (Exception e) {
                // Warning("Error al eliminar rol {}: {}", roleName, e.getMessage());
                return false;
            }
        } catch (Exception e) {
            // Error("Error al eliminar rol: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Mapea una representación de usuario de Keycloak a un modelo de dominio KeycloakUser.
     * 
     * @param userRepresentation Representación del usuario de Keycloak
     * @return Modelo de dominio KeycloakUser
     */
    private KeycloakUser mapToKeycloakUser(UserRepresentation userRepresentation) {
        List<String> roles = Collections.emptyList();
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            UserResource userResource = realmResource.users().get(userRepresentation.getId());
            roles = userResource.roles().realmLevel().listAll().stream()
                    .map(RoleRepresentation::getName)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            // Ignorar errores al obtener roles
        }
        
        KeycloakUser user = new KeycloakUser();
        user.setId(userRepresentation.getId());
        user.setUsername(userRepresentation.getUsername());
        user.setEmail(userRepresentation.getEmail());
        user.setFirstName(userRepresentation.getFirstName());
        user.setLastName(userRepresentation.getLastName());
        user.setEnabled(userRepresentation.isEnabled());
        user.setRoles(roles);
        return user;
    }
}
