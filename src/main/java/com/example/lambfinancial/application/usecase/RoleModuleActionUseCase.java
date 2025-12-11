package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.CasbinRule;
import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.model.RoleModuleAction;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.service.ActionService;
import com.example.lambfinancial.domain.service.CasbinRuleService;
import com.example.lambfinancial.domain.service.RoleModuleActionService;
import com.example.lambfinancial.domain.service.RoleModuleService;
import com.example.lambfinancial.infrastructure.config.CasbinConfig;
import com.example.lambfinancial.interfaces.dto.ModuleRoleActionUpdateDTO;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.casbin.jcasbin.main.Enforcer;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Caso de uso para coordinar operaciones relacionadas con asignaciones de acciones a rol-módulos.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RoleModuleActionUseCase {

    private final RoleModuleActionService roleModuleActionService;
    private final RoleModuleService roleModuleService;
    private final ActionService actionService;
    private final CasbinRuleService casbinRuleService;
    private final CasbinRuleUseCase casbinRuleUseCase;
    private final Enforcer enforcer;
    private final CasbinConfig casbinConfig;

    /**
     * Asigna una acción a un rol-módulo.
     * 
     * @param roleModuleId El ID del rol-módulo
     * @param actionId El ID de la acción
     * @return La asignación creada
     */
    @Transactional
    public RoleModuleAction assignActionToRoleModule(Long roleModuleId, Long actionId) {
        log.info("Caso de uso: Asignando acción {} al rol-módulo {}", actionId, roleModuleId);
        
        // Obtener el rol-módulo y la acción
        RoleModule roleModule = roleModuleService.getRoleModuleById(roleModuleId)
                .orElseThrow(() -> new IllegalArgumentException("Rol-módulo no encontrado con ID: " + roleModuleId));
        
        Action action = actionService.findById(actionId)
                .orElseThrow(() -> new IllegalArgumentException("Acción no encontrada con ID: " + actionId));
        
        // Crear la asignación
        RoleModuleAction roleModuleAction = new RoleModuleAction();
        roleModuleAction.setRoleModule(roleModule);
        roleModuleAction.setAction(action);
        
        RoleModuleAction saved = roleModuleActionService.assignActionToRoleModule(roleModuleAction);
        
        // Actualizar Casbin con la nueva política
        updateCasbinPolicy(roleModule, action, true);
        
        // Recargar las políticas de Casbin después de realizar cambios
        try {
            casbinConfig.reloadPolicy(enforcer);
            log.info("Políticas de Casbin recargadas después de asignar acción {} al rol-módulo {}", actionId, roleModuleId);
        } catch (Exception e) {
            log.error("Error al recargar políticas de Casbin: {}", e.getMessage(), e);
        }
        
        return saved;
    }

    /**
     * Obtiene todas las asignaciones de acciones a rol-módulos.
     * 
     * @return Lista de todas las asignaciones
     */
    public List<RoleModuleAction> getAllRoleModuleActions() {
        log.info("Caso de uso: Obteniendo todas las asignaciones de acciones a rol-módulos");
        return roleModuleActionService.getAllRoleModuleActions();
    }

    /**
     * Obtiene una asignación por su ID.
     * 
     * @param id El ID de la asignación
     * @return La asignación si existe
     */
    public Optional<RoleModuleAction> getRoleModuleActionById(Long id) {
        log.info("Caso de uso: Buscando asignación con ID: {}", id);
        return roleModuleActionService.getRoleModuleActionById(id);
    }

    /**
     * Obtiene todas las acciones asignadas a un rol-módulo específico.
     * 
     * @param roleModuleId El ID del rol-módulo
     * @return Lista de acciones asignadas
     */
    public List<Action> getActionsByRoleModuleId(Long roleModuleId) {
        log.info("Caso de uso: Obteniendo acciones asignadas al rol-módulo con ID: {}", roleModuleId);
        
        // Obtener el rol-módulo
        RoleModule roleModule = roleModuleService.getRoleModuleById(roleModuleId)
                .orElseThrow(() -> new IllegalArgumentException("Rol-módulo no encontrado con ID: " + roleModuleId));
        
        // Obtener las asignaciones y extraer las acciones
        return roleModuleActionService.getActionsByRoleModule(roleModule).stream()
                .map(RoleModuleAction::getAction)
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene todas las relaciones RoleModuleAction para un rol-módulo específico.
     * Este método permite acceder tanto a las acciones como a los IDs de las relaciones.
     * 
     * @param roleModuleId El ID del rol-módulo
     * @return Lista de relaciones RoleModuleAction
     */
    public List<RoleModuleAction> getRoleModuleActionsByRoleModuleId(Long roleModuleId) {
        log.info("Caso de uso: Obteniendo relaciones RoleModuleAction para el rol-módulo con ID: {}", roleModuleId);
        
        // Obtener el rol-módulo
        RoleModule roleModule = roleModuleService.getRoleModuleById(roleModuleId)
                .orElseThrow(() -> new IllegalArgumentException("Rol-módulo no encontrado con ID: " + roleModuleId));
        
        // Obtener las asignaciones completas
        return roleModuleActionService.getActionsByRoleModule(roleModule);
    }

    /**
     * Verifica si una acción está asignada a un rol-módulo específico.
     * 
     * @param roleModuleId El ID del rol-módulo
     * @param actionId El ID de la acción
     * @return true si la acción está asignada, false en caso contrario
     */
    public boolean isActionAssignedToRoleModule(Long roleModuleId, Long actionId) {
        log.info("Caso de uso: Verificando si la acción {} está asignada al rol-módulo {}", 
                actionId, roleModuleId);
        
        // Obtener el rol-módulo y la acción
        Optional<RoleModule> roleModuleOpt = roleModuleService.getRoleModuleById(roleModuleId);
        Optional<Action> actionOpt = actionService.findById(actionId);
        
        if (roleModuleOpt.isEmpty() || actionOpt.isEmpty()) {
            return false;
        }
        
        return roleModuleActionService.isActionAssignedToRoleModule(roleModuleOpt.get(), actionOpt.get());
    }

    /**
     * Elimina una asignación de acción a rol-módulo.
     * 
     * @param roleModuleId El ID del rol-módulo
     * @param actionId El ID de la acción
     * @return true si se eliminó la asignación, false si no existía
     */
    /**
     * Elimina una asignación de rol-módulo-acción por su ID.
     * 
     * @param id El ID de la asignación a eliminar
     * @return true si se eliminó correctamente, false si no existía
     */
    @Transactional
    public boolean deleteRoleModuleAction(Long id) {
        log.info("Caso de uso: Eliminando asignación de rol-módulo-acción con ID: {}", id);
        
        // Buscar la asignación por ID
        Optional<RoleModuleAction> roleModuleActionOpt = roleModuleActionService.getRoleModuleActionById(id);
        
        if (roleModuleActionOpt.isPresent()) {
            RoleModuleAction roleModuleAction = roleModuleActionOpt.get();
            RoleModule roleModule = roleModuleAction.getRoleModule();
            Action action = roleModuleAction.getAction();
            
            // Eliminar la asignación
            roleModuleActionService.removeRoleModuleAction(roleModuleAction);
            
            // Actualizar Casbin eliminando la política
            updateCasbinPolicy(roleModule, action, false);
            
            // Recargar las políticas de Casbin después de realizar cambios
            try {
                casbinConfig.reloadPolicy(enforcer);
                log.info("Políticas de Casbin recargadas después de eliminar asignación con ID {}", id);
            } catch (Exception e) {
                log.error("Error al recargar políticas de Casbin: {}", e.getMessage(), e);
            }
            
            return true;
        } else {
            log.warn("No se encontró asignación con ID {}", id);
            return false;
        }
    }

    public boolean removeActionFromRoleModule(Long roleModuleId, Long actionId) {
        log.info("Caso de uso: Eliminando acción {} del rol-módulo {}", actionId, roleModuleId);
        
        // Obtener el rol-módulo y la acción
        RoleModule roleModule = roleModuleService.getRoleModuleById(roleModuleId)
                .orElseThrow(() -> new IllegalArgumentException("Rol-módulo no encontrado con ID: " + roleModuleId));
        
        Action action = actionService.findById(actionId)
                .orElseThrow(() -> new IllegalArgumentException("Acción no encontrada con ID: " + actionId));
        
        // Buscar la asignación existente
        Optional<RoleModuleAction> existingAssignment = findRoleModuleActionByRoleModuleAndAction(roleModule, action);
        
        if (existingAssignment.isPresent()) {
            // Eliminar la asignación
            roleModuleActionService.removeRoleModuleAction(existingAssignment.get());
            
            // Actualizar Casbin eliminando la política
            updateCasbinPolicy(roleModule, action, false);
            
            // Recargar las políticas de Casbin después de realizar cambios
            try {
                casbinConfig.reloadPolicy(enforcer);
                log.info("Políticas de Casbin recargadas después de eliminar acción {} del rol-módulo {}", actionId, roleModuleId);
            } catch (Exception e) {
                log.error("Error al recargar políticas de Casbin: {}", e.getMessage(), e);
            }
            
            return true;
        } else {
            log.warn("No se encontró asignación para eliminar: rol-módulo {} y acción {}", roleModuleId, actionId);
            return false;
        }
    }
    
    /**
     * Actualiza las acciones asignadas a un rol-módulo basado en un DTO de actualización.
     * Este método inteligente puede:
     * 1. Crear nuevas asignaciones si la acción debe estar asignada y no existe moduleRoleActionId
     * 2. Mantener asignaciones existentes si la acción debe estar asignada y existe moduleRoleActionId
     * 3. Eliminar asignaciones existentes si la acción no debe estar asignada
     * 
     * @param updateDTO DTO con la información de actualización
     * @return Un resumen de las operaciones realizadas
     */
    @Transactional
    public ActionUpdateSummary updateRoleModuleActions(ModuleRoleActionUpdateDTO updateDTO) {
        log.info("Caso de uso: Actualizando acciones para el rol-módulo con ID: {}", updateDTO.getRoleModuleId());
        
        // Obtener el rol-módulo
        RoleModule roleModule = roleModuleService.getRoleModuleById(updateDTO.getRoleModuleId())
                .orElseThrow(() -> new IllegalArgumentException("Rol-módulo no encontrado con ID: " + updateDTO.getRoleModuleId()));
        
        // Crear el resumen de operaciones
        ActionUpdateSummary summary = new ActionUpdateSummary();
        
        // Lista para almacenar las acciones que deben estar asignadas
        List<String> actionsToAssign = new ArrayList<>();
        
        // Procesar cada acción en el DTO
        for (ModuleRoleActionUpdateDTO.ActionAssignmentDTO actionAssignment : updateDTO.getActions()) {
            try {
                // Obtener la acción
                Action action = actionService.findById(actionAssignment.getActionId())
                        .orElseThrow(() -> new IllegalArgumentException("Acción no encontrada con ID: " + actionAssignment.getActionId()));
                
                // Buscar si ya existe una asignación
                Optional<RoleModuleAction> existingAssignment;
                
                // Si se proporciona un ID de asignación, buscar por ese ID
                if (actionAssignment.getModuleRoleActionId() != null) {
                    existingAssignment = roleModuleActionService.getRoleModuleActionById(actionAssignment.getModuleRoleActionId());
                    
                    // Verificar que la asignación corresponda al rol-módulo y acción correctos
                    if (existingAssignment.isPresent()) {
                        RoleModuleAction rma = existingAssignment.get();
                        if (!rma.getRoleModule().getId().equals(roleModule.getId()) || 
                            !rma.getAction().getId().equals(action.getId())) {
                            throw new IllegalArgumentException("La asignación con ID " + actionAssignment.getModuleRoleActionId() + 
                                    " no corresponde al rol-módulo " + roleModule.getId() + " y acción " + action.getId());
                        }
                    }
                } else {
                    // Si no se proporciona ID, buscar por rol-módulo y acción
                    existingAssignment = findRoleModuleActionByRoleModuleAndAction(roleModule, action);
                }
                
                // Caso 1: La acción debe estar asignada
                if (actionAssignment.isAssigned()) {
                    if (existingAssignment.isPresent()) {
                        // Ya está asignada, no hacer nada
                        summary.getUnchanged().add(actionAssignment.getActionId());
                    } else {
                        // No está asignada, crear la asignación
                        RoleModuleAction newAssignment = new RoleModuleAction();
                        newAssignment.setRoleModule(roleModule);
                        newAssignment.setAction(action);
                        roleModuleActionService.assignActionToRoleModule(newAssignment);
                        summary.getCreated().add(actionAssignment.getActionId());
                    }
                    
                    // Agregar a la lista de acciones que deben estar asignadas
                    actionsToAssign.add(action.getName());
                }
                // Caso 2: La acción no debe estar asignada
                else {
                    if (existingAssignment.isPresent()) {
                        // Está asignada, eliminar la asignación
                        roleModuleActionService.removeRoleModuleAction(existingAssignment.get());
                        summary.getRemoved().add(actionAssignment.getActionId());
                    } else {
                        // No está asignada, no hacer nada
                        summary.getUnchanged().add(actionAssignment.getActionId());
                    }
                }
            } catch (Exception e) {
                // Registrar el error
                log.error("Error al procesar la acción con ID {}: {}", actionAssignment.getActionId(), e.getMessage());
                summary.getErrors().put(actionAssignment.getActionId(), e.getMessage());
            }
        }
        
        // Sincronizar completamente las políticas de Casbin
        try {
            // Obtener el rol y módulo
            String role = roleModule.getRole().getName();
            String module = roleModule.getModule().getCode(); // Module sí tiene getCode()
            
            // Sincronizar las políticas (eliminar todas las existentes y crear las nuevas)
            casbinRuleUseCase.syncPolicies(role, module, actionsToAssign);
            
            // Recargar las políticas
            casbinConfig.reloadPolicy(enforcer);
            
            log.info("Políticas de Casbin sincronizadas completamente para rol={}, módulo={}, acciones={}", 
                    role, module, actionsToAssign);
            
            log.info("Políticas de Casbin recargadas después de actualizar acciones para el rol-módulo {}", updateDTO.getRoleModuleId());
        } catch (Exception e) {
            log.error("Error al sincronizar políticas de Casbin: {}", e.getMessage(), e);
        }
        
        return summary;
    }
    
    /**
     * Clase interna para representar un resumen de las operaciones realizadas durante la actualización.
     */
    @Data
    public static class ActionUpdateSummary {
        private List<Long> created = new ArrayList<>();
        private List<Long> removed = new ArrayList<>();
        private List<Long> unchanged = new ArrayList<>();
        private Map<Long, String> errors = new HashMap<>();
    }

    /**
     * Sincroniza todas las políticas de Casbin desde la tabla role_module_action.
     * Este método elimina todas las políticas existentes en Casbin y las recrea
     * basadas en las asignaciones actuales en la tabla role_module_action.
     * Utiliza procesamiento por lotes para mejorar el rendimiento con grandes volúmenes de datos.
     * 
     * @return Número de políticas creadas
     */
    @Transactional
    public int syncAllCasbinPoliciesFromDatabase() {
        log.info("🔄 Caso de uso: Sincronizando todas las políticas de Casbin desde la base de datos");
        final int BATCH_SIZE = 500; // Tamaño del lote para procesamiento
        long startTime = System.currentTimeMillis();
        
        try {
            // IMPORTANTE: Primero limpiar completamente el enforcer en memoria
            // Esto garantiza que todas las políticas se eliminen antes de recargar
            log.info("🗑️ Limpiando todas las políticas del enforcer de Casbin");
            enforcer.clearPolicy();
            
            // 1. Eliminar todas las políticas existentes en la base de datos (usando eliminación por lotes)
            List<CasbinRule> allRules = casbinRuleService.findAll();
            int totalRules = allRules.size();
            log.info("🗑️ Eliminando {} políticas existentes en la base de datos", totalRules);
            
            // Eliminar en lotes para mejorar el rendimiento
            List<Long> ruleIdsToDelete = new ArrayList<>();
            for (int i = 0; i < totalRules; i++) {
                ruleIdsToDelete.add(allRules.get(i).getId());
                
                // Cuando alcanzamos el tamaño del lote o es el último elemento, procesamos el lote
                if (ruleIdsToDelete.size() >= BATCH_SIZE || i == totalRules - 1) {
                    // Eliminar en lote de la base de datos
                    for (Long id : ruleIdsToDelete) {
                        casbinRuleService.deleteById(id);
                    }
                    log.info("Lote de {} políticas eliminadas de la base de datos", ruleIdsToDelete.size());
                    ruleIdsToDelete.clear();
                }
            }
            
            // 2. Obtener todas las asignaciones role_module_action de la base de datos
            List<RoleModuleAction> allAssignments = roleModuleActionService.getAllRoleModuleActions();
            int totalAssignments = allAssignments.size();
            log.info("Se encontraron {} asignaciones en la tabla role_module_action", totalAssignments);
            
            // 3. Crear nuevas políticas en Casbin basadas en las asignaciones (usando inserción por lotes)
            int createdCount = 0;
            List<CasbinRule> ruleBatch = new ArrayList<>(BATCH_SIZE);
            
            for (int i = 0; i < totalAssignments; i++) {
                try {
                    RoleModuleAction assignment = allAssignments.get(i);
                    RoleModule roleModule = assignment.getRoleModule();
                    Action action = assignment.getAction();
                    
                    // Obtener el rol y el módulo
                    String role = roleModule.getRole().getName();
                    String module = roleModule.getModule().getCode();
                    String actionName = action.getName();
                    
                    // Crear la política en Casbin
                    CasbinRule newRule = new CasbinRule();
                    newRule.setPtype("p");
                    newRule.setV0(role);      // Subject (rol)
                    newRule.setV1(module);    // Resource (módulo)
                    newRule.setV2(actionName); // Action (acción)
                    
                    ruleBatch.add(newRule);
                    createdCount++;
                    
                    // Cuando alcanzamos el tamaño del lote o es el último elemento, procesamos el lote
                    if (ruleBatch.size() >= BATCH_SIZE || i == totalAssignments - 1) {
                        // Guardar el lote completo
                        for (CasbinRule rule : ruleBatch) {
                            casbinRuleService.save(rule);
                        }
                        
                        log.info("Lote de {} políticas creadas (progreso: {}/{})", 
                                ruleBatch.size(), createdCount, totalAssignments);
                        ruleBatch.clear();
                    }
                } catch (Exception e) {
                    log.error("Error al procesar la asignación con ID {}: {}", 
                            allAssignments.get(i).getId(), e.getMessage());
                }
            }
            
            // 4. Recargar las políticas de Casbin
            casbinConfig.reloadPolicy(enforcer);
            
            long elapsedTime = System.currentTimeMillis() - startTime;
            log.info("Sincronización completada: {} políticas creadas en Casbin (tiempo: {} ms)", 
                    createdCount, elapsedTime);
            return createdCount;
        } catch (Exception e) {
            log.error("Error al sincronizar políticas de Casbin desde la base de datos: {}", e.getMessage(), e);
            throw new RuntimeException("Error al sincronizar políticas de Casbin", e);
        }
    }
    
    /**
     * Elimina todas las asignaciones para un rol-módulo específico.
     * 
     * @param roleModuleId El ID del rol-módulo
     */
    @Transactional
    public void removeAllActionsFromRoleModule(Long roleModuleId) {
        log.info("Caso de uso: Eliminando todas las acciones asignadas al rol-módulo con ID: {}", roleModuleId);
        
        // Obtener el rol-módulo
        RoleModule roleModule = roleModuleService.getRoleModuleById(roleModuleId)
                .orElseThrow(() -> new IllegalArgumentException("Rol-módulo no encontrado con ID: " + roleModuleId));
        
        // Obtener todas las acciones asignadas al rol-módulo antes de eliminarlas
        List<Action> actions = getActionsByRoleModuleId(roleModuleId);
        
        // Eliminar todas las asignaciones
        roleModuleActionService.removeAllActionsFromRoleModule(roleModule);
        
        // Actualizar Casbin eliminando todas las políticas relacionadas
        for (Action action : actions) {
            updateCasbinPolicy(roleModule, action, false);
        }
        
        // Recargar las políticas de Casbin después de realizar cambios
        try {
            casbinConfig.reloadPolicy(enforcer);
            log.info("Políticas de Casbin recargadas después de eliminar todas las acciones para el rol-módulo {}", roleModuleId);
        } catch (Exception e) {
            log.error("Error al recargar políticas de Casbin: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Obtiene todas las acciones asignadas a un rol-módulo específico.
     * Este método es un alias para getActionsByRoleModuleId para facilitar su uso en el controlador.
     * 
     * @param roleModuleId El ID del rol-módulo
     * @return Lista de asignaciones de acciones a rol-módulos
     */
    public List<RoleModuleAction> getActionsByRoleModule(Long roleModuleId) {
        log.info("Caso de uso: Obteniendo asignaciones para el rol-módulo con ID: {}", roleModuleId);
        
        // Obtener el rol-módulo
        RoleModule roleModule = roleModuleService.getRoleModuleById(roleModuleId)
                .orElseThrow(() -> new IllegalArgumentException("Rol-módulo no encontrado con ID: " + roleModuleId));
        
        return roleModuleActionService.getActionsByRoleModule(roleModule);
    }
    
    /**
     * Verifica si una acción está asignada a un rol-módulo específico.
     * Este método es un alias para isActionAssignedToRoleModule con un nombre más simple.
     * 
     * @param roleModuleId El ID del rol-módulo
     * @param actionId El ID de la acción
     * @return true si la acción está asignada, false en caso contrario
     */
    public boolean hasAction(Long roleModuleId, Long actionId) {
        return isActionAssignedToRoleModule(roleModuleId, actionId);
    }
    
    /**
     * Revoca una acción de un rol-módulo.
     * Este método es un alias para removeActionFromRoleModule con un nombre más descriptivo.
     * 
     * @param roleModuleId El ID del rol-módulo
     * @param actionId El ID de la acción
     * @return true si se revocó la acción, false si no existía
     */
    @Transactional
    public boolean revokeActionFromRoleModule(Long roleModuleId, Long actionId) {
        return removeActionFromRoleModule(roleModuleId, actionId);
    }
    
    /**
     * Actualiza las políticas de Casbin basadas en las asignaciones de acciones a roles y módulos.
     * 
     * @param roleModule El rol-módulo afectado
     * @param action La acción afectada
     * @param isAdd true si se está añadiendo una política, false si se está eliminando
     */
    private void updateCasbinPolicy(RoleModule roleModule, Action action, boolean isAdd) {
        try {
            // Obtener el rol y el módulo
            Role role = roleModule.getRole();
            Module module = roleModule.getModule();
            
            // Formato para Casbin: 
            // - subject: el rol del usuario (role.getName())
            // - object: el identificador del módulo (module.getCode(), module.getPath() o module.getId())
            // - action: la acción (action.getName())
            String subject = role.getName();
            
            // Usar el code como identificador del módulo si está disponible, de lo contrario usar el path o el ID
            String moduleIdentifier;
            if (module.getCode() != null && !module.getCode().isEmpty()) {
                moduleIdentifier = module.getCode();
            } else if (module.getPath() != null && !module.getPath().isEmpty()) {
                moduleIdentifier = module.getPath();
            } else {
                moduleIdentifier = "module_" + module.getId();
            }
            String object = moduleIdentifier;
            
            String act = action.getName();
            
            // Imprimir las políticas actuales antes de la actualización
            List<List<String>> currentPolicies = enforcer.getPolicy();
            log.info("Políticas actuales antes de la actualización: {}", currentPolicies);
            
            log.info("Actualizando política Casbin: {} {} {}, operación: {}", 
                    subject, object, act, isAdd ? "añadir" : "eliminar");
            
            if (isAdd) {
                // Verificar si la política ya existe antes de añadirla
                boolean exists = enforcer.hasPolicy(subject, object, act);
                if (exists) {
                    log.info("La política ya existe, no es necesario añadirla: {} {} {}", subject, object, act);
                } else {
                    casbinRuleUseCase.addPolicy(subject, object, act);
                }
            } else {
                casbinRuleUseCase.removePolicy(subject, object, act);
            }
            
            // Imprimir las políticas actuales después de la actualización
            currentPolicies = enforcer.getPolicy();
            log.info("Políticas actuales después de la actualización: {}", currentPolicies);
            
        } catch (Exception e) {
            log.error("Error al actualizar política Casbin: {}", e.getMessage(), e);
            // No lanzamos la excepción para no interrumpir la operación principal
        }
    }
    
    /**
     * Busca una asignación de rol-módulo-acción por rol-módulo y acción.
     * Este método es necesario porque no existe un método directo en el servicio.
     * 
     * @param roleModule El rol-módulo
     * @param action La acción
     * @return La asignación si existe
     */
    private Optional<RoleModuleAction> findRoleModuleActionByRoleModuleAndAction(RoleModule roleModule, Action action) {
        // Obtener todas las asignaciones para el rol-módulo
        List<RoleModuleAction> assignments = roleModuleActionService.getActionsByRoleModule(roleModule);
        
        // Filtrar por acción
        return assignments.stream()
                .filter(rma -> rma.getAction().getId().equals(action.getId()))
                .findFirst();
    }
}
