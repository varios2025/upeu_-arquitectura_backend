package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.ModuleActionUseCase;
import com.example.lambfinancial.application.usecase.ModuleUseCase;
import com.example.lambfinancial.application.usecase.RoleModuleActionUseCase;
import com.example.lambfinancial.application.usecase.RoleModuleUseCase;
import com.example.lambfinancial.application.usecase.RoleUseCase;
import com.example.lambfinancial.application.usecase.UserModuleActionUseCase;
import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.ActionWithAssigned;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.model.RoleModuleAction;
import com.example.lambfinancial.interfaces.dto.ActionDTO;
import com.example.lambfinancial.interfaces.dto.BatchModuleRoleAssignmentDTO;
import com.example.lambfinancial.interfaces.dto.ModuleDTO;
import com.example.lambfinancial.interfaces.dto.ModuleRoleAssignmentDTO;
import com.example.lambfinancial.interfaces.dto.ModuleRoleActionUpdateDTO;
import com.example.lambfinancial.interfaces.dto.ModuleWithActionsDTO;
import com.example.lambfinancial.interfaces.dto.ModuleActionUpdateDTO;
import com.example.lambfinancial.interfaces.dto.ModuleWithRolesDTO;
import com.example.lambfinancial.interfaces.dto.RoleDTO;
import com.example.lambfinancial.interfaces.dto.UserModuleActionUpdateDTO;
import com.example.lambfinancial.interfaces.mapper.ActionDTOMapper;
import com.example.lambfinancial.interfaces.mapper.ModuleDTOMapper;
import com.example.lambfinancial.interfaces.mapper.ModuleExtendedDTOMapper;
import com.example.lambfinancial.interfaces.mapper.RoleDTOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
import java.util.stream.Collectors;

/**
 * Controlador REST para la gestión de módulos.
 * Proporciona endpoints para crear, leer, actualizar y eliminar módulos,
 * así como para obtener la estructura jerárquica de módulos.
 */
@RestController
@RequestMapping("/api/modules")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Módulos", description = "API para la gestión de módulos en el sistema")
@SecurityRequirement(name = "bearerAuth")
public class ModuleController {

    private final ModuleUseCase moduleUseCase;
    private final ModuleDTOMapper moduleDTOMapper;
    private final RoleModuleUseCase roleModuleUseCase;
    private final RoleDTOMapper roleDTOMapper;
    private final RoleUseCase roleUseCase;
    private final RoleModuleActionUseCase roleModuleActionUseCase;
    private final UserModuleActionUseCase userModuleActionUseCase;
    private final ActionDTOMapper actionDTOMapper;
    private final ModuleExtendedDTOMapper moduleExtendedDTOMapper;
    private final ModuleActionUseCase moduleActionUseCase;

    @Operation(summary = "Obtener todos los módulos", description = "Retorna una lista plana de todos los módulos sin estructura jerárquica")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de módulos obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<ModuleDTO>> getAllModules() {
        // Obtener todos los módulos como una lista plana
        List<Module> modules = moduleUseCase.findAll();
        
        // Ordenar los módulos por el campo order
        List<Module> sortedModules = modules.stream()
                .sorted((m1, m2) -> {
                    // Manejar nulls en el campo order
                    if (m1.getOrder() == null && m2.getOrder() == null) return 0;
                    if (m1.getOrder() == null) return 1;
                    if (m2.getOrder() == null) return -1;
                    return m1.getOrder().compareTo(m2.getOrder());
                })
                .collect(Collectors.toList());
        
        // Convertir a DTOs
        List<ModuleDTO> moduleDTOs = moduleDTOMapper.toDtoList(sortedModules);
        
        log.info("Retornando lista plana de módulos con {} módulos", moduleDTOs.size());
        
        return ResponseEntity.ok(moduleDTOs);
    }
    
    @Operation(summary = "Obtener árbol de módulos", description = "Retorna una lista completa de todos los módulos organizados jerárquicamente con sus acciones asociadas")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Árbol de módulos con acciones obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/tree")
    public ResponseEntity<List<ModuleDTO>> getModuleTree() {
        // Obtener todos los módulos organizados jerárquicamente (padres con sus hijos)
        List<Module> moduleTree = moduleUseCase.getModuleTree();
        
        // Convertir a DTOs (el mapper ya maneja la estructura jerárquica)
        List<ModuleDTO> moduleDTOs = moduleDTOMapper.toDtoList(moduleTree);
        
        // Agregar las acciones asociadas a cada módulo
        populateModuleActions(moduleDTOs);
        
        log.info("Retornando árbol jerárquico de módulos con {} módulos padre y sus acciones asociadas", moduleDTOs.size());
        
        return ResponseEntity.ok(moduleDTOs);
    }
    
