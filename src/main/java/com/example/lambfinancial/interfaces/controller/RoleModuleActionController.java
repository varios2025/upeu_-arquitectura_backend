package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.RoleModuleActionUseCase;
import com.example.lambfinancial.domain.model.RoleModuleAction;
import com.example.lambfinancial.interfaces.dto.RoleModuleActionDTO;
import com.example.lambfinancial.interfaces.mapper.RoleModuleActionDTOMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controlador REST para la gestión de asignaciones de acciones a módulos de roles.
 * Esta clase pertenece a la capa de interfaces y expone los endpoints de la API.
 */
@RestController
@RequestMapping("/api/role-module-actions")
@RequiredArgsConstructor
@Slf4j
public class RoleModuleActionController {

    private final RoleModuleActionUseCase roleModuleActionUseCase;
    private final RoleModuleActionDTOMapper roleModuleActionDTOMapper;

    /**
     * Asigna una acción a un módulo de rol.
     *
     * @param roleModuleId ID del módulo de rol
     * @param actionId ID de la acción
     * @return DTO de la asignación creada
     */
    @PostMapping("/assign")
    public ResponseEntity<RoleModuleActionDTO> assignActionToRoleModule(
            @RequestParam Long roleModuleId,
            @RequestParam Long actionId) {
        
        RoleModuleAction roleModuleAction = roleModuleActionUseCase.assignActionToRoleModule(roleModuleId, actionId);
        
        // Sincronizar todas las políticas de Casbin después de la asignación
        try {
            int policiesCount = roleModuleActionUseCase.syncAllCasbinPoliciesFromDatabase();
            log.info("Políticas de Casbin sincronizadas completamente después de asignar acción. Total: {} políticas", policiesCount);
        } catch (Exception e) {
            log.error("Error al sincronizar políticas de Casbin después de asignar acción: {}", e.getMessage(), e);
        }
        
        return new ResponseEntity<>(roleModuleActionDTOMapper.toDTO(roleModuleAction), HttpStatus.CREATED);
    }

    /**
     * Revoca una acción de un módulo de rol.
     *
     * @param roleModuleId ID del módulo de rol
     * @param actionId ID de la acción
     * @return Mensaje de confirmación
     */
    @DeleteMapping("/revoke")
    public ResponseEntity<Map<String, String>> revokeActionFromRoleModule(
            @RequestParam Long roleModuleId,
            @RequestParam Long actionId) {
        
        boolean revoked = roleModuleActionUseCase.revokeActionFromRoleModule(roleModuleId, actionId);
        
        if (revoked) {
            // Sincronizar todas las políticas de Casbin después de la revocación
            try {
                int policiesCount = roleModuleActionUseCase.syncAllCasbinPoliciesFromDatabase();
                log.info("Políticas de Casbin sincronizadas completamente después de revocar acción. Total: {} políticas", policiesCount);
            } catch (Exception e) {
                log.error("Error al sincronizar políticas de Casbin después de revocar acción: {}", e.getMessage(), e);
            }
            
            return ResponseEntity.ok(Map.of("message", "Acción revocada correctamente"));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "No se encontró la asignación para revocar"));
        }
    }

    /**
     * Obtiene todas las asignaciones de acciones a módulos de roles.
     *
     * @return Lista de DTOs de asignaciones
     */
    @GetMapping
    public ResponseEntity<List<RoleModuleActionDTO>> getAllRoleModuleActions() {
        List<RoleModuleAction> roleModuleActions = roleModuleActionUseCase.getAllRoleModuleActions();
        return ResponseEntity.ok(roleModuleActionDTOMapper.toDTOList(roleModuleActions));
    }

    /**
     * Obtiene una asignación por su ID.
     *
     * @param id ID de la asignación
     * @return DTO de la asignación
     */
    @GetMapping("/{id}")
    public ResponseEntity<RoleModuleActionDTO> getRoleModuleActionById(@PathVariable Long id) {
        Optional<RoleModuleAction> roleModuleActionOpt = roleModuleActionUseCase.getRoleModuleActionById(id);
        
        return roleModuleActionOpt
                .map(roleModuleAction -> ResponseEntity.ok(roleModuleActionDTOMapper.toDTO(roleModuleAction)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Obtiene todas las acciones asignadas a un módulo de rol.
     *
     * @param roleModuleId ID del módulo de rol
     * @return Lista de DTOs de asignaciones
     */
    @GetMapping("/by-role-module/{roleModuleId}")
    public ResponseEntity<List<RoleModuleActionDTO>> getActionsByRoleModule(@PathVariable Long roleModuleId) {
        List<RoleModuleAction> roleModuleActions = roleModuleActionUseCase.getActionsByRoleModule(roleModuleId);
        return ResponseEntity.ok(roleModuleActionDTOMapper.toDTOList(roleModuleActions));
    }

    /**
     * Verifica si un módulo de rol tiene una acción específica asignada.
     *
     * @param roleModuleId ID del módulo de rol
     * @param actionId ID de la acción
     * @return true si la acción está asignada, false en caso contrario
     */
    @GetMapping("/check")
    public ResponseEntity<Map<String, Boolean>> hasAction(
            @RequestParam Long roleModuleId,
            @RequestParam Long actionId) {
        
        boolean hasAction = roleModuleActionUseCase.hasAction(roleModuleId, actionId);
        return ResponseEntity.ok(Map.of("hasAction", hasAction));
    }
}
