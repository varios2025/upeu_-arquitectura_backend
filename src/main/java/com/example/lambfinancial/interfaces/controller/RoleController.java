package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.RoleUseCase;
import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.model.RoleModuleAction;
import com.example.lambfinancial.interfaces.dto.RoleDTO;
import com.example.lambfinancial.interfaces.dto.RoleWithModuleCountDTO;
import com.example.lambfinancial.interfaces.dto.RoleWithModulesAndActionsDTO;
import com.example.lambfinancial.interfaces.mapper.RoleDTOMapper;
import com.example.lambfinancial.interfaces.mapper.RoleExtendedDTOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para la gestión de roles.
 * Proporciona endpoints para crear, leer, actualizar y eliminar roles,
 * así como para sincronizar roles con Keycloak.
 */
@RestController
@RequestMapping("/api/roles")
@Tag(name = "Roles", description = "API para la gestión de roles en el sistema")
@SecurityRequirement(name = "bearerAuth")
public class RoleController {

    private final RoleUseCase roleUseCase;
    private final RoleDTOMapper roleDTOMapper;
    private final RoleExtendedDTOMapper roleExtendedDTOMapper;
    
    public RoleController(RoleUseCase roleUseCase, RoleDTOMapper roleDTOMapper, RoleExtendedDTOMapper roleExtendedDTOMapper) {
        this.roleUseCase = roleUseCase;
        this.roleDTOMapper = roleDTOMapper;
        this.roleExtendedDTOMapper = roleExtendedDTOMapper;
    }

    @Operation(summary = "Obtener todos los roles", description = "Retorna una lista de todos los roles disponibles en el sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de roles obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<RoleDTO>> getAllRoles() {
        List<Role> roles = roleUseCase.findAll();
        return ResponseEntity.ok(roleDTOMapper.toDtoList(roles));
    }