    /**
     * Método auxiliar para poblar las acciones asociadas a cada módulo de forma recursiva
     * 
     * @param modules Lista de módulos a poblar con sus acciones
     */
    private void populateModuleActions(List<ModuleDTO> modules) {
        if (modules == null || modules.isEmpty()) {
            return;
        }
        
        for (ModuleDTO module : modules) {
            // Obtener las acciones asociadas al módulo
            if (module.getId() != null) {
                List<Action> moduleActions = moduleActionUseCase.getActionsByModuleId(module.getId());
                List<ActionDTO> actionDTOs = actionDTOMapper.toDtoList(moduleActions);
                module.setActions(actionDTOs);
            }
            
            // Procesar recursivamente los módulos hijos
            if (module.getChildren() != null && !module.getChildren().isEmpty()) {
                populateModuleActions(module.getChildren());
            }
        }
    }
    


    @Operation(summary = "Obtener módulo por ID", description = "Retorna un módulo según su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Módulo encontrado"),
            @ApiResponse(responseCode = "404", description = "Módulo no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<ModuleDTO> getModuleById(
            @Parameter(description = "ID del módulo", required = true) @PathVariable Long id) {
        return moduleUseCase.findById(id)
                .map(module -> {
                    // Convertir el módulo a DTO sin información adicional
                    ModuleDTO moduleDTO = moduleDTOMapper.toDto(module);
                    return ResponseEntity.ok(moduleDTO);
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Módulo no encontrado con ID: " + id));
    }

    @Operation(summary = "Crear un nuevo módulo", description = "Crea un nuevo módulo en el sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Módulo creado correctamente",
                    content = @Content(schema = @Schema(implementation = ModuleDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PostMapping
    public ResponseEntity<ModuleDTO> createModule(
            @Parameter(description = "Datos del módulo a crear", required = true)
            @Valid @RequestBody ModuleDTO moduleDTO) {
        Module module = moduleDTOMapper.toModel(moduleDTO);
        
        // Si se especifica un parentId, buscamos el módulo padre
        if (moduleDTO.getParentId() != null) {
            moduleUseCase.findById(moduleDTO.getParentId())
                    .ifPresent(module::setParent);
        }
        
        Module createdModule = moduleUseCase.createModule(module);
        return ResponseEntity.status(HttpStatus.CREATED).body(moduleDTOMapper.toDto(createdModule));
    }

    @Operation(summary = "Actualizar un módulo existente", description = "Actualiza los datos de un módulo existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Módulo actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Módulo no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<ModuleDTO> updateModule(
            @Parameter(description = "ID del módulo a actualizar", required = true) @PathVariable Long id,
            @Parameter(description = "Datos actualizados del módulo", required = true)
            @Valid @RequestBody ModuleDTO moduleDTO) {
        Module module = moduleDTOMapper.toModel(moduleDTO);
        
        // Si se especifica un parentId, buscamos el módulo padre
        if (moduleDTO.getParentId() != null) {
            moduleUseCase.findById(moduleDTO.getParentId())
                    .ifPresent(module::setParent);
        }
        
        Module updatedModule = moduleUseCase.updateModule(id, module);
        return ResponseEntity.ok(moduleDTOMapper.toDto(updatedModule));
    }

    @Operation(summary = "Eliminar un módulo", description = "Elimina un módulo existente por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Módulo eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Módulo no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModule(
            @Parameter(description = "ID del módulo a eliminar", required = true) @PathVariable Long id) {
        moduleUseCase.deleteModule(id);
        return ResponseEntity.noContent().build();
    }
    


    @Operation(summary = "Obtener módulos padre", description = "Retorna una lista de todos los módulos padre (sin módulo padre)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de módulos padre obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/parents")
    public ResponseEntity<List<ModuleDTO>> getParentModules() {
        List<Module> parentModules = moduleUseCase.findParentModules();
        return ResponseEntity.ok(moduleDTOMapper.toDtoList(parentModules));
    }

    @Operation(summary = "Obtener módulos hijo", description = "Retorna una lista de todos los módulos hijo de un módulo padre específico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de módulos hijo obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/children/{parentId}")
    public ResponseEntity<List<ModuleDTO>> getChildModules(
            @Parameter(description = "ID del módulo padre", required = true) @PathVariable Long parentId) {
        List<Module> childModules = moduleUseCase.findChildModules(parentId);
        return ResponseEntity.ok(moduleDTOMapper.toDtoList(childModules));
    }

    @Operation(summary = "Obtener árbol de módulos", description = "Retorna la estructura jerárquica completa de módulos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Árbol de módulos obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/tree2")
    public ResponseEntity<List<ModuleDTO>> getModuleTree2() {
        List<Module> moduleTree = moduleUseCase.getModuleTree();
        return ResponseEntity.ok(moduleDTOMapper.toDtoList(moduleTree));
    }
    
    @Operation(summary = "Obtener módulo con sus roles asociados", description = "Retorna un módulo con la lista de roles que tienen acceso a él")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Módulo con roles encontrado"),
            @ApiResponse(responseCode = "404", description = "Módulo no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/{id}/with-roles")
    public ResponseEntity<ModuleWithRolesDTO> getModuleWithRoles(
            @Parameter(description = "ID del módulo", required = true) @PathVariable Long id) {
        // Verificar que el módulo existe
        return moduleUseCase.findById(id)
                .map(module -> {
                    // Convertir el módulo a DTO
                    ModuleDTO moduleDTO = moduleDTOMapper.toDto(module);
                    
                    // Agregar las acciones asociadas al módulo
                    List<Action> moduleActions = moduleActionUseCase.getActionsByModuleId(id);
                    moduleDTO.setActions(actionDTOMapper.toDtoList(moduleActions));
                    
                    // Obtener los roles asociados al módulo directamente
                    List<RoleModule> roleModules = roleModuleUseCase.getRoleModulesByModuleId(id);
                    List<RoleDTO> roleDTOs = roleModules.stream()
                            .map(roleModule -> {
                                RoleDTO roleDTO = roleDTOMapper.toDto(roleModule.getRole());
                                roleDTO.setModuleRoleId(roleModule.getId());
                                
                                // Obtener las acciones asociadas a este rol y módulo
                                List<RoleModuleAction> roleModuleActions = roleModuleActionUseCase
                                        .getRoleModuleActionsByRoleModuleId(roleModule.getId());
                                
                                List<ActionDTO> actionDTOs = roleModuleActions.stream()
                                        .map(rma -> {
                                            ActionDTO actionDTO = actionDTOMapper.toDto(rma.getAction());
                                            actionDTO.setModuleRoleActionId(rma.getId());
                                            return actionDTO;
                                        })
                                        .collect(Collectors.toList());
                                
                                roleDTO.setActions(actionDTOs);
                                return roleDTO;
                            })
                            .collect(Collectors.toList());
                    
                    // Crear el DTO de respuesta
                    ModuleWithRolesDTO response = new ModuleWithRolesDTO();
                    response.setModule(moduleDTO);
                    response.setRoles(roleDTOs);
                    
                    return ResponseEntity.ok(response);
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Módulo no encontrado con ID: " + id));
    }
    
    @Operation(summary = "Obtener roles asociados a un módulo", description = "Retorna una lista de todos los roles que tienen acceso al módulo especificado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de roles obtenida correctamente"),
            @ApiResponse(responseCode = "404", description = "Módulo no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/{id}/roles")
    public ResponseEntity<List<RoleDTO>> getModuleRoles(
            @Parameter(description = "ID del módulo", required = true) @PathVariable Long id) {
        // Verificar que el módulo existe
        if (!moduleUseCase.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        // Obtener los RoleModule asociados al módulo
        List<RoleModule> roleModules = roleModuleUseCase.getRoleModulesByModuleId(id);
        
        // Extraer los roles de los RoleModule
        List<Role> roles = roleModules.stream()
                .map(RoleModule::getRole)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(roleDTOMapper.toDtoList(roles));
    }
    
    @Operation(summary = "Asignar roles a un módulo", description = "Asigna una lista de roles a un módulo específico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Roles asignados correctamente"),
            @ApiResponse(responseCode = "404", description = "Módulo no encontrado", content = @Content),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PostMapping("/{id}/roles")
    public ResponseEntity<List<RoleDTO>> assignRolesToModule(
            @Parameter(description = "ID del módulo", required = true) @PathVariable Long id,
            @Parameter(description = "Lista de IDs de roles a asignar", required = true)
            @Valid @RequestBody ModuleRoleAssignmentDTO assignmentDTO) {
        // Verificar que el módulo existe
        Module module = moduleUseCase.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Módulo no encontrado con ID: " + id));
        
        // Obtener asignaciones existentes para este módulo
        List<RoleModule> existingRoleModules = roleModuleUseCase.getRoleModulesByModuleId(id);
        
        // Crear un mapa de roleId -> RoleModule para acceso rápido
        Map<Long, RoleModule> existingRoleModuleMap = new HashMap<>();
        for (RoleModule rm : existingRoleModules) {
            existingRoleModuleMap.put(rm.getRole().getId(), rm);
        }
        
        // Lista de roles que se mantendrán asignados
        List<Role> assignedRoles = new ArrayList<>();
        
        // Procesar cada rol en el payload
        for (Long roleId : assignmentDTO.getRoleIds()) {
            // Verificar si el rol ya está asignado
            if (existingRoleModuleMap.containsKey(roleId)) {
                // El rol ya está asignado, lo mantenemos
                RoleModule existingRoleModule = existingRoleModuleMap.get(roleId);
                assignedRoles.add(existingRoleModule.getRole());
                // Removemos del mapa para saber cuáles eliminar después
                existingRoleModuleMap.remove(roleId);
            } else {
                // El rol no está asignado, creamos una nueva asignación
                roleUseCase.findById(roleId).ifPresent(role -> {
                    RoleModule roleModule = new RoleModule();
                    roleModule.setModule(module);
                    roleModule.setRole(role);
                    roleModuleUseCase.createRoleModule(roleModule);
                    assignedRoles.add(role);
                });
            }
        }
        
        // Los roles que quedan en el mapa son los que se deben eliminar
        for (RoleModule roleModuleToDelete : existingRoleModuleMap.values()) {
            // Primero eliminar las acciones asociadas al role-module para evitar violación de FK
            roleModuleActionUseCase.removeAllActionsFromRoleModule(roleModuleToDelete.getId());
            // Luego eliminar el role-module
            roleModuleUseCase.deleteRoleModule(roleModuleToDelete.getId());
        }
        
        return ResponseEntity.ok(roleDTOMapper.toDtoList(assignedRoles));
    }
    
    @Operation(summary = "Asignar roles a módulos en lote", description = "Asigna roles a múltiples módulos en una sola operación")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Roles asignados correctamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "404", description = "Módulo o rol no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/batch-assign-roles")
    public ResponseEntity<Map<String, Object>> batchAssignRolesToModules(
            @RequestBody BatchModuleRoleAssignmentDTO batchAssignmentDTO) {
        
        Map<String, Object> response = new HashMap<>();
        Map<Long, List<Long>> successfulAssignments = new HashMap<>();
        List<String> errors = new ArrayList<>();
        
        for (ModuleRoleAssignmentDTO assignment : batchAssignmentDTO.getAssignments()) {
            try {
                // Obtener el módulo
                Module module = moduleUseCase.getModuleById(assignment.getModuleId())
                        .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + assignment.getModuleId()));
                
                List<Long> assignedRoleIds = new ArrayList<>();
                
                // Procesar cada ID de rol
                for (Long roleId : assignment.getRoleIds()) {
                    try {
                        // Obtener el rol
                        Role role = roleUseCase.getRoleById(roleId)
                                .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado con ID: " + roleId));
                        
                        // Asignar el rol al módulo
                        roleModuleUseCase.assignRoleToModule(module, role);
                        
                        // Agregar el ID del rol a la lista de asignaciones exitosas
                        assignedRoleIds.add(roleId);
                    } catch (Exception e) {
                        // Registrar el error para este rol específico
                        errors.add("Error al asignar el rol " + roleId + " al módulo " + module.getId() + ": " + e.getMessage());
                    }
                }
                
                // Agregar las asignaciones exitosas para este módulo
                if (!assignedRoleIds.isEmpty()) {
                    successfulAssignments.put(module.getId(), assignedRoleIds);
                }
            } catch (Exception e) {
                // Registrar el error para este módulo específico
                errors.add("Error al procesar el módulo " + assignment.getModuleId() + ": " + e.getMessage());
            }
        }
        
        response.put("successful_assignments", successfulAssignments);
        response.put("errors", errors);
        
        // Sincronizar completamente las políticas de Casbin después de asignar roles
        try {
            log.info("🔄 Sincronizando completamente las políticas de Casbin después de asignar roles...");
            int policiesCount = roleModuleActionUseCase.syncAllCasbinPoliciesFromDatabase();
            log.info("✅ Sincronización completa de políticas de Casbin finalizada. Total: {} políticas", policiesCount);
        } catch (Exception e) {
            log.error("❌ Error al sincronizar políticas de Casbin: {}", e.getMessage(), e);
            // Continuamos con la respuesta aunque falle la sincronización
        }
        
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "Actualizar acciones de un rol-módulo", description = "Actualiza las acciones asignadas a un rol-módulo, permitiendo crear, mantener o eliminar asignaciones en una sola operación")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Acciones actualizadas correctamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "404", description = "Rol-módulo o acción no encontrada"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/role-module-actions")
    public ResponseEntity<Map<String, Object>> updateRoleModuleActions(
            @RequestBody ModuleRoleActionUpdateDTO updateDTO) {

        try {
            // Validar que el rol-módulo exista
            roleModuleUseCase.getRoleModuleById(updateDTO.getRoleModuleId())
                    .orElseThrow(() -> new IllegalArgumentException("Rol-módulo no encontrado con ID: " + updateDTO.getRoleModuleId()));
            
            log.info("Actualizando acciones para el rol-módulo: {}", updateDTO.getRoleModuleId());
            
            // Actualizar las acciones
            RoleModuleActionUseCase.ActionUpdateSummary summary = roleModuleActionUseCase.updateRoleModuleActions(updateDTO);
            
            // IMPORTANTE: Sincronizar completamente las políticas de Casbin después de actualizar las acciones
            // Esto elimina todas las políticas existentes y las vuelve a cargar desde la base de datos
            try {
                log.info("🔄 Sincronizando completamente las políticas de Casbin después de actualizar acciones...");
                int policiesCount = roleModuleActionUseCase.syncAllCasbinPoliciesFromDatabase();
                log.info("✅ Sincronización completa de políticas de Casbin finalizada. Total: {} políticas", policiesCount);
            } catch (Exception e) {
                log.error("❌ Error al sincronizar políticas de Casbin: {}", e.getMessage(), e);
                // Continuamos con la respuesta aunque falle la sincronización
            }
            
            // Preparar la respuesta
            Map<String, Object> response = new HashMap<>();
            response.put("role_module_id", updateDTO.getRoleModuleId());
            
            response.put("created", summary.getCreated());
            response.put("removed", summary.getRemoved());
            response.put("unchanged", summary.getUnchanged());
            response.put("errors", summary.getErrors());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("❌ Error al actualizar las acciones: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al actualizar las acciones: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
    
    @Operation(summary = "Actualizar acciones de un usuario en un módulo", description = "Actualiza las acciones asignadas a un usuario específico en un módulo, permitiendo crear, mantener o eliminar asignaciones en una sola operación")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Acciones actualizadas correctamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "404", description = "Usuario o módulo no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/user-module-actions")
    public ResponseEntity<Map<String, Object>> updateUserModuleActions(
            @RequestBody UserModuleActionUpdateDTO updateDTO) {

        try {
            // Validar que el módulo exista
            moduleUseCase.getModuleById(updateDTO.getModuleId())
                    .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + updateDTO.getModuleId()));
            
            log.info("Actualizando acciones para el usuario: {} en el módulo: {}", 
                    updateDTO.getUserId(), updateDTO.getModuleId());
            
            // Si la lista de actionIds es null o vacía, se eliminarán todas las asignaciones del usuario para ese módulo
            List<Long> actionIds = updateDTO.getActionIds();
            if (actionIds == null) {
                actionIds = new ArrayList<>();
                log.info("No se enviaron acciones, se eliminarán todas las asignaciones del usuario {} para el módulo {}",
                        updateDTO.getUserId(), updateDTO.getModuleId());
            }
            
            // Convertir DTO a modelo interno para el nuevo enfoque
            List<UserModuleActionUseCase.ModuleWithActionsDTO> modulesModel = new ArrayList<>();
            UserModuleActionUseCase.ModuleWithActionsDTO moduleModel = new UserModuleActionUseCase.ModuleWithActionsDTO();
            moduleModel.setId(updateDTO.getModuleId());
            moduleModel.setAssigned(true); // Si estamos actualizando acciones, el módulo está asignado
            
            // Convertir IDs de acciones a ActionDTO
            List<ActionDTO> actionsModel = new ArrayList<>();
            for (Long actionId : actionIds) {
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
    
    @Operation(summary = "Obtener todos los módulos con sus acciones disponibles", description = "Retorna una lista de todos los módulos con sus acciones disponibles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de módulos con acciones obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/with-actions")
    public ResponseEntity<List<ModuleWithActionsDTO>> getAllModulesWithActions() {
        Map<String, Object> result = moduleUseCase.getAllModulesWithActions();
        
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        
        @SuppressWarnings("unchecked")
        List<Module> modules = (List<Module>) result.get("modules");
        
        @SuppressWarnings("unchecked")
        Map<Long, List<Action>> moduleActionsMap = (Map<Long, List<Action>>) result.get("moduleActionsMap");
        
        List<ModuleWithActionsDTO> dtoList = moduleExtendedDTOMapper.toModuleWithActionsDTOList(modules, moduleActionsMap);
        
        return ResponseEntity.ok(dtoList);
    }
    
    @Operation(summary = "Obtener un módulo con sus acciones disponibles", description = "Retorna un módulo específico con sus acciones disponibles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Módulo con acciones encontrado"),
            @ApiResponse(responseCode = "404", description = "Módulo no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/{id}/with-actions")
    public ResponseEntity<ModuleWithActionsDTO> getModuleWithActions(
            @Parameter(description = "ID del módulo a consultar", required = true)
            @PathVariable Long id) {
        Map<String, Object> result = moduleUseCase.getModuleWithActions(id);
        
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        
        Module module = (Module) result.get("module");
        
        @SuppressWarnings("unchecked")
        List<Action> actions = (List<Action>) result.get("actions");
        
        ModuleWithActionsDTO dto = moduleExtendedDTOMapper.toModuleWithActionsDTO(module, actions);
        
        return ResponseEntity.ok(dto);
    }
    
    /**
     * Actualiza las acciones asignadas a un módulo.
     * 
     * @param updateDTO DTO con el ID del módulo y la lista de acciones a actualizar
     * @return Resultado de la operación con las acciones creadas, eliminadas y errores
     */
    @Operation(summary = "Actualizar acciones de un módulo", description = "Actualiza las acciones asignadas a un módulo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Acciones actualizadas correctamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "404", description = "Módulo no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/module-actions")
    public ResponseEntity<Map<String, Object>> updateModuleActions(
            @RequestBody ModuleActionUpdateDTO updateDTO) {
        log.info("Actualizando acciones para el módulo con ID: {}", updateDTO.getModuleId());
        
        // Validar que el módulo existe
        moduleUseCase.getModuleById(updateDTO.getModuleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                        "Módulo no encontrado con ID: " + updateDTO.getModuleId()));
        
        // Convertir los DTOs a entidades de dominio
        List<ActionWithAssigned> actions = new ArrayList<>();
        for (ActionDTO actionDTO : updateDTO.getActions()) {
            ActionWithAssigned action = new ActionWithAssigned();
            action.setId(actionDTO.getId());
            action.setName(actionDTO.getName());
            action.setDescription(actionDTO.getDescription());
            action.setAssigned(actionDTO.getAssigned());
            actions.add(action);
        }
        
        // Actualizar las acciones del módulo
        Map<String, Object> result = moduleActionUseCase.updateModuleActions(updateDTO.getModuleId(), actions);
        
        // Sincronizar políticas de Casbin
        try {
            // Usar el RoleModuleActionUseCase para sincronizar las políticas
            int policiesCount = roleModuleActionUseCase.syncAllCasbinPoliciesFromDatabase();
            result.put("policiesSynced", true);
            result.put("policiesCount", policiesCount);
        } catch (Exception e) {
            log.error("Error al sincronizar políticas de Casbin: {}", e.getMessage());
            result.put("policiesSynced", false);
            result.put("policySyncError", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }
    
    // Los métodos populateRolesForModule y populateUsersForModule han sido eliminados
    // ya que los campos roles y users fueron eliminados del ModuleDTO
    // Ahora solo se usa el método populateModuleActions para agregar las acciones a cada módulo
}
