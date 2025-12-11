package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.KeycloakUseCase;
import com.example.lambfinancial.application.usecase.UserModuleActionUseCase;
import com.example.lambfinancial.domain.model.KeycloakToken;
import com.example.lambfinancial.domain.model.KeycloakUser;
import com.example.lambfinancial.interfaces.dto.*;
import com.example.lambfinancial.interfaces.mapper.KeycloakTokenDTOMapper;
import com.example.lambfinancial.interfaces.mapper.KeycloakUserDTOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.example.lambfinancial.infrastructure.security.CasbinAuthorize;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controlador REST para la gestión de usuarios y autenticación con Keycloak.
 * Proporciona endpoints para autenticación, gestión de usuarios y roles.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "API para la autenticación y gestión de usuarios")
@Slf4j
public class KeycloakController {

    private final KeycloakUseCase keycloakUseCase;
    private final UserModuleActionUseCase userModuleActionUseCase;
    private final KeycloakUserDTOMapper keycloakUserDTOMapper;
    private final KeycloakTokenDTOMapper keycloakTokenDTOMapper;

    @Operation(summary = "Iniciar sesión", description = "Autentica un usuario y devuelve un token JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Autenticación exitosa",
                    content = @Content(schema = @Schema(implementation = KeycloakTokenDTO.class))),
            @ApiResponse(responseCode = "401", description = "Credenciales inválidas", content = @Content),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content)
    })
    @PostMapping("/login")
    public ResponseEntity<KeycloakTokenDTO> login(
            @Parameter(description = "Credenciales de usuario", required = true)
            @Valid @RequestBody LoginRequestDTO loginRequest) {
        try {
            KeycloakToken token = keycloakUseCase.login(loginRequest.getUsername(), loginRequest.getPassword());
            return ResponseEntity.ok(keycloakTokenDTOMapper.toDto(token));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }
    }

    @Operation(summary = "Refrescar token", description = "Refresca un token JWT utilizando el token de refresco")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token refrescado exitosamente",
                    content = @Content(schema = @Schema(implementation = KeycloakTokenDTO.class))),
            @ApiResponse(responseCode = "401", description = "Token de refresco inválido", content = @Content),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content)
    })
    @PostMapping("/refresh")
    public ResponseEntity<KeycloakTokenDTO> refreshToken(
            @Parameter(description = "Token de refresco", required = true)
            @Valid @RequestBody RefreshTokenRequestDTO refreshRequest) {
        try {
            KeycloakToken token = keycloakUseCase.refreshToken(refreshRequest.getRefreshToken());
            return ResponseEntity.ok(keycloakTokenDTOMapper.toDto(token));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token de refresco inválido");
        }
    }

    @Operation(summary = "Cerrar sesión", description = "Cierra la sesión de un usuario invalidando su token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Sesión cerrada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content)
    })
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Parameter(description = "Token de refresco", required = true)
            @Valid @RequestBody RefreshTokenRequestDTO refreshRequest) {
        boolean success = keycloakUseCase.logout(refreshRequest.getRefreshToken());
        return success ? ResponseEntity.noContent().build() : 
                ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

    @Operation(summary = "Obtener todos los usuarios", description = "Retorna una lista de todos los usuarios registrados")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de usuarios obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/users")
    @SecurityRequirement(name = "bearerAuth")
    //@CasbinAuthorize(resource = "user", action = "read")
    public ResponseEntity<List<KeycloakUserDTO>> getAllUsers() {
        List<KeycloakUser> users = keycloakUseCase.getAllUsers();
        List<KeycloakUserDTO> userDtos = keycloakUserDTOMapper.toDtoList(users);
        return ResponseEntity.ok(userDtos);
    }
    
    @Operation(summary = "Obtener usuarios con detalles", description = "Retorna todos los usuarios con sus módulos y acciones personalizados")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de usuarios con detalles obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/users/details")
    @SecurityRequirement(name = "bearerAuth")
    //@CasbinAuthorize(resource = "user", action = "read")
    public ResponseEntity<List<Map<String, Object>>> getUsersWithDetails() {
        List<KeycloakUser> users = keycloakUseCase.getAllUsers();
        List<KeycloakUserDTO> userDtos = keycloakUserDTOMapper.toDtoList(users);
        
        // Crear la respuesta con usuarios y sus módulos/acciones
        List<Map<String, Object>> response = new ArrayList<>();
        
        for (KeycloakUserDTO userDto : userDtos) {
            Map<String, Object> userWithModules = new HashMap<>();
            userWithModules.put("user", userDto);
            
            try {
                // Obtener módulos y acciones para este usuario usando el método optimizado
                Map<String, Object> modulesAndActions = userModuleActionUseCase.getUserDetailsForApi(userDto.getId());
                userWithModules.put("modulesAndActions", modulesAndActions);
            } catch (Exception e) {
                // Log error pero continuar con el siguiente usuario
                log.error("Error al obtener módulos y acciones para el usuario {}: {}", userDto.getId(), e.getMessage());
                userWithModules.put("modulesAndActions", new HashMap<>());
            }
            
            response.add(userWithModules);
        }
        
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Obtener usuario por ID", description = "Retorna un usuario según su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/users/{id}")
    @SecurityRequirement(name = "bearerAuth")
    //@CasbinAuthorize(resource = "user", action = "read")
    public ResponseEntity<KeycloakUserDTO> getUserById(
            @Parameter(description = "ID del usuario", required = true) @PathVariable String id) {
        return keycloakUseCase.getUserById(id)
                .map(user -> ResponseEntity.ok(keycloakUserDTOMapper.toDto(user)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado con ID: " + id));
    }
    
    @Operation(summary = "Obtener usuario con detalles por ID", description = "Retorna un usuario con sus módulos y acciones personalizados")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario con detalles encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/users/{id}/details")
    @SecurityRequirement(name = "bearerAuth")
    //@CasbinAuthorize(resource = "user", action = "read")
    public ResponseEntity<Map<String, Object>> getUserDetailsById(
            @Parameter(description = "ID del usuario", required = true) @PathVariable String id) {
        // Obtener el usuario
        KeycloakUser user = keycloakUseCase.getUserById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado con ID: " + id));
        
        KeycloakUserDTO userDto = keycloakUserDTOMapper.toDto(user);
        
        // Crear la respuesta con usuario y sus módulos/acciones
        Map<String, Object> response = new HashMap<>();
        response.put("user", userDto);
        
        try {
            // Obtener módulos y acciones para este usuario
            Map<String, Object> modulesAndActions = userModuleActionUseCase.getUserModulesAndActionsMap(id);
            response.put("modulesAndActions", modulesAndActions);
        } catch (Exception e) {
            log.error("Error al obtener módulos y acciones para el usuario {}: {}", id, e.getMessage());
            response.put("modulesAndActions", new HashMap<>());
        }
        
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Obtener todos los usuarios con módulos registrados", description = "Retorna todos los usuarios con sus módulos registrados en la tabla user_modules")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuarios con módulos registrados obtenidos correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/users/registered-modules")
    @SecurityRequirement(name = "bearerAuth")
   //@CasbinAuthorize(resource = "user", action = "read")
    public ResponseEntity<List<Map<String, Object>>> getAllUsersWithRegisteredModules() {
        log.info("Obteniendo todos los usuarios con sus módulos registrados");
        
        try {
            // Obtener todos los usuarios desde Keycloak
            List<KeycloakUser> users = keycloakUseCase.getAllUsers();

            List<String> userIds = users.stream().map(KeycloakUser::getId).toList();
            

            log.info("Obteniendo módulos registrados para todos los usuarios {}", userIds);
            // Obtener los módulos registrados para todos los usuarios
            List<Map<String, Object>> usersWithModules = userModuleActionUseCase.getAllUsersWithRegisteredModules(userIds);
            
            // Agregar información detallada de cada usuario
            Map<String, KeycloakUserDTO> userDtosMap = new HashMap<>();
            for (KeycloakUser user : users) {
                userDtosMap.put(user.getId(), keycloakUserDTOMapper.toDto(user));
            }
            
            // Enriquecer la respuesta con los detalles de usuario
            for (Map<String, Object> userMap : usersWithModules) {
                String userId = (String) userMap.get("userId");
                if (userDtosMap.containsKey(userId)) {
                    userMap.put("userDetails", userDtosMap.get(userId));
                }
            }
            
            log.info("Se procesaron {} usuarios con sus módulos registrados", usersWithModules.size());
            return ResponseEntity.ok(usersWithModules);
        } catch (Exception e) {
            log.error("Error al obtener usuarios con sus módulos registrados: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(List.of(Map.of("error", "Error al obtener usuarios y sus módulos: " + e.getMessage())));
        }
    }
    
    @Operation(summary = "Obtener usuario con módulos registrados", description = "Retorna un usuario específico con sus módulos registrados en la tabla user_modules")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario con módulos registrados obtenido correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/users/{userId}/registered-modules")
    @SecurityRequirement(name = "bearerAuth")
    @CasbinAuthorize(resource = "user", action = "read")
    public ResponseEntity<Map<String, Object>> getUserWithRegisteredModules(
            @Parameter(description = "ID del usuario", required = true) @PathVariable String userId) {
        log.info("Obteniendo usuario con ID {} y sus módulos registrados", userId);
        
        try {
            // Verificar si el usuario existe
            Optional<KeycloakUser> userOpt = keycloakUseCase.getUserById(userId);
            if (userOpt.isEmpty()) {
                log.warn("Usuario con ID {} no encontrado", userId);
                return ResponseEntity.notFound().build();
            }
            
            // Obtener los módulos registrados para este usuario
            Map<String, Object> userWithModules = userModuleActionUseCase.getUserWithRegisteredModules(userId);
            
            // Agregar información básica del usuario
            KeycloakUser user = userOpt.get();
            KeycloakUserDTO userDto = keycloakUserDTOMapper.toDto(user);
            userWithModules.put("userDetails", userDto);
            
            return ResponseEntity.ok(userWithModules);
        } catch (Exception e) {
            log.error("Error al obtener usuario con ID {} y sus módulos registrados: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al obtener usuario y sus módulos: " + e.getMessage()));
        }
    }

    @Operation(summary = "Crear un nuevo usuario", description = "Crea un nuevo usuario en el sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario creado correctamente",
                    content = @Content(schema = @Schema(implementation = KeycloakUserDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PostMapping("/users")
    @SecurityRequirement(name = "bearerAuth")
    //@CasbinAuthorize(resource = "user", action = "write")
    public ResponseEntity<KeycloakUserDTO> createUser(
            @Parameter(description = "Datos del usuario a crear", required = true)
            @Valid @RequestBody KeycloakUserDTO userDTO,
            @Parameter(description = "Contraseña inicial del usuario", required = true)
            @RequestParam String password) {
        KeycloakUser user = keycloakUserDTOMapper.toModel(userDTO);
        KeycloakUser createdUser = keycloakUseCase.createUser(user, password);
        return ResponseEntity.status(HttpStatus.CREATED).body(keycloakUserDTOMapper.toDto(createdUser));
    }

    @Operation(summary = "Actualizar un usuario existente", description = "Actualiza los datos de un usuario existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PutMapping("/users/{id}")
    @SecurityRequirement(name = "bearerAuth")
    //@CasbinAuthorize(resource = "user", action = "update")
    public ResponseEntity<KeycloakUserDTO> updateUser(
            @Parameter(description = "ID del usuario a actualizar", required = true) @PathVariable String id,
            @Parameter(description = "Datos actualizados del usuario", required = true)
            @Valid @RequestBody KeycloakUserDTO userDTO,
            @Parameter(description = "Nueva contraseña (opcional)")
            @RequestParam(required = false) String password) {
        KeycloakUser user = keycloakUserDTOMapper.toModel(userDTO);
        KeycloakUser updatedUser = keycloakUseCase.updateUser(id, user, password);
        return ResponseEntity.ok(keycloakUserDTOMapper.toDto(updatedUser));
    }

    @Operation(summary = "Eliminar un usuario", description = "Elimina un usuario existente por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @DeleteMapping("/users/{id}")
    @SecurityRequirement(name = "bearerAuth")
    //@CasbinAuthorize(resource = "user", action = "delete")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID del usuario a eliminar", required = true) @PathVariable String id) {
        boolean success = keycloakUseCase.deleteUser(id);
        return success ? ResponseEntity.noContent().build() : 
                ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @Operation(summary = "Asignar roles a un usuario", description = "Asigna roles a un usuario existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Roles asignados correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PostMapping("/users/{id}/roles")
    @SecurityRequirement(name = "bearerAuth")
    //@CasbinAuthorize(resource = "user", action = "write")
    public ResponseEntity<KeycloakUserDTO> assignRoles(
            @Parameter(description = "ID del usuario", required = true) @PathVariable String id,
            @Parameter(description = "Lista de roles a asignar", required = true)
            @RequestBody List<String> roles) {
        KeycloakUser updatedUser = keycloakUseCase.assignRoles(id, roles);
        return ResponseEntity.ok(keycloakUserDTOMapper.toDto(updatedUser));
    }

    @Operation(summary = "Revocar roles de un usuario", description = "Revoca roles de un usuario existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Roles revocados correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @DeleteMapping("/users/{id}/roles")
    @SecurityRequirement(name = "bearerAuth")
    //@CasbinAuthorize(resource = "user", action = "delete")
    public ResponseEntity<KeycloakUserDTO> revokeRoles(
            @Parameter(description = "ID del usuario", required = true) @PathVariable String id,
            @Parameter(description = "Lista de roles a revocar", required = true)
            @RequestBody List<String> roles) {
        KeycloakUser updatedUser = keycloakUseCase.revokeRoles(id, roles);
        return ResponseEntity.ok(keycloakUserDTOMapper.toDto(updatedUser));
    }

    @Operation(summary = "Obtener todos los roles", description = "Retorna una lista de todos los roles disponibles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de roles obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/roles")
    @SecurityRequirement(name = "bearerAuth")
   // @CasbinAuthorize(resource = "role", action = "read")
    public ResponseEntity<List<String>> getAllRoles() {
        List<String> roles = keycloakUseCase.getAllRoles();
        return ResponseEntity.ok(roles);
    }

    @Operation(summary = "Crear un nuevo rol", description = "Crea un nuevo rol en el sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rol creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PostMapping("/roles")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> createRole(
            @Parameter(description = "Nombre del rol", required = true)
            @RequestParam String name,
            @Parameter(description = "Descripción del rol")
            @RequestParam(required = false) String description) {
        boolean success = keycloakUseCase.createRole(name, description);
        return success ? ResponseEntity.status(HttpStatus.CREATED).build() : 
                ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

    @Operation(summary = "Eliminar un rol", description = "Elimina un rol existente por su nombre")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Rol eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Rol no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @DeleteMapping("/roles/{name}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deleteRole(
            @Parameter(description = "Nombre del rol a eliminar", required = true) @PathVariable String name) {
        boolean success = keycloakUseCase.deleteRole(name);
        return success ? ResponseEntity.noContent().build() : 
                ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
