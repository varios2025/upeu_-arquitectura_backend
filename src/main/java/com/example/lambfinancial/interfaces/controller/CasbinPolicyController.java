package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.RoleModuleActionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador para gestionar las políticas de Casbin.
 */
@RestController
@RequestMapping("/api/casbin")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Políticas de Casbin", description = "API para gestionar las políticas de Casbin")
public class CasbinPolicyController {

    private final RoleModuleActionUseCase roleModuleActionUseCase;

    /**
     * Recarga todas las políticas de Casbin desde la base de datos.
     * Este endpoint es útil cuando se modifican las asignaciones de permisos
     * y se necesita que Casbin refleje esos cambios inmediatamente.
     *
     * @return Respuesta con el número de políticas creadas
     */
    @PostMapping("/reload")
    @Operation(summary = "Recargar políticas", description = "Recarga todas las políticas de Casbin desde la base de datos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Políticas recargadas correctamente"),
            @ApiResponse(responseCode = "500", description = "Error al recargar las políticas")
    })
    public ResponseEntity<Map<String, Object>> reloadPolicies() {
        log.info("REST request para recargar las políticas de Casbin");
        
        try {
            int createdCount = roleModuleActionUseCase.syncAllCasbinPoliciesFromDatabase();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Políticas recargadas correctamente");
            response.put("policiesCount", createdCount);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error al recargar las políticas de Casbin: {}", e.getMessage(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error al recargar las políticas: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
}