    @Operation(summary = "Obtener rol por ID", description = "Retorna un rol según su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rol encontrado"),
            @ApiResponse(responseCode = "404", description = "Rol no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<RoleDTO> getRoleById(
            @Parameter(description = "ID del rol", required = true) @PathVariable Long id) {
        return roleUseCase.findById(id)
                .map(role -> ResponseEntity.ok(roleDTOMapper.toDto(role)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rol no encontrado con ID: " + id));
    }

    @Operation(summary = "Crear un nuevo rol", description = "Crea un nuevo rol en el sistema y en Keycloak")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rol creado correctamente",
                    content = @Content(schema = @Schema(implementation = RoleDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PostMapping
    public ResponseEntity<RoleDTO> createRole(
            @Parameter(description = "Datos del rol a crear", required = true)
            @Valid @RequestBody RoleDTO roleDTO) {
        Role role = roleDTOMapper.toModel(roleDTO);
        Role createdRole = roleUseCase.createRole(role);
        return ResponseEntity.status(HttpStatus.CREATED).body(roleDTOMapper.toDto(createdRole));
    }

    @Operation(summary = "Actualizar un rol existente", description = "Actualiza los datos de un rol existente en el sistema y en Keycloak")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rol actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Rol no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<RoleDTO> updateRole(
            @Parameter(description = "ID del rol a actualizar", required = true) @PathVariable Long id,
            @Parameter(description = "Datos actualizados del rol", required = true)
            @Valid @RequestBody RoleDTO roleDTO) {
        Role role = roleDTOMapper.toModel(roleDTO);
        Role updatedRole = roleUseCase.updateRole(id, role);
        return ResponseEntity.ok(roleDTOMapper.toDto(updatedRole));
    }

    @Operation(summary = "Eliminar un rol", description = "Elimina un rol existente por su ID del sistema y de Keycloak")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Rol eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Rol no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(
            @Parameter(description = "ID del rol a eliminar", required = true) @PathVariable Long id) {
        roleUseCase.deleteRole(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Sincronizar roles con Keycloak", description = "Realiza una sincronización bidireccional de roles entre el sistema y Keycloak")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sincronización completada correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PostMapping("/sync")
    public ResponseEntity<List<RoleDTO>> syncRoles() {
        List<Role> syncedRoles = roleUseCase.syncBidirectional();
        return ResponseEntity.ok(roleDTOMapper.toDtoList(syncedRoles));
    }

    @Operation(summary = "Obtener todos los roles con el conteo de módulos asignados", description = "Retorna una lista de todos los roles con la cantidad de módulos asignados a cada uno")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de roles con conteo de módulos obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/with-module-count")
    @SuppressWarnings("unchecked")
    public ResponseEntity<List<RoleWithModuleCountDTO>> getAllRolesWithModuleCount() {
        Map<String, Object> resultMap = roleUseCase.getAllRolesWithModuleCount();

        List<Role> roles = (List<Role>) resultMap.get("roles");
        Map<Long, Integer> moduleCounts = (Map<Long, Integer>) resultMap.get("moduleCounts");

        List<RoleWithModuleCountDTO> dtoList = roleExtendedDTOMapper.toRoleWithModuleCountDTOList(roles, moduleCounts);

        return ResponseEntity.ok(dtoList);
    }

    @Operation(summary = "Obtener un rol con sus módulos asignados y acciones",
            description = "Retorna un rol específico con todos sus módulos asignados y las acciones que tiene permitidas en cada módulo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rol con módulos y acciones encontrado"),
            @ApiResponse(responseCode = "404", description = "Rol no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/{id}/with-modules-and-actions")
    @SuppressWarnings("unchecked")
    public ResponseEntity<RoleWithModulesAndActionsDTO> getRoleWithModulesAndActions(
            @Parameter(description = "ID del rol", required = true) @PathVariable Long id) {

        Map<String, Object> resultMap = roleUseCase.getRoleWithModulesAndActions(id);

        if (resultMap == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Rol no encontrado con ID: " + id);
        }

        Role role = (Role) resultMap.get("role");
        List<RoleModule> roleModules = (List<RoleModule>) resultMap.get("roleModules");
        Map<Long, List<RoleModuleAction>> moduleActionsMap = (Map<Long, List<RoleModuleAction>>) resultMap.get("moduleActions");

        RoleWithModulesAndActionsDTO dto = roleExtendedDTOMapper.toRoleWithModulesAndActionsDTO(role, roleModules, moduleActionsMap);

        return ResponseEntity.ok(dto);
    }
    
    @Operation(summary = "Actualizar asignaciones de módulos y acciones para un rol",
            description = "Actualiza las asignaciones de módulos y acciones para un rol específico según el estado (assigned) de cada módulo y acción")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Asignaciones actualizadas correctamente"),
            @ApiResponse(responseCode = "404", description = "Rol no encontrado", content = @Content),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PutMapping("/{id}/modules-and-actions")
    @SuppressWarnings("unchecked")
    public ResponseEntity<RoleWithModulesAndActionsDTO> updateRoleModulesAndActions(
            @Parameter(description = "ID del rol", required = true) @PathVariable Long id,
            @Parameter(description = "Datos del rol con módulos y acciones a actualizar", required = true)
            @Valid @RequestBody RoleWithModulesAndActionsDTO roleDTO) {
        
        // Verificar que el ID en la ruta coincida con el del cuerpo
        if (roleDTO.getId() != null && !roleDTO.getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El ID del rol en la ruta no coincide con el ID en el cuerpo");
        }
        
        // Actualizar las asignaciones
        Map<String, Object> resultMap = roleUseCase.updateRoleModulesAndActions(id, roleDTO.getModules());
        
        Role role = (Role) resultMap.get("role");
        List<RoleModule> roleModules = (List<RoleModule>) resultMap.get("roleModules");
        Map<Long, List<RoleModuleAction>> moduleActionsMap = (Map<Long, List<RoleModuleAction>>) resultMap.get("moduleActions");
        
        RoleWithModulesAndActionsDTO updatedDto = roleExtendedDTOMapper.toRoleWithModulesAndActionsDTO(role, roleModules, moduleActionsMap);
        
        return ResponseEntity.ok(updatedDto);
    }
}
