package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.RoleModuleUseCase;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.interfaces.dto.ModuleDTO;
import com.example.lambfinancial.interfaces.dto.RoleModuleDTO;
import com.example.lambfinancial.interfaces.mapper.ModuleDTOMapper;
import com.example.lambfinancial.interfaces.mapper.RoleModuleDTOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Controlador REST para operaciones relacionadas con la asignación de módulos a roles.
 */
@RestController
@RequestMapping("/api/role-modules")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "RoleModule", description = "API para gestionar asignaciones de módulos a roles")
public class RoleModuleController {

    private final RoleModuleUseCase roleModuleUseCase;
    private final RoleModuleDTOMapper roleModuleDTOMapper;
    private final ModuleDTOMapper moduleDTOMapper;

    @GetMapping
    @Operation(summary = "Obtener todas las asignaciones de módulos a roles", description = "Retorna una lista de todas las asignaciones de módulos a roles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Asignaciones encontradas",
                    content = @Content(schema = @Schema(implementation = RoleModuleDTO.class)))
    })
    public ResponseEntity<List<RoleModuleDTO>> getAllRoleModules() {
        log.info("REST request para obtener todas las asignaciones de módulos a roles");
        List<RoleModule> roleModules = roleModuleUseCase.getAllRoleModules();
        return ResponseEntity.ok(roleModuleDTOMapper.toDtoList(roleModules));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una asignación de módulo a rol por ID", description = "Retorna una asignación de módulo a rol según el ID proporcionado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Asignación encontrada",
                    content = @Content(schema = @Schema(implementation = RoleModuleDTO.class))),
            @ApiResponse(responseCode = "404", description = "Asignación no encontrada")
    })
    public ResponseEntity<RoleModuleDTO> getRoleModuleById(
            @Parameter(description = "ID de la asignación", required = true)
            @PathVariable Long id) {
        log.info("REST request para obtener la asignación de módulo a rol con ID: {}", id);
        return roleModuleUseCase.getRoleModuleById(id)
                .map(roleModule -> ResponseEntity.ok(roleModuleDTOMapper.toDto(roleModule)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear una nueva asignación de módulo a rol", description = "Crea una nueva asignación de módulo a rol con los datos proporcionados")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Asignación creada",
                    content = @Content(schema = @Schema(implementation = RoleModuleDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de asignación inválidos")
    })
    public ResponseEntity<RoleModuleDTO> createRoleModule(
            @Parameter(description = "Datos de la asignación a crear", required = true)
            @Valid @RequestBody RoleModuleDTO roleModuleDTO) {
        log.info("REST request para crear una nueva asignación de módulo a rol");
        RoleModule roleModule = roleModuleDTOMapper.toDomain(roleModuleDTO);
        RoleModule createdRoleModule = roleModuleUseCase.createRoleModule(roleModule);
        return ResponseEntity.status(HttpStatus.CREATED).body(roleModuleDTOMapper.toDto(createdRoleModule));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una asignación de módulo a rol existente", description = "Actualiza una asignación de módulo a rol existente con los datos proporcionados")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Asignación actualizada",
                    content = @Content(schema = @Schema(implementation = RoleModuleDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de asignación inválidos"),
            @ApiResponse(responseCode = "404", description = "Asignación no encontrada")
    })
    public ResponseEntity<RoleModuleDTO> updateRoleModule(
            @Parameter(description = "ID de la asignación a actualizar", required = true)
            @PathVariable Long id,
            @Parameter(description = "Datos actualizados de la asignación", required = true)
            @Valid @RequestBody RoleModuleDTO roleModuleDTO) {
        log.info("REST request para actualizar la asignación de módulo a rol con ID: {}", id);
        RoleModule roleModule = roleModuleDTOMapper.toDomain(roleModuleDTO);
        try {
            RoleModule updatedRoleModule = roleModuleUseCase.updateRoleModule(id, roleModule);
            return ResponseEntity.ok(roleModuleDTOMapper.toDto(updatedRoleModule));
        } catch (IllegalArgumentException e) {
            log.error("Error al actualizar la asignación: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una asignación de módulo a rol", description = "Elimina una asignación de módulo a rol según el ID proporcionado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Asignación eliminada"),
            @ApiResponse(responseCode = "404", description = "Asignación no encontrada")
    })
    public ResponseEntity<Void> deleteRoleModule(
            @Parameter(description = "ID de la asignación a eliminar", required = true)
            @PathVariable Long id) {
        log.info("REST request para eliminar la asignación de módulo a rol con ID: {}", id);
        if (roleModuleUseCase.getRoleModuleById(id).isPresent()) {
            roleModuleUseCase.deleteRoleModule(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/role/{roleId}")
    @Operation(summary = "Obtener asignaciones por ID de rol", description = "Retorna una lista de asignaciones para el rol especificado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Asignaciones encontradas",
                    content = @Content(schema = @Schema(implementation = RoleModuleDTO.class)))
    })
    public ResponseEntity<List<RoleModuleDTO>> getRoleModulesByRoleId(
            @Parameter(description = "ID del rol", required = true)
            @PathVariable Long roleId) {
        log.info("REST request para obtener asignaciones de módulos para el rol con ID: {}", roleId);
        List<RoleModule> roleModules = roleModuleUseCase.getRoleModulesByRoleId(roleId);
        return ResponseEntity.ok(roleModuleDTOMapper.toDtoList(roleModules));
    }

    @GetMapping("/module/{moduleId}")
    @Operation(summary = "Obtener asignaciones por ID de módulo", description = "Retorna una lista de asignaciones para el módulo especificado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Asignaciones encontradas",
                    content = @Content(schema = @Schema(implementation = RoleModuleDTO.class)))
    })
    public ResponseEntity<List<RoleModuleDTO>> getRoleModulesByModuleId(
            @Parameter(description = "ID del módulo", required = true)
            @PathVariable Long moduleId) {
        log.info("REST request para obtener asignaciones de roles para el módulo con ID: {}", moduleId);
        List<RoleModule> roleModules = roleModuleUseCase.getRoleModulesByModuleId(moduleId);
        return ResponseEntity.ok(roleModuleDTOMapper.toDtoList(roleModules));
    }

    @GetMapping("/active-modules/role/{roleId}")
    @Operation(summary = "Obtener módulos activos por ID de rol", description = "Retorna una lista de módulos activos para el rol especificado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Módulos encontrados",
                    content = @Content(schema = @Schema(implementation = ModuleDTO.class)))
    })
    public ResponseEntity<List<ModuleDTO>> getActiveModulesByRoleId(
            @Parameter(description = "ID del rol", required = true)
            @PathVariable Long roleId) {
        log.info("REST request para obtener módulos activos para el rol con ID: {}", roleId);
        List<Module> modules = roleModuleUseCase.getActiveModulesByRoleId(roleId);
        return ResponseEntity.ok(moduleDTOMapper.toDtoList(modules));
    }

    @GetMapping("/active-modules/role-name/{roleName}")
    @Operation(summary = "Obtener módulos activos por nombre de rol", description = "Retorna una lista de módulos activos para el rol especificado por nombre")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Módulos encontrados",
                    content = @Content(schema = @Schema(implementation = ModuleDTO.class)))
    })
    public ResponseEntity<List<ModuleDTO>> getActiveModulesByRoleName(
            @Parameter(description = "Nombre del rol", required = true)
            @PathVariable String roleName) {
        log.info("REST request para obtener módulos activos para el rol con nombre: {}", roleName);
        List<Module> modules = roleModuleUseCase.getActiveModulesByRoleName(roleName);
        return ResponseEntity.ok(moduleDTOMapper.toDtoList(modules));
    }

    @PostMapping("/active-modules/role-names")
    @Operation(summary = "Obtener módulos activos por nombres de roles", description = "Retorna una lista de módulos activos para los roles especificados por nombres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Módulos encontrados",
                    content = @Content(schema = @Schema(implementation = ModuleDTO.class)))
    })
    public ResponseEntity<List<ModuleDTO>> getActiveModulesByRoleNames(
            @Parameter(description = "Lista de nombres de roles", required = true)
            @RequestBody List<String> roleNames) {
        log.info("REST request para obtener módulos activos para los roles con nombres: {}", roleNames);
        List<Module> modules = roleModuleUseCase.getActiveModulesByRoleNames(roleNames);
        return ResponseEntity.ok(moduleDTOMapper.toDtoList(modules));
    }

    @PostMapping("/assign/{roleId}")
    @Operation(summary = "Asignar módulos a un rol", description = "Asigna múltiples módulos a un rol específico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Módulos asignados correctamente",
                    content = @Content(schema = @Schema(implementation = RoleModuleDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Rol no encontrado")
    })
    public ResponseEntity<List<RoleModuleDTO>> assignModulesToRole(
            @Parameter(description = "ID del rol", required = true)
            @PathVariable Long roleId,
            @Parameter(description = "Lista de IDs de módulos", required = true)
            @RequestBody List<Long> moduleIds) {
        log.info("REST request para asignar módulos {} al rol con ID: {}", moduleIds, roleId);
        try {
            List<RoleModule> roleModules = roleModuleUseCase.assignModulesToRole(roleId, moduleIds);
            return ResponseEntity.ok(roleModuleDTOMapper.toDtoList(roleModules));
        } catch (IllegalArgumentException e) {
            log.error("Error al asignar módulos: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/remove-all/{roleId}")
    @Operation(summary = "Eliminar todas las asignaciones de módulos para un rol", description = "Elimina todas las asignaciones de módulos para un rol específico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Asignaciones eliminadas")
    })
    public ResponseEntity<Void> removeAllModulesFromRole(
            @Parameter(description = "ID del rol", required = true)
            @PathVariable Long roleId) {
        log.info("REST request para eliminar todas las asignaciones de módulos para el rol con ID: {}", roleId);
        roleModuleUseCase.removeAllModulesFromRole(roleId);
        return ResponseEntity.noContent().build();
    }
}
