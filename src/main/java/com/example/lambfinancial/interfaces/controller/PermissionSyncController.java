package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.domain.service.PermissionSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador para sincronizar permisos entre la tabla role_module_action y Casbin.
 */
@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
@Slf4j
public class PermissionSyncController {

    private final PermissionSyncService permissionSyncService;

    /**
     * Sincroniza todos los permisos desde la tabla role_module_action a Casbin.
     * 
     * @return Respuesta con el número de permisos sincronizados
     */
    @PostMapping("/sync")
    public ResponseEntity<Map<String, Object>> syncPermissions() {
        log.info("🔄 Iniciando sincronización de permisos desde role_module_action a Casbin");
        int count = permissionSyncService.syncDirectlyFromRoleModuleAction();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Permisos sincronizados correctamente");
        response.put("count", count);
        
        log.info("✅ Sincronización completada. Se sincronizaron {} permisos", count);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Recarga las políticas de Casbin desde la base de datos.
     * 
     * @return Respuesta con el resultado de la operación
     */
    @PostMapping("/reload")
    public ResponseEntity<Map<String, Object>> reloadPolicies() {
        log.info("♻️ Recargando políticas de Casbin");
        permissionSyncService.reloadPolicies();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Políticas recargadas correctamente");
        
        return ResponseEntity.ok(response);
    }
}
