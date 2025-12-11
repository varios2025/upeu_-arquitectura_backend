package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.CasbinRuleUseCase;
import com.example.lambfinancial.application.usecase.RoleModuleActionUseCase;
import com.example.lambfinancial.infrastructure.config.CasbinConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.casbin.jcasbin.main.Enforcer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador para gestionar operaciones relacionadas con las políticas de Casbin.
 */
@RestController
@RequestMapping("/api/casbin")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Casbin", description = "API para gestionar las políticas de autorización de Casbin")
public class CasbinController {

    private final CasbinRuleUseCase casbinRuleUseCase;
    private final RoleModuleActionUseCase roleModuleActionUseCase;
    private final CasbinConfig casbinConfig;
    private final Enforcer enforcer;

    /**
     * Limpia las políticas duplicadas en Casbin
     * 
     * @return Información sobre las políticas eliminadas
     */
    @Operation(summary = "Limpiar políticas duplicadas", description = "Elimina las políticas duplicadas en Casbin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Políticas duplicadas eliminadas correctamente"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/clean-duplicates")
    public ResponseEntity<Map<String, Object>> cleanDuplicatePolicies() {
        try {
            // Eliminar políticas duplicadas
            int removedCount = casbinRuleUseCase.removeDuplicatePolicies();
            
            // Recargar las políticas
            casbinConfig.reloadPolicy(enforcer);
            
            // Preparar la respuesta
            Map<String, Object> response = new HashMap<>();
            response.put("removed_count", removedCount);
            response.put("current_policies", enforcer.getPolicy());
            response.put("total_policies", enforcer.getPolicy().size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error al limpiar políticas duplicadas: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al limpiar políticas duplicadas: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * Elimina todas las políticas asociadas a un módulo específico
     * 
     * @param moduleCode Código del módulo
     * @return Información sobre las políticas eliminadas
     */
    @Operation(summary = "Eliminar políticas de un módulo", description = "Elimina todas las políticas asociadas a un módulo específico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Políticas del módulo eliminadas correctamente"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/modules/{moduleCode}/policies")
    public ResponseEntity<Map<String, Object>> deleteModulePolicies(@PathVariable String moduleCode) {
        try {
            // Eliminar todas las políticas del módulo
            int removedCount = casbinRuleUseCase.deleteAllModulePolicies(moduleCode);
            
            // Recargar las políticas
            casbinConfig.reloadPolicy(enforcer);
            
            // Preparar la respuesta
            Map<String, Object> response = new HashMap<>();
            response.put("module_code", moduleCode);
            response.put("removed_count", removedCount);
            response.put("current_policies", enforcer.getPolicy());
            response.put("total_policies", enforcer.getPolicy().size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error al eliminar políticas del módulo {}: {}", moduleCode, e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al eliminar políticas del módulo " + moduleCode + ": " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * Sincroniza todas las políticas de Casbin desde la tabla role_module_action
     * 
     * @return Información sobre las políticas sincronizadas
     */
    @Operation(summary = "Sincronizar políticas desde la base de datos", 
              description = "Elimina todas las políticas existentes en Casbin y las recrea basadas en las asignaciones actuales en la tabla role_module_action")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Políticas sincronizadas correctamente"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/sync-from-database")
    public ResponseEntity<Map<String, Object>> syncPoliciesFromDatabase() {
        try {
            // Sincronizar todas las políticas desde la base de datos
            int createdCount = roleModuleActionUseCase.syncAllCasbinPoliciesFromDatabase();
            
            // Preparar la respuesta
            Map<String, Object> response = new HashMap<>();
            response.put("created_count", createdCount);
            response.put("current_policies", enforcer.getPolicy());
            response.put("total_policies", enforcer.getPolicy().size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error al sincronizar políticas desde la base de datos: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al sincronizar políticas desde la base de datos: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}
