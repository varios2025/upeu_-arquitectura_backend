package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.ModuleUseCase;
import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.infrastructure.security.CasbinAuthorize;
import com.example.lambfinancial.interfaces.dto.ModuleWithActionsDTO;
import com.example.lambfinancial.interfaces.mapper.ModuleExtendedDTOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para la gestión de módulos con sus acciones.
 * Proporciona endpoints para obtener información detallada de módulos junto
 * con las acciones disponibles para cada uno.
 */
@RestController
@RequestMapping("/api/modules-with-actions")
@Tag(name = "Módulos con Acciones", description = "API para consultar módulos junto con sus acciones disponibles")
@SecurityRequirement(name = "bearerAuth")
@Slf4j
public class ModuleActionController {

    private final ModuleUseCase moduleUseCase;
    private final ModuleExtendedDTOMapper moduleExtendedDTOMapper;
    
    public ModuleActionController(ModuleUseCase moduleUseCase, ModuleExtendedDTOMapper moduleExtendedDTOMapper) {
        this.moduleUseCase = moduleUseCase;
        this.moduleExtendedDTOMapper = moduleExtendedDTOMapper;
        log.info("Inicializando ModuleActionController...");
    }

    @Operation(summary = "Obtener todos los módulos con sus acciones disponibles", description = "Retorna una lista de todos los módulos con sus acciones disponibles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de módulos con acciones obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping
    //@CasbinAuthorize(resource = "module", action = "read")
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
    
    @Operation(summary = "Obtener todos los módulos con sus acciones disponibles (paginado)", 
            description = "Retorna una lista paginada de módulos con sus acciones disponibles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista paginada de módulos con acciones obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/paginated")
    //@CasbinAuthorize(resource = "module", action = "read")
    public ResponseEntity<Map<String, Object>> getAllModulesWithActionsPaginated(
            @Parameter(description = "Número de página (empieza en 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de la página", example = "10")
            @RequestParam(defaultValue = "10") int size) {
        
        Map<String, Object> result = moduleUseCase.getAllModulesWithActions();
        
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        
        @SuppressWarnings("unchecked")
        List<Module> allModules = (List<Module>) result.get("modules");
        
        @SuppressWarnings("unchecked")
        Map<Long, List<Action>> moduleActionsMap = (Map<Long, List<Action>>) result.get("moduleActionsMap");
        
        // Implementación manual de paginación
        int totalElements = allModules.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, totalElements);
        
        // Validar página válida
        if (fromIndex >= totalElements) {
            // Si la página está fuera de rango, devolver página vacía
            Map<String, Object> response = new HashMap<>();
            response.put("content", new ArrayList<>());
            response.put("currentPage", page);
            response.put("totalItems", totalElements);
            response.put("totalPages", totalPages);
            return ResponseEntity.ok(response);
        }
        
        List<Module> paginatedModules = allModules.subList(fromIndex, toIndex);
        List<ModuleWithActionsDTO> dtoList = moduleExtendedDTOMapper.toModuleWithActionsDTOList(paginatedModules, moduleActionsMap);
        
        Map<String, Object> response = new HashMap<>();
        response.put("content", dtoList);
        response.put("currentPage", page);
        response.put("totalItems", totalElements);
        response.put("totalPages", totalPages);
        
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "Obtener un módulo con sus acciones disponibles", description = "Retorna un módulo específico con sus acciones disponibles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Módulo con acciones encontrado"),
            @ApiResponse(responseCode = "404", description = "Módulo no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/{id}")
    //@CasbinAuthorize(resource = "module", action = "read")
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
    
    @Operation(summary = "Buscar módulos con sus acciones por nombre o código", 
            description = "Retorna una lista de módulos que coinciden con el criterio de búsqueda junto con sus acciones")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Búsqueda realizada correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/search")
    //@CasbinAuthorize(resource = "module", action = "read")
    public ResponseEntity<List<ModuleWithActionsDTO>> searchModulesWithActions(
            @Parameter(description = "Término de búsqueda (nombre o código)", required = true)
            @RequestParam String query) {
        
        // Obtener módulos filtrados y sus acciones utilizando el método especializado
        Map<String, Object> result = moduleUseCase.getFilteredModulesWithActions(query);
        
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
}
