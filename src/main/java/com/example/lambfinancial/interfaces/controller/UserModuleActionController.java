package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.KeycloakUseCase;
import com.example.lambfinancial.application.usecase.UserModuleActionUseCase;
import com.example.lambfinancial.domain.model.KeycloakUser;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.interfaces.dto.ActionDTO;
import com.example.lambfinancial.interfaces.dto.UserModuleActionUpdateDTO;
import com.example.lambfinancial.interfaces.dto.UserModuleActionsDTO;
import com.example.lambfinancial.interfaces.dto.UserPermissionsDTO;
import com.example.lambfinancial.interfaces.dto.UserWithModulesAndActionsDTO;
import com.example.lambfinancial.interfaces.mapper.ActionDTOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
import java.util.stream.Collectors;

/**
 * Controlador para gestionar las asignaciones de acciones a usuarios específicos.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Module Actions", description = "API para gestionar los permisos de usuario")
public class UserModuleActionController {

    private final UserModuleActionUseCase userModuleActionUseCase;
    private final KeycloakUseCase keycloakUseCase;
    private final ActionDTOMapper actionDTOMapper;

    @Operation(summary = "Obtener módulos con permisos de usuario", description = "Retorna todos los módulos con las acciones asignadas específicamente a un usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permisos obtenidos correctamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/user-module-actions/user/{userId}")
    public ResponseEntity<UserPermissionsDTO> getUserModulePermissions(
            @Parameter(description = "ID del usuario en Keycloak", required = true) 
            @PathVariable String userId) {
        
        try {
            log.info("Obteniendo permisos para el usuario: {}", userId);
            
            // Obtener información del usuario desde Keycloak
            Optional<KeycloakUser> keycloakUser = keycloakUseCase.getUserById(userId);
            
            // Obtener los módulos y acciones agrupadas para el usuario
            Map<Module, UserModuleActionUseCase.UserModuleWithActions> userModuleActions = userModuleActionUseCase.getUserModuleActionsGrouped(userId);
            
            // Crear el DTO de respuesta
            UserPermissionsDTO response = new UserPermissionsDTO();
            response.setUserId(userId);
            
            // Si encontramos el usuario en Keycloak, añadir información adicional
            keycloakUser.ifPresent(user -> {
                String fullName = (user.getFirstName() != null ? user.getFirstName() : "") + 
                                 (user.getLastName() != null ? " " + user.getLastName() : "");
                response.setUserName(fullName.trim());
                response.setUserEmail(user.getEmail());
            });
            
            // Convertir el mapa a una lista de DTOs
            for (Map.Entry<Module, UserModuleActionUseCase.UserModuleWithActions> entry : userModuleActions.entrySet()) {
                Module module = entry.getKey();
                UserModuleActionUseCase.UserModuleWithActions userModuleWithActions = entry.getValue();
                
                UserModuleActionsDTO moduleActionsDTO = new UserModuleActionsDTO();
                moduleActionsDTO.setModuleId(module.getId());
                moduleActionsDTO.setModuleName(module.getName());
                moduleActionsDTO.setModuleCode(module.getCode());
                moduleActionsDTO.setModulePath(module.getPath());
                moduleActionsDTO.setModuleIcon(module.getIcon());
                moduleActionsDTO.setUserModuleId(userModuleWithActions.getUserModuleId());
                
                // Convertir las acciones a DTOs
                List<ActionDTO> actionDTOs = userModuleWithActions.getActions().stream()
                        .map(userModuleAction -> actionDTOMapper.toDto(userModuleAction.getAction()))
                        .collect(Collectors.toList());
                
                moduleActionsDTO.setActions(actionDTOs);
                response.getModules().add(moduleActionsDTO);
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("❌ Error al obtener permisos de usuario: {}", e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
                    "Error al obtener permisos de usuario: " + e.getMessage());
        }
    }

    @Operation(summary = "Actualizar acciones de un usuario en un módulo", description = "Actualiza las acciones asignadas a un usuario específico en un módulo, permitiendo crear, mantener o eliminar asignaciones en una sola operación")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Acciones actualizadas correctamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "404", description = "Usuario o módulo no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/user-module-actions/update")
    public ResponseEntity<Map<String, Object>> updateUserModuleActions(
            @RequestBody UserModuleActionUpdateDTO updateDTO) {

        try {
            log.info("Actualizando acciones para el usuario: {} en el módulo: {}", 
                    updateDTO.getUserId(), updateDTO.getModuleId());
            
            // Convertir DTO a modelo interno para el nuevo enfoque
            List<UserModuleActionUseCase.ModuleWithActionsDTO> modulesModel = new ArrayList<>();
            UserModuleActionUseCase.ModuleWithActionsDTO moduleModel = new UserModuleActionUseCase.ModuleWithActionsDTO();
            moduleModel.setId(updateDTO.getModuleId());
            moduleModel.setAssigned(true); // Si estamos actualizando acciones, el módulo está asignado
            
            // Convertir IDs de acciones a ActionDTO
            List<ActionDTO> actionsModel = new ArrayList<>();
            for (Long actionId : updateDTO.getActionIds()) {
                ActionDTO actionDTO = new ActionDTO();
                actionDTO.setId(actionId);
                actionDTO.setAssigned(true); // Todas las acciones en la lista están asignadas
                actionsModel.add(actionDTO);
            }
            
            moduleModel.setActions(actionsModel);
            modulesModel.add(moduleModel);
            
            // Actualizar las acciones usando el nuevo método
            Map<String, Object> result = userModuleActionUseCase.updateUserModulesAndActions(
                    updateDTO.getUserId(), modulesModel);
            
            // IMPORTANTE: Sincronizar completamente las políticas de Casbin después de actualizar las acciones
            // Esto elimina todas las políticas existentes y las vuelve a cargar desde la base de datos
            try {
                log.info("🔄 Sincronizando completamente las políticas de Casbin después de actualizar acciones de usuario...");
                int policiesCount = userModuleActionUseCase.syncAllUserCasbinPoliciesFromDatabase();
                log.info("✅ Sincronización completa de políticas de usuario en Casbin finalizada. Total: {} políticas", policiesCount);
            } catch (Exception e) {
                log.error("❌ Error al sincronizar políticas de Casbin para usuarios: {}", e.getMessage(), e);
                // Continuamos con la respuesta aunque falle la sincronización
            }
            
            // Preparar la respuesta
            Map<String, Object> response = new HashMap<>();
            response.put("user_id", updateDTO.getUserId());
            response.put("module_id", updateDTO.getModuleId());
            
            // Usar el resultado del nuevo método
            response.put("result", result);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("❌ Error al actualizar las acciones de usuario: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al actualizar las acciones de usuario: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
    
    @Operation(summary = "Actualizar módulos y acciones de un usuario", description = "Actualiza las asignaciones de módulos y acciones para un usuario específico, permitiendo asignar o desasignar módulos completos y sus acciones en una sola operación")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Módulos y acciones actualizados correctamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/user/user-module-actions")
    public ResponseEntity<Map<String, Object>> updateUserModulesAndActions(
            @RequestBody UserWithModulesAndActionsDTO updateDTO) {

        try {
            log.info("Actualizando módulos y acciones para el usuario: {}", updateDTO.getUserId());
            
            // Verificar que el usuario existe en Keycloak
            try {
                keycloakUseCase.getUserById(updateDTO.getUserId());
            } catch (Exception e) {
                log.error("❌ Error al verificar usuario en Keycloak: {}", e.getMessage());
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Usuario no encontrado en Keycloak: " + e.getMessage());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
            
            // Convertir DTO a modelo interno
            List<UserModuleActionUseCase.ModuleWithActionsDTO> modulesModel = new ArrayList<>();
            
            for (UserWithModulesAndActionsDTO.ModuleWithActionsDTO moduleDto : updateDTO.getModules()) {
                UserModuleActionUseCase.ModuleWithActionsDTO moduleModel = new UserModuleActionUseCase.ModuleWithActionsDTO();
                moduleModel.setId(moduleDto.getId());
                moduleModel.setAssigned(moduleDto.getAssigned());
                moduleModel.setUserModuleId(moduleDto.getUserModuleId());
                
                List<ActionDTO> actionsModel = new ArrayList<>();
                for (ActionDTO actionDto : moduleDto.getActions()) {
                    actionsModel.add(actionDto);
                }
                
                moduleModel.setActions(actionsModel);
                modulesModel.add(moduleModel);
            }
            
            // Actualizar módulos y acciones
            Map<String, Object> result = userModuleActionUseCase.updateUserModulesAndActions(
                    updateDTO.getUserId(), modulesModel);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("❌ Error al actualizar módulos y acciones de usuario: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al actualizar módulos y acciones de usuario: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
}
