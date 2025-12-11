package com.example.lambfinancial.infrastructure.seeder;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.service.ActionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Seeder para inicializar las acciones básicas del sistema.
 * Se ejecuta automáticamente al iniciar la aplicación.
 */
@Component
@Order(2) // Se ejecuta después del RoleSeeder (orden 1)
@RequiredArgsConstructor
@Slf4j
public class ActionSeeder implements CommandLineRunner {

    private final ActionService actionService;
    
    // Definición de acciones básicas
    private final List<Action> defaultActions = Arrays.asList(
        createAction("write", "Crear nuevos registros"),
        createAction("read", "Leer o visualizar registros"),
        createAction("update", "Actualizar registros existentes"),
        createAction("delete", "Eliminar registros"),
        createAction("view", "Exportar datos"),
        createAction("download", "Descargar datos"),
        createAction("upload", "Subir operaciones"),
        createAction("execute", "Ejecutar operaciones"),
        createAction("approve", "Aprobar operaciones"),
        createAction("reject", "Rechazar operaciones"),
        createAction("manage", "Gestionar permisos o recursos"),
        createAction("access", "Acceso a módulos")
    );
    
    @Override
    public void run(String... args) {
        log.info("Inicializando seeder de acciones...");
        
        // Crear cada acción si no existe
        for (Action action : defaultActions) {
            Optional<Action> existingAction = actionService.findByName(action.getName());
            
            if (existingAction.isEmpty()) {
                Action savedAction = actionService.save(action);
                log.info("Acción creada: {} (ID: {})", savedAction.getName(), savedAction.getId());
            } else {
                log.info("Acción ya existe: {}", action.getName());
            }
        }
        
        log.info("Seeder de acciones completado.");
    }
    
    /**
     * Método auxiliar para crear una acción con nombre y descripción.
     */
    private Action createAction(String name, String description) {
        Action action = new Action();
        action.setName(name);
        action.setDescription(description);
        return action;
    }
}
