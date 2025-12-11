package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.ActionWithAssigned;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.ModuleAction;
import com.example.lambfinancial.domain.service.ActionService;
import com.example.lambfinancial.domain.service.ModuleActionService;
import com.example.lambfinancial.domain.service.ModuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Caso de uso para operaciones relacionadas con la asignación de acciones a módulos.
 * Orquesta las operaciones de negocio utilizando el servicio de dominio.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ModuleActionUseCase {

    private final ModuleActionService moduleActionService;
    private final ModuleService moduleService;
    private final ActionService actionService;

    /**
     * Asigna una acción a un módulo.
     * 
     * @param moduleId El ID del módulo
     * @param actionId El ID de la acción
     * @return La asignación creada
     */
    @Transactional
    public ModuleAction assignActionToModule(Long moduleId, Long actionId) {
        log.info("Caso de uso: Asignando acción {} al módulo {}", actionId, moduleId);
        
        // Obtener el módulo y la acción
        Module module = moduleService.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + moduleId));
        
        Action action = actionService.findById(actionId)
                .orElseThrow(() -> new IllegalArgumentException("Acción no encontrada con ID: " + actionId));
        
        // Verificar si ya existe la asignación
        if (moduleActionService.isActionAssignedToModule(module, action)) {
            log.info("La acción ya está asignada al módulo, no se realiza ninguna acción");
            
            // Buscar la asignación existente
            List<ModuleAction> moduleActions = moduleActionService.getModuleActionsByModuleId(moduleId);
            Optional<ModuleAction> existingModuleAction = moduleActions.stream()
                    .filter(ma -> ma.getAction().getId().equals(actionId))
                    .findFirst();
            
            return existingModuleAction.orElse(null);
        }
        
        // Crear la asignación
        ModuleAction moduleAction = new ModuleAction();
        moduleAction.setModule(module);
        moduleAction.setAction(action);
        
        return moduleActionService.assignActionToModule(moduleAction);
    }

    /**
     * Obtiene todas las acciones asignadas a un módulo.
     * 
     * @param moduleId El ID del módulo
     * @return Lista de acciones asignadas al módulo
     */
    public List<Action> getActionsByModuleId(Long moduleId) {
        log.info("Caso de uso: Obteniendo acciones asignadas al módulo con ID: {}", moduleId);
        
        // Verificar que el módulo existe
        moduleService.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + moduleId));
        
        return moduleActionService.getActionsByModuleId(moduleId);
    }

    /**
     * Obtiene todas las relaciones ModuleAction para un módulo específico.
     * 
     * @param moduleId El ID del módulo
     * @return Lista de ModuleAction para el módulo
     */
    public List<ModuleAction> getModuleActionsByModuleId(Long moduleId) {
        log.info("Caso de uso: Obteniendo relaciones ModuleAction para el módulo con ID: {}", moduleId);
        
        // Verificar que el módulo existe
        moduleService.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + moduleId));
        
        return moduleActionService.getModuleActionsByModuleId(moduleId);
    }

    /**
     * Elimina la asignación de una acción a un módulo.
     * 
     * @param moduleId El ID del módulo
     * @param actionId El ID de la acción
     * @return true si se eliminó la asignación, false si no existía
     */
    @Transactional
    public boolean removeActionFromModule(Long moduleId, Long actionId) {
        log.info("Caso de uso: Eliminando asignación de la acción {} al módulo {}", actionId, moduleId);
        
        // Verificar que el módulo y la acción existen
        moduleService.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + moduleId));
        
        actionService.findById(actionId)
                .orElseThrow(() -> new IllegalArgumentException("Acción no encontrada con ID: " + actionId));
        
        return moduleActionService.removeActionFromModule(moduleId, actionId);
    }

    /**
     * Elimina una relación ModuleAction por su ID.
     * 
     * @param id El ID de la relación a eliminar
     * @return true si se eliminó correctamente, false si no existía
     */
    @Transactional
    public boolean deleteModuleAction(Long id) {
        log.info("Caso de uso: Eliminando relación ModuleAction con ID: {}", id);
        
        Optional<ModuleAction> moduleActionOpt = moduleActionService.findById(id);
        if (moduleActionOpt.isPresent()) {
            moduleActionService.removeModuleAction(moduleActionOpt.get());
            return true;
        }
        
        return false;
    }
    
    /**
     * Actualiza las acciones asignadas a un módulo.
     * Crea nuevas asignaciones para las acciones marcadas como assigned=true que no existan.
     * Elimina las asignaciones existentes para las acciones marcadas como assigned=false.
     * 
     * @param moduleId El ID del módulo a actualizar
     * @param actions Lista de acciones con su estado de asignación
     * @return Un mapa con el resultado de la operación, incluyendo acciones creadas, eliminadas y errores
     */
    @Transactional
    public Map<String, Object> updateModuleActions(Long moduleId, List<ActionWithAssigned> actions) {
        log.info("Caso de uso: Actualizando acciones para el módulo con ID: {}", moduleId);
        
        // Verificar que el módulo existe
        moduleService.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + moduleId));
        
        // Obtener las acciones actualmente asignadas al módulo
        List<ModuleAction> currentModuleActions = moduleActionService.getModuleActionsByModuleId(moduleId);
        
        // Mapear las acciones actuales por ID para facilitar la búsqueda
        Map<Long, ModuleAction> currentModuleActionsMap = new HashMap<>();
        for (ModuleAction ma : currentModuleActions) {
            currentModuleActionsMap.put(ma.getAction().getId(), ma);
        }
        
        // Listas para almacenar los resultados de la operación
        List<Action> createdActions = new ArrayList<>();
        List<Action> removedActions = new ArrayList<>();
        List<Action> unchangedActions = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        
        // Procesar cada acción en la lista
        for (ActionWithAssigned action : actions) {
            try {
                // Verificar que la acción existe
                Action existingAction = actionService.findById(action.getId())
                        .orElseThrow(() -> new IllegalArgumentException("Acción no encontrada con ID: " + action.getId()));
                
                boolean isCurrentlyAssigned = currentModuleActionsMap.containsKey(action.getId());
                
                // Si la acción debe estar asignada pero no lo está, crearla
                if (action.getAssigned() != null && action.getAssigned() && !isCurrentlyAssigned) {
                    assignActionToModule(moduleId, action.getId());
                    createdActions.add(existingAction);
                } 
                // Si la acción no debe estar asignada pero lo está, eliminarla
                else if (action.getAssigned() != null && !action.getAssigned() && isCurrentlyAssigned) {
                    removeActionFromModule(moduleId, action.getId());
                    removedActions.add(existingAction);
                } 
                // Si el estado actual coincide con el deseado, no hacer nada
                else {
                    unchangedActions.add(existingAction);
                }
            } catch (Exception e) {
                log.error("Error al procesar la acción con ID {}: {}", action.getId(), e.getMessage());
                errors.add("Error al procesar la acción con ID " + action.getId() + ": " + e.getMessage());
            }
        }
        
        // Preparar el resultado
        Map<String, Object> result = new HashMap<>();
        result.put("moduleId", moduleId);
        result.put("createdActions", createdActions);
        result.put("removedActions", removedActions);
        result.put("unchangedActions", unchangedActions);
        result.put("errors", errors);
        
        return result;
    }
}
