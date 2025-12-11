package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.interfaces.dto.ActionDTO;
import com.example.lambfinancial.domain.model.CasbinRule;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.domain.model.UserModule;
import com.example.lambfinancial.domain.model.UserModuleAction;
import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.service.ActionService;
import com.example.lambfinancial.domain.service.CasbinRuleService;
import com.example.lambfinancial.domain.service.ModuleService;
import com.example.lambfinancial.domain.service.RoleService;
import com.example.lambfinancial.domain.service.UserModuleActionService;
import com.example.lambfinancial.domain.service.UserModuleService;
import com.example.lambfinancial.infrastructure.config.CasbinConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.casbin.jcasbin.main.Enforcer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Caso de uso para gestionar las asignaciones de acciones a usuarios específicos.
 * Este caso de uso proporciona funcionalidades de alto nivel para gestionar los permisos
 * específicos por usuario, incluyendo la sincronización con Casbin.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserModuleActionUseCase {

    private final UserModuleActionService userModuleActionService;
    private final ModuleService moduleService;
    private final ActionService actionService;
    private final RoleService roleService;
    private final CasbinRuleService casbinRuleService;
    private final UserModuleService userModuleService;
    private final CasbinConfig casbinConfig;
    private final Enforcer enforcer;

    /**
     * Asigna una acción a un usuario específico en un módulo.
     * 
     * @param userId ID del usuario
     * @param moduleId ID del módulo
     * @param actionId ID de la acción
     * @param roleId ID del rol de referencia (opcional)
     * @return La asignación creada
     */
    @Transactional
    public UserModuleAction assignActionToUser(String userId, Long moduleId, Long actionId, Long roleId) {
        log.info("Caso de uso: Asignando acción {} al usuario {} en el módulo {}", actionId, userId, moduleId);
        
        // Obtener el módulo
        Module module = moduleService.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + moduleId));
        
        // Obtener la acción
        Action action = actionService.findById(actionId)
                .orElseThrow(() -> new IllegalArgumentException("Acción no encontrada con ID: " + actionId));
        
        // Buscar el UserModule correspondiente o crearlo si no existe
        Optional<UserModule> userModuleOpt = userModuleService.getUserModuleByUserIdAndModuleId(userId, moduleId);
        UserModule userModule;
        
        if (userModuleOpt.isPresent()) {
            userModule = userModuleOpt.get();
        } else {
            // Si no existe la relación usuario-módulo, la creamos
            userModule = new UserModule();
            userModule.setUserId(userId);
            userModule.setModule(module);
            userModule = userModuleService.saveUserModule(userModule);
        }
        
        // Verificar si ya existe la asignación
        Optional<UserModuleAction> existingAssignment = userModuleActionService.findByUserIdAndModuleAndAction(userId, module, action);
        if (existingAssignment.isPresent()) {
            log.info("La acción {} ya está asignada al usuario {} en el módulo {}", action.getName(), userId, module.getName());
            return existingAssignment.get();
        }
        
        // Crear la nueva asignación
        UserModuleAction userModuleAction = new UserModuleAction();
        userModuleAction.setUserId(userId);
        userModuleAction.setUserModuleId(userModule.getId());
        userModuleAction.setAction(action);
        
        // Guardar la asignación
        UserModuleAction savedAssignment = userModuleActionService.assignActionToUser(userModuleAction);
        
        // Sincronizar con Casbin
        syncCasbinPolicyForUser(userId, module.getCode(), action.getName());
        
        return savedAssignment;
    }
    
    /**
     * Elimina una asignación de acción a un usuario.
     * 
     * @param id ID de la asignación
     */
    @Transactional
    public void removeUserModuleAction(Long id) {
        log.info("Caso de uso: Eliminando asignación de acción a usuario con ID: {}", id);
        
        // Obtener la asignación
        UserModuleAction userModuleAction = userModuleActionService.getUserModuleActionById(id)
                .orElseThrow(() -> new IllegalArgumentException("Asignación no encontrada con ID: " + id));
        
        // Obtener el código del módulo a través de UserModule
        String moduleCode = "";
        if (userModuleAction.getModule() != null) {
            moduleCode = userModuleAction.getModule().getCode();
        }
        
        // Eliminar la asignación
        userModuleActionService.removeUserModuleActionById(id);
        
        // Eliminar la política de Casbin
        removeCasbinPolicyForUser(
                userModuleAction.getUserId(), 
                moduleCode, 
                userModuleAction.getAction().getName());
    }
    
    /**
     * Obtiene todas las acciones asignadas a un usuario.
     * 
     * @param userId ID del usuario
     * @return Lista de asignaciones
     */
    @Transactional(readOnly = true)
    public List<UserModuleAction> getActionsByUserId(String userId) {
        log.info("Caso de uso: Obteniendo acciones asignadas al usuario: {}", userId);
        return userModuleActionService.getActionsByUserId(userId);
    }
    
    /**
     * Clase interna para almacenar la información del UserModule junto con sus acciones
     */
    public static class UserModuleWithActions {
        private Long userModuleId;
        private List<UserModuleAction> actions;
        
        public UserModuleWithActions(Long userModuleId, List<UserModuleAction> actions) {
            this.userModuleId = userModuleId;
            this.actions = actions;
        }
        
        public UserModuleWithActions(UserModule userModule, List<UserModuleAction> actions) {
            this.userModuleId = userModule != null ? userModule.getId() : null;
            this.actions = actions;
        }
        
        public Long getUserModuleId() {
            return userModuleId;
        }
        
        public void setUserModuleId(Long userModuleId) {
            this.userModuleId = userModuleId;
        }
        
        public List<UserModuleAction> getActions() {
            return actions;
        }
        
        public void setActions(List<UserModuleAction> actions) {
            this.actions = actions;
        }
    }
    
    /**
     * Obtiene todos los módulos con sus respectivas acciones asignadas a un usuario.
     * Si el usuario no tiene módulos asignados específicamente, obtiene los módulos del sistema
     * a los que el usuario tiene acceso por sus roles.
     * 
     * @param userId ID del usuario
     * @return Mapa con los módulos como claves y objetos UserModuleWithActions como valores
     */
    @Transactional(readOnly = true)
    public Map<Module, UserModuleWithActions> getUserModuleActionsGrouped(String userId) {
        log.info("Caso de uso: Obteniendo módulos y acciones agrupadas para el usuario: {}", userId);
        
        // Primero obtenemos todos los UserModule para este usuario
        List<UserModule> userModules = userModuleService.getUserModulesByUserId(userId);
        
        log.info("Se encontraron {} módulos asignados al usuario {}", userModules.size(), userId);
        
        // Creamos un mapa para agrupar por módulo
        Map<Module, UserModuleWithActions> groupedByModule = new HashMap<>();
        
        if (userModules.isEmpty()) {
            log.warn("No se encontraron módulos asignados específicamente para el usuario {}", userId);
            log.info("Obteniendo módulos del sistema a los que el usuario tiene acceso por sus roles");
            
            // Si no hay módulos asignados específicamente, obtenemos todos los módulos del sistema
            // que el usuario debería poder ver según sus roles
            try {
                // Obtener los módulos del sistema usando el método findAll() de ModuleService
                List<Module> systemModules = moduleService.findAll();
                log.info("Se encontraron {} módulos en el sistema", systemModules.size());
                
                // Para cada módulo del sistema, creamos una entrada en el mapa con una lista vacía de acciones
                for (Module module : systemModules) {
                    // Creamos un UserModule virtual (no persistido) para este módulo
                    UserModule virtualUserModule = new UserModule();
                    virtualUserModule.setUserId(userId);
                    virtualUserModule.setModule(module);
                    virtualUserModule.setActive(true);
                    
                    // Añadimos al mapa con una lista vacía de acciones
                    groupedByModule.put(module, new UserModuleWithActions(virtualUserModule, new ArrayList<>()));
                    log.debug("Añadido módulo del sistema: {} para el usuario {}", module.getName(), userId);
                }
            } catch (Exception e) {
                log.error("Error al obtener módulos del sistema: {}", e.getMessage(), e);
            }
        } else {
            // Procesamos los módulos asignados al usuario
            for (UserModule userModule : userModules) {
                Module module = userModule.getModule();
                if (module != null) {
                    // Obtenemos las acciones asociadas a este UserModule
                    List<UserModuleAction> moduleActions = userModuleActionService.getActionsByUserModuleId(userModule.getId());
                    
                    // Creamos el objeto que contiene el userModuleId y las acciones completas
                    UserModuleWithActions userModuleWithActions = new UserModuleWithActions(
                        userModule.getId(),
                        moduleActions
                    );
                    
                    // Agregamos el módulo y el objeto con userModuleId y acciones al mapa
                    groupedByModule.put(module, userModuleWithActions);
                    log.info("Módulo {} (ID: {}) tiene {} acciones asignadas para el usuario {}", 
                             module.getName(), module.getId(), moduleActions.size(), userId);
                } else {
                    log.warn("Se encontró un UserModule sin módulo asociado: {} para el usuario {}", userModule.getId(), userId);
                }
            }
        }
        
        log.info("Total de módulos procesados para el usuario {}: {}", userId, groupedByModule.size());
        return groupedByModule;
    }
    
    /**
     * Obtiene todos los módulos con sus respectivas acciones asignadas a un usuario en formato de mapa
     * para ser utilizado en respuestas API.
     * 
     * @param userId ID del usuario
     * @return Mapa con la estructura de módulos y acciones para respuestas API
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getUserModulesAndActionsMap(String userId) {
        log.info("Caso de uso: Obteniendo mapa de módulos y acciones para el usuario: {}", userId);
        
        // Obtener el mapa agrupado de módulos y acciones
        Map<Module, UserModuleWithActions> groupedMap = getUserModuleActionsGrouped(userId);
        log.info("Se obtuvo un mapa con {} módulos para el usuario {}", groupedMap.size(), userId);
        
        // Convertir a formato para API
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> modulesList = new ArrayList<>();
        
        for (Map.Entry<Module, UserModuleWithActions> entry : groupedMap.entrySet()) {
            Module module = entry.getKey();
            UserModuleWithActions userModuleWithActions = entry.getValue();
            
            log.debug("Procesando módulo {} (ID: {}) con userModuleId {} para respuesta API", 
                     module.getName(), module.getId(), userModuleWithActions.getUserModuleId());
            
            Map<String, Object> moduleMap = new HashMap<>();
            moduleMap.put("id", module.getId());
            moduleMap.put("name", module.getName());
            moduleMap.put("description", module.getDescription());
            moduleMap.put("path", module.getPath());
            moduleMap.put("icon", module.getIcon());
            moduleMap.put("userModuleId", userModuleWithActions.getUserModuleId());
            
            List<Map<String, Object>> actionsList = new ArrayList<>();
            List<UserModuleAction> actions = userModuleWithActions.getActions();
            
            if (actions != null && !actions.isEmpty()) {
                log.debug("Procesando {} acciones para el módulo {} (ID: {})", 
                         actions.size(), module.getName(), module.getId());
                
                for (UserModuleAction userModuleAction : actions) {
                    Action action = userModuleAction.getAction();
                    if (action != null) {
                        Map<String, Object> actionMap = new HashMap<>();
                        actionMap.put("id", action.getId());
                        actionMap.put("name", action.getName());
                        actionMap.put("description", action.getDescription());
                        actionsList.add(actionMap);
                        log.trace("Agregada acción {} (ID: {}) al módulo {}", 
                                 action.getName(), action.getId(), module.getName());
                    } else {
                        log.warn("Se encontró un UserModuleAction sin acción asociada para el módulo {}", module.getName());
                    }
                }
            } else {
                log.debug("El módulo {} (ID: {}) no tiene acciones asociadas", module.getName(), module.getId());
            }
            
            moduleMap.put("actions", actionsList);
            modulesList.add(moduleMap);
            log.debug("Módulo {} agregado a la respuesta con {} acciones", module.getName(), actionsList.size());
        }
        
        result.put("modules", modulesList);
        log.info("Respuesta generada con {} módulos para el usuario {}", modulesList.size(), userId);
        return result;
    }
    
    /**
     * Método optimizado para obtener directamente los detalles de módulos y acciones de un usuario
     * para ser utilizado en respuestas API. Este método evita el uso de estructuras intermedias
     * y obtiene los datos directamente de la base de datos.
     * 
     * @param userId ID del usuario
     * @return Mapa con la estructura de módulos y acciones para respuestas API
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getUserDetailsForApi(String userId) {
        log.info("Caso de uso: Obteniendo detalles optimizados para el usuario: {}", userId);
        
        // Resultado final
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> modulesList = new ArrayList<>();
        
        // Obtener todos los UserModule para este usuario
        List<UserModule> userModules = userModuleService.getUserModulesByUserId(userId);
        log.info("Se encontraron {} módulos asignados al usuario {}", userModules.size(), userId);
        
        // Mapa para almacenar módulos por ID para evitar duplicados
        Map<Long, Map<String, Object>> modulesById = new HashMap<>();
        
        // Procesar los módulos asignados al usuario
        for (UserModule userModule : userModules) {
            if (userModule.getModule() == null) {
                log.warn("Se encontró un UserModule sin módulo asociado: {} para el usuario {}", userModule.getId(), userId);
                continue;
            }
            
            Module module = userModule.getModule();
            Long moduleId = module.getId();
            
            // Crear o recuperar el mapa del módulo
            Map<String, Object> moduleMap;
            if (modulesById.containsKey(moduleId)) {
                moduleMap = modulesById.get(moduleId);
            } else {
                moduleMap = new HashMap<>();
                moduleMap.put("id", moduleId);
                moduleMap.put("name", module.getName());
                moduleMap.put("description", module.getDescription());
                moduleMap.put("path", module.getPath());
                moduleMap.put("icon", module.getIcon());
                moduleMap.put("userModuleId", userModule.getId());
                moduleMap.put("actions", new ArrayList<Map<String, Object>>());
                
                modulesById.put(moduleId, moduleMap);
                modulesList.add(moduleMap);
            }
            
            // Obtener y procesar las acciones para este UserModule
            List<UserModuleAction> actions = userModuleActionService.getActionsByUserModuleId(userModule.getId());
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> actionsList = (List<Map<String, Object>>) moduleMap.get("actions");
            
            for (UserModuleAction userModuleAction : actions) {
                if (userModuleAction.getAction() == null) {
                    continue;
                }
                
                Action action = userModuleAction.getAction();
                Map<String, Object> actionMap = new HashMap<>();
                actionMap.put("id", action.getId());
                actionMap.put("name", action.getName());
                actionMap.put("description", action.getDescription());
                actionsList.add(actionMap);
            }
            
            log.debug("Módulo {} (ID: {}) tiene {} acciones asignadas", 
                     module.getName(), moduleId, actionsList.size());
        }
        
        // Si no hay módulos asignados, obtener los módulos del sistema
        if (userModules.isEmpty()) {
            log.warn("No se encontraron módulos asignados para el usuario {}, obteniendo módulos del sistema", userId);
            try {
                List<Module> systemModules = moduleService.findAll();
                
                for (Module module : systemModules) {
                    Map<String, Object> moduleMap = new HashMap<>();
                    moduleMap.put("id", module.getId());
                    moduleMap.put("name", module.getName());
                    moduleMap.put("description", module.getDescription());
                    moduleMap.put("path", module.getPath());
                    moduleMap.put("icon", module.getIcon());
                    moduleMap.put("userModuleId", null); // No hay UserModule asociado
                    moduleMap.put("actions", new ArrayList<Map<String, Object>>());
                    
                    modulesList.add(moduleMap);
                    log.debug("Añadido módulo del sistema: {} para el usuario {}", module.getName(), userId);
                }
            } catch (Exception e) {
                log.error("Error al obtener módulos del sistema: {}", e.getMessage(), e);
            }
        }
        
        result.put("modules", modulesList);
        log.info("Respuesta optimizada generada con {} módulos para el usuario {}", modulesList.size(), userId);
        return result;
    }
    
    /**
     * Obtiene todas las acciones asignadas a un usuario en un módulo específico.
     * 
     * @param userId ID del usuario
     * @param moduleId ID del módulo
     * @return Lista de asignaciones
     */
    @Transactional(readOnly = true)
    public List<UserModuleAction> getActionsByUserIdAndModuleId(String userId, Long moduleId) {
        log.info("Caso de uso: Obteniendo acciones para el usuario {} en el módulo {}", userId, moduleId);
        return userModuleActionService.getActionsByUserIdAndModuleId(userId, moduleId);
    }
    
    /**
     * Obtiene todos los usuarios con sus módulos registrados en la tabla user_modules.
     * Este método es útil para obtener una vista general de todas las asignaciones de módulos.
     * 
     * @param userIds Lista opcional de IDs de usuarios para filtrar. Si es null o vacía, se obtienen todos los usuarios.
     * @return Lista de mapas con información de usuarios y sus módulos registrados
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllUsersWithRegisteredModules(List<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            log.info("Caso de uso: Obteniendo todos los usuarios con sus módulos registrados");
        } else {
            log.info("Caso de uso: Obteniendo módulos registrados para {} usuarios específicos", userIds.size());
        }
        
        // Resultado final
        List<Map<String, Object>> result = new ArrayList<>();
        
        // Obtener todos los UserModule agrupados por userId
        Map<String, List<UserModule>> userModulesMap = new HashMap<>();
        
        // Lista para almacenar todos los UserModule
        List<UserModule> allUserModules = new ArrayList<>();
        
        // Obtener los UserModule para los usuarios especificados o para todos
        if (userIds == null || userIds.isEmpty()) {
            // Como no tenemos un método para obtener todos los UserModule directamente,
            // debemos obtener primero los usuarios y luego sus módulos
            log.info("No se especificaron usuarios, se procesarán todos los usuarios con módulos registrados");
            
            // Aquí solo procesamos los usuarios que tienen al menos un módulo asignado
            // Para esto, obtenemos los userIds únicos de los módulos asignados
            // Esta implementación depende de cómo esté estructurada la base de datos
            // y puede requerir ajustes según la implementación específica
            
            // Nota: Esta es una implementación alternativa que no requiere getAllUserModules
            // En un escenario real, sería mejor agregar ese método al servicio
            
            // Por ahora, dejamos la lista vacía y será responsabilidad del controlador
            // obtener los usuarios y llamar a este método con la lista de userIds
        } else {
            // Si se especifican usuarios, obtener solo los UserModule para esos usuarios
            for (String userId : userIds) {
                List<UserModule> userModules = userModuleService.getUserModulesByUserId(userId);
                allUserModules.addAll(userModules);
            }
            log.info("Se encontraron {} registros de UserModule para los {} usuarios especificados", 
                    allUserModules.size(), userIds.size());
        }
        
        // Agrupar los UserModule por userId
        for (UserModule userModule : allUserModules) {
            String userId = userModule.getUserId();
            if (!userModulesMap.containsKey(userId)) {
                userModulesMap.put(userId, new ArrayList<>());
            }
            userModulesMap.get(userId).add(userModule);
        }
        
        // Procesar cada usuario
        for (Map.Entry<String, List<UserModule>> entry : userModulesMap.entrySet()) {
            String userId = entry.getKey();
            List<UserModule> userModules = entry.getValue();
            
            // Crear el mapa para este usuario
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("userId", userId);
            
            // Lista para almacenar la información de los módulos
            List<Map<String, Object>> modulesList = new ArrayList<>();
            
            // Procesar los módulos asignados al usuario
            for (UserModule userModule : userModules) {
                if (userModule.getModule() == null) {
                    log.warn("Se encontró un UserModule sin módulo asociado: {} para el usuario {}", userModule.getId(), userId);
                    continue;
                }
                
                Module module = userModule.getModule();
                
                Map<String, Object> moduleMap = new HashMap<>();
                moduleMap.put("id", module.getId());
                moduleMap.put("name", module.getName());
                moduleMap.put("description", module.getDescription());
                moduleMap.put("path", module.getPath());
                moduleMap.put("icon", module.getIcon());
                moduleMap.put("userModuleId", userModule.getId());
                moduleMap.put("active", userModule.isActive());
                
                modulesList.add(moduleMap);
                log.trace("Módulo registrado: {} (ID: {}) para el usuario {}", 
                         module.getName(), module.getId(), userId);
            }
            
            userMap.put("registeredModules", modulesList);
            userMap.put("totalModules", modulesList.size());
            
            result.add(userMap);
            log.debug("Usuario {} procesado con {} módulos registrados", userId, modulesList.size());
        }
        
        log.info("Respuesta generada con información de {} usuarios", result.size());
        return result;
    }
    
    /**
     * Obtiene información detallada de un usuario específico y sus módulos registrados en la tabla user_modules.
     * Este método es útil para ver exactamente qué módulos están asignados directamente a un usuario.
     * 
     * @param userId ID del usuario
     * @return Mapa con información del usuario y sus módulos registrados
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getUserWithRegisteredModules(String userId) {
        log.info("Caso de uso: Obteniendo usuario y sus módulos registrados para el usuario: {}", userId);
        
        // Resultado final
        Map<String, Object> result = new HashMap<>();
        
        // Obtener todos los UserModule para este usuario
        List<UserModule> userModules = userModuleService.getUserModulesByUserId(userId);
        log.info("Se encontraron {} módulos registrados para el usuario {}", userModules.size(), userId);
        
        // Lista para almacenar la información de los módulos
        List<Map<String, Object>> modulesList = new ArrayList<>();
        
        // Procesar los módulos asignados al usuario
        for (UserModule userModule : userModules) {
            if (userModule.getModule() == null) {
                log.warn("Se encontró un UserModule sin módulo asociado: {} para el usuario {}", userModule.getId(), userId);
                continue;
            }
            
            Module module = userModule.getModule();
            
            Map<String, Object> moduleMap = new HashMap<>();
            moduleMap.put("id", module.getId());
            moduleMap.put("name", module.getName());
            moduleMap.put("description", module.getDescription());
            moduleMap.put("path", module.getPath());
            moduleMap.put("icon", module.getIcon());
            moduleMap.put("userModuleId", userModule.getId());
            moduleMap.put("active", userModule.isActive());
            
            modulesList.add(moduleMap);
            log.debug("Módulo registrado: {} (ID: {}) para el usuario {}", 
                     module.getName(), module.getId(), userId);
        }
        
        result.put("userId", userId);
        result.put("registeredModules", modulesList);
        result.put("totalModules", modulesList.size());
        
        log.info("Respuesta generada con {} módulos registrados para el usuario {}", modulesList.size(), userId);
        return result;
    }
    
    /**
     * Obtiene todas las acciones asignadas a cualquier usuario en un módulo específico.
     * 
     * @param moduleId ID del módulo
     * @return Lista de asignaciones de usuario-módulo-acción
     */
    @Transactional(readOnly = true)
    public List<UserModuleAction> getActionsByModuleId(Long moduleId) {
        log.info("Caso de uso: Obteniendo todas las acciones de usuarios para el módulo {}", moduleId);
        
        // Verificar que el módulo existe
        moduleService.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + moduleId));
        
        // Buscar todas las UserModule para este módulo
        List<UserModule> userModules = userModuleService.getUserModulesByModuleId(moduleId);
        
        // Recopilar todas las asignaciones de acciones para estos userModules
        List<UserModuleAction> result = new ArrayList<>();
        for (UserModule userModule : userModules) {
            List<UserModuleAction> actions = userModuleActionService.getActionsByUserModuleId(userModule.getId());
            result.addAll(actions);
        }
        
        return result;
    }
    
    /**
     * Actualiza las acciones asignadas a un usuario en un módulo específico.
     * Este método puede crear, mantener o eliminar asignaciones según sea necesario.
     * 
     * @param userId ID del usuario
        // Crear el resumen de operaciones
        ActionUpdateSummary summary = new ActionUpdateSummary();
        
        // Mapa de asignaciones actuales por ID de acción
        Map<Long, UserModuleAction> currentAssignmentMap = new HashMap<>();
        for (UserModuleAction assignment : currentAssignments) {
            currentAssignmentMap.put(assignment.getAction().getId(), assignment);
        }
        
        // Lista para almacenar las acciones que deben estar asignadas (para Casbin)
        List<String> actionsToAssign = new ArrayList<>();
        
        // Procesar cada acción en la lista de IDs
        for (Long actionId : actionIds) {
            try {
                // Obtener la acción
                Action action = actionService.findById(actionId)
                        .orElseThrow(() -> new IllegalArgumentException("Acción no encontrada con ID: " + actionId));
                
                // Verificar si ya existe la asignación
                if (currentAssignmentMap.containsKey(actionId)) {
                    // Ya está asignada, no hacer nada
                    summary.getUnchanged().add(actionId);
                    currentAssignmentMap.remove(actionId); // Remover para saber cuáles eliminar después
                } else {
                    // No está asignada, crear la asignación
                    UserModuleAction newAssignment = new UserModuleAction();
                    newAssignment.setUserId(userId);
                    newAssignment.setUserModuleId(userModule.getId());
                    newAssignment.setAction(action);
                    userModuleActionService.assignActionToUser(newAssignment);
                    summary.getCreated().add(actionId);
                }
                
                // Agregar a la lista de acciones que deben estar asignadas (para Casbin)
                actionsToAssign.add(action.getName());
            } catch (Exception e) {
                // Registrar el error
                log.error("Error al procesar la acción con ID {}: {}", actionId, e.getMessage());
                summary.getErrors().put(actionId, e.getMessage());
            }
        }
        
        // Eliminar las asignaciones que ya no deben existir
        for (UserModuleAction assignmentToRemove : currentAssignmentMap.values()) {
            userModuleActionService.removeUserModuleAction(assignmentToRemove);
            summary.getRemoved().add(assignmentToRemove.getAction().getId());
        }
        
        // Sincronizar con Casbin
        syncCasbinPoliciesForUser(userId, module.getCode(), actionsToAssign, null);
        
        return summary;
    }
    
    /**
     * Sincroniza una política específica en Casbin para un usuario.
     * 
     * @param userId ID del usuario
     * @param module Código del módulo
     * @param action Nombre de la acción
     * @param roleId ID del rol de referencia (opcional)
     */
    private void syncCasbinPolicyForUser(String userId, String module, String action) {
        log.info("Sincronizando política de Casbin para usuario: {}, módulo: {}, acción: {}", userId, module, action);
        
        // Eliminar políticas existentes para esta combinación
        casbinRuleService.findByPtypeAndV0AndV1AndV2("p", userId, module, action)
            .ifPresent(rule -> casbinRuleService.deleteById(rule.getId()));
        
        // Crear la nueva política
        CasbinRule newRule = new CasbinRule();
        newRule.setPtype("p");
        newRule.setV0(userId);    // Subject (usuario específico)
        newRule.setV1(module);    // Resource (módulo)
        newRule.setV2(action);    // Action (acción)
        
        // Guardar la regla
        casbinRuleService.save(newRule);
        
        // Recargar las políticas
        casbinConfig.reloadPolicy(enforcer);
    }
    
    /**
     * Sincroniza múltiples políticas en Casbin para un usuario y módulo específicos.
     * 
     * @param userId ID del usuario
     * @param module Código del módulo
     * @param actions Lista de nombres de acciones
     * @param roleName Nombre del rol de referencia (opcional)
     */
    private void syncCasbinPoliciesForUser(String userId, String module, List<String> actions, String roleName) {
        log.info("Sincronizando políticas de Casbin para usuario: {}, módulo: {}, acciones: {}", 
                userId, module, actions);
        
        // Eliminar todas las políticas existentes para este usuario y módulo
        List<CasbinRule> existingRules = casbinRuleService.findByPtypeAndV0AndV1("p", userId, module);
        for (CasbinRule rule : existingRules) {
            casbinRuleService.deleteById(rule.getId());
        }
        
        // Crear las nuevas políticas
        for (String action : actions) {
            CasbinRule newRule = new CasbinRule();
            newRule.setPtype("p");
            newRule.setV0(userId);    // Subject (usuario específico)
            newRule.setV1(module);    // Resource (módulo)
            newRule.setV2(action);    // Action (acción)
            
            // Si se proporciona un rol, guardarlo como referencia
            if (roleName != null) {
                newRule.setV3(roleName);  // Rol de referencia
            }
            
            casbinRuleService.save(newRule);
        }
        
        // Recargar las políticas
        casbinConfig.reloadPolicy(enforcer);
    }
    
    /**
     * Elimina una política específica en Casbin para un usuario.
     * 
     * @param userId ID del usuario
     * @param module Código del módulo
     * @param action Nombre de la acción
     */
    private void removeCasbinPolicyForUser(String userId, String module, String action) {
        log.info("Eliminando política de Casbin para usuario: {}, módulo: {}, acción: {}", userId, module, action);
        
        // Eliminar políticas existentes para esta combinación
        casbinRuleService.findByPtypeAndV0AndV1AndV2("p", userId, module, action)
            .ifPresent(rule -> casbinRuleService.deleteById(rule.getId()));
        
        // Recargar las políticas
        casbinConfig.reloadPolicy(enforcer);
    }
    
    /**
     * Sincroniza todas las políticas de Casbin para usuarios específicos desde la base de datos.
     * Este método elimina todas las políticas existentes para usuarios específicos y las recrea
     * basadas en las asignaciones actuales en la tabla user_module_actions.
     * 
     * @return Número de políticas creadas
     */
    @Transactional(readOnly = false, propagation = Propagation.REQUIRES_NEW)
    public int syncAllUserCasbinPoliciesFromDatabase() {
        log.info("🔄 Caso de uso: Sincronizando todas las políticas de Casbin para usuarios específicos desde la base de datos");
        final int BATCH_SIZE = 500; // Tamaño del lote para procesamiento
        long startTime = System.currentTimeMillis();
        
        try {
            // 1. Eliminar todas las políticas existentes para usuarios específicos
            // (Asumimos que las políticas para usuarios tienen un v0 que no coincide con ningún nombre de rol)
            List<CasbinRule> allRules = casbinRuleService.findAll();
            // Obtener todos los roles y extraer sus nombres
            List<String> roleNames = roleService.findAll().stream()
                .map(Role::getName)
                .collect(Collectors.toList());
            
            int deletedCount = 0;
            List<Long> ruleIdsToDelete = new ArrayList<>();
            
            for (CasbinRule rule : allRules) {
                // Si el v0 no coincide con ningún nombre de rol, asumimos que es un ID de usuario
                if (rule.getPtype().equals("p") && !roleNames.contains(rule.getV0())) {
                    ruleIdsToDelete.add(rule.getId());
                    deletedCount++;
                    
                    // Procesar en lotes
                    if (ruleIdsToDelete.size() >= BATCH_SIZE) {
                        for (Long id : ruleIdsToDelete) {
                            casbinRuleService.deleteById(id);
                        }
                        log.info("Lote de {} políticas de usuarios eliminadas", ruleIdsToDelete.size());
                        ruleIdsToDelete.clear();
                    }
                }
            }
            
            // Procesar el último lote si queda alguno
            if (!ruleIdsToDelete.isEmpty()) {
                for (Long id : ruleIdsToDelete) {
                    casbinRuleService.deleteById(id);
                }
                log.info("Último lote de {} políticas de usuarios eliminadas", ruleIdsToDelete.size());
            }
            
            log.info("Se eliminaron {} políticas de usuarios específicos", deletedCount);
            
            // 2. Obtener todas las asignaciones user_module_action de la base de datos
            List<UserModuleAction> allAssignments = userModuleActionService.getAllUserModuleActions();
            int totalAssignments = allAssignments.size();
            log.info("Se encontraron {} asignaciones en la tabla user_module_actions", totalAssignments);
            
            // 3. Crear nuevas políticas en Casbin basadas en las asignaciones
            int createdCount = 0;
            List<CasbinRule> ruleBatch = new ArrayList<>(BATCH_SIZE);
            
            for (int i = 0; i < totalAssignments; i++) {
                try {
                    UserModuleAction assignment = allAssignments.get(i);
                    String userId = assignment.getUserId();
                    String module = assignment.getModule().getCode();
                    String actionName = assignment.getAction().getName();
                    
                    // Crear la política en Casbin
                    CasbinRule newRule = new CasbinRule();
                    newRule.setPtype("p");
                    newRule.setV0(userId);      // Subject (usuario específico)
                    newRule.setV1(module);      // Resource (módulo)
                    newRule.setV2(actionName);  // Action (acción)
                    
                    // Si hay un rol asociado, guardarlo como referencia
                    if (assignment.getRole() != null) {
                        newRule.setV3(assignment.getRole().getName());
                    }
                    
                    ruleBatch.add(newRule);
                    createdCount++;
                    
                    // Procesar en lotes
                    if (ruleBatch.size() >= BATCH_SIZE || i == totalAssignments - 1) {
                        for (CasbinRule rule : ruleBatch) {
                            casbinRuleService.save(rule);
                        }
                        log.info("Lote de {} políticas de usuarios creadas (progreso: {}/{})", 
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
            log.info("Sincronización completada: {} políticas de usuarios creadas en Casbin (tiempo: {} ms)", 
                    createdCount, elapsedTime);
            return createdCount;
        } catch (Exception e) {
            log.error("Error al sincronizar políticas de Casbin para usuarios desde la base de datos: {}", e.getMessage(), e);
            throw new RuntimeException("Error al sincronizar políticas de Casbin para usuarios", e);
        }
    }
    
    /**
     * Actualiza los módulos y acciones asignados a un usuario.
     * Este método puede crear, mantener o eliminar asignaciones según sea necesario.
     *
     * @param userId ID del usuario
     * @param modules Lista de módulos con sus acciones y estado de asignación
     * @return Mapa con el resumen de las operaciones realizadas
     */
    @Transactional(readOnly = false, propagation = Propagation.REQUIRES_NEW)
    public Map<String, Object> updateUserModulesAndActions(String userId, List<ModuleWithActionsDTO> modules) {
        log.info("Caso de uso: Actualizando módulos y acciones para el usuario: {}", userId);
        Map<String, Object> result = new HashMap<>();
        Map<Long, ActionUpdateSummary> moduleResults = new HashMap<>();

        try {
            // Procesar cada módulo
            for (ModuleWithActionsDTO moduleDTO : modules) {
                Long moduleId = moduleDTO.getId();
                Boolean assigned = moduleDTO.getAssigned();
                Long userModuleId = moduleDTO.getUserModuleId();
                List<ActionDTO> actions = moduleDTO.getActions();

                ActionUpdateSummary summary = new ActionUpdateSummary();
                moduleResults.put(moduleId, summary);

                // Si el módulo no está asignado, eliminar todas las acciones asociadas
                if (Boolean.FALSE.equals(assigned)) {
                    // Si tenemos el userModuleId, podemos eliminar directamente por ese ID
                    if (userModuleId != null) {
                        // Eliminar todas las acciones asociadas a este userModuleId
                        List<UserModuleAction> existingActions = 
                            userModuleActionService.getActionsByUserModuleId(userModuleId);
                        
                        for (UserModuleAction action : existingActions) {
                            try {
                                removeUserModuleAction(action.getId());
                                summary.getRemoved().add(action.getAction().getId());
                            } catch (Exception e) {
                                log.error("Error al eliminar acción {}: {}", action.getId(), e.getMessage());
                                summary.getErrors().put(action.getAction().getId(), e.getMessage());
                            }
                        }
                    } else {
                        // Si no tenemos el userModuleId, buscamos todas las asignaciones por userId y moduleId
                        List<UserModuleAction> currentAssignments = 
                            userModuleActionService.getActionsByUserIdAndModuleId(userId, moduleId);
                        
                        for (UserModuleAction assignment : currentAssignments) {
                            try {
                                removeUserModuleAction(assignment.getId());
                                summary.getRemoved().add(assignment.getAction().getId());
                            } catch (Exception e) {
                                log.error("Error al eliminar asignación {}: {}", assignment.getId(), e.getMessage());
                                summary.getErrors().put(assignment.getAction().getId(), e.getMessage());
                            }
                        }
                    }
                } else {
                    // El módulo está asignado
                    
                    // Si no tenemos userModuleId, necesitamos crear un UserModule primero
                    if (userModuleId == null) {
                        log.info("Creando nuevo UserModule para userId: {} y moduleId: {}", userId, moduleId);
                        
                        // Obtener el módulo
                        Module module = moduleService.findById(moduleId)
                                .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + moduleId));
                        
                        // Verificar si ya existe un UserModule para este usuario y módulo
                        Optional<UserModule> existingUserModule = userModuleService.getUserModuleByUserIdAndModuleId(userId, moduleId);
                        
                        if (existingUserModule.isPresent()) {
                            // Ya existe, usamos ese userModuleId
                            userModuleId = existingUserModule.get().getId();
                            log.info("Se encontró un UserModule existente con ID: {}", userModuleId);
                        } else {
                            // Crear nuevo UserModule
                            UserModule newUserModule = new UserModule();
                            newUserModule.setUserId(userId);
                            newUserModule.setModule(module);
                            UserModule savedUserModule = userModuleService.saveUserModule(newUserModule);
                            userModuleId = savedUserModule.getId();
                            log.info("Nuevo UserModule creado con ID: {}", userModuleId);
                        }
                    }
                    
                    // Procesar las acciones para este módulo
                    // Incluso si la lista de acciones está vacía, esto garantiza que el UserModule se mantenga
                    if (actions == null) {
                        actions = new ArrayList<>();
                    }
                    processActionsForUserModule(userId, moduleId, actions, userModuleId);
                }
            }

            // Sincronizar políticas de Casbin en una nueva transacción
            try {
                int policiesCount = syncCasbinPoliciesInNewTransaction();
                result.put("casbinPolicies", policiesCount);
            } catch (Exception e) {
                log.error("Error al sincronizar políticas Casbin: {}", e.getMessage(), e);
                result.put("casbinError", e.getMessage());
                // No relanzo la excepción para que el proceso principal continúe
            }

            result.put("moduleResults", moduleResults);
            result.put("status", "success");
            return result;
        } catch (Exception e) {
            log.error("Error al actualizar módulos y acciones: {}", e.getMessage(), e);
            result.put("status", "error");
            result.put("message", e.getMessage());
            return result;
        }
    }

    /**
     * Sincroniza las políticas de Casbin en una transacción separada.
     * 
     * @return Número de políticas sincronizadas
     */
    @Transactional(readOnly = false, propagation = Propagation.REQUIRES_NEW)
    private int syncCasbinPoliciesInNewTransaction() {
        log.info("Sincronizando políticas Casbin en una nueva transacción");
        return syncAllUserCasbinPoliciesFromDatabase();
    }

    /**
     * Procesa las acciones para un módulo específico de un usuario.
     * 
     * @param userId ID del usuario
     * @param moduleId ID del módulo
     * @param actions Lista de acciones con su estado de asignación
     */
    private void processActionsForUserModule(String userId, Long moduleId, List<ActionDTO> actions) {
        processActionsForUserModule(userId, moduleId, actions, null);
    }
    
    /**
     * Procesa las acciones para un módulo específico de un usuario.
     * 
     * @param userId ID del usuario
     * @param moduleId ID del módulo
     * @param actions Lista de acciones con su estado de asignación
     * @param userModuleId ID del UserModule (puede ser null)
     */
    private void processActionsForUserModule(String userId, Long moduleId, List<ActionDTO> actions, Long userModuleId) {
        log.info("Procesando acciones para userId: {}, moduleId: {}, userModuleId: {}, actions.size: {}", 
                userId, moduleId, userModuleId, actions.size());
        
        // Obtener el módulo
        Module module = moduleService.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + moduleId));
        
        // Obtener las asignaciones actuales
        List<UserModuleAction> currentAssignments = userModuleActionService.getActionsByUserIdAndModuleId(userId, moduleId);
        Map<Long, UserModuleAction> currentAssignmentsMap = currentAssignments.stream()
                .collect(Collectors.toMap(a -> a.getAction().getId(), a -> a, (a1, a2) -> a1));
        
        // Obtener o crear el UserModule si no existe
        UserModule userModule = null;
        
        // Si ya tenemos el userModuleId, intentamos obtener el UserModule directamente
        if (userModuleId != null) {
            userModule = userModuleService.getUserModuleById(userModuleId)
                    .orElse(null);
            if (userModule != null) {
                log.info("UserModule encontrado por ID: {}", userModule.getId());
            }
        }
        
        // Si no se encontró por ID, intentamos por userId y moduleId
        if (userModule == null) {
            Optional<UserModule> existingUserModule = userModuleService.getUserModuleByUserIdAndModuleId(userId, moduleId);
            if (existingUserModule.isPresent()) {
                userModule = existingUserModule.get();
                log.info("UserModule existente encontrado con ID: {}", userModule.getId());
            } else {
                // Crear un nuevo UserModule si no existe
                log.info("Creando nuevo UserModule para userId: {} y moduleId: {}", userId, moduleId);
                UserModule newUserModule = new UserModule();
                newUserModule.setUserId(userId);
                newUserModule.setModule(module);
                userModule = userModuleService.saveUserModule(newUserModule);
                log.info("Nuevo UserModule creado con ID: {}", userModule.getId());
            }
        }
        
        // Procesar cada acción
        for (ActionDTO actionDTO : actions) {
            Long actionId = actionDTO.getId();
            Boolean assigned = actionDTO.getAssigned();
            Long userModuleActionId = actionDTO.getUserModuleActionId();
            
            try {
                // Si la acción debe estar asignada
                if (Boolean.TRUE.equals(assigned)) {
                    // Si ya existe una asignación, mantenerla
                    if (currentAssignmentsMap.containsKey(actionId)) {
                        // No hacer nada, la asignación ya existe
                    } else {
                        // Crear nueva asignación
                        Action action = actionService.findById(actionId)
                                .orElseThrow(() -> new IllegalArgumentException("Acción no encontrada con ID: " + actionId));
                        
                    }
                } else {
                    // Si la acción no debe estar asignada y existe una asignación, eliminarla
                    if (userModuleActionId != null) {
                        // Si tenemos el ID específico, eliminamos directamente
                        log.info("Eliminando acción por userModuleActionId: {}", userModuleActionId);
                        userModuleActionService.removeUserModuleActionById(userModuleActionId);
                    } else if (currentAssignmentsMap.containsKey(actionId)) {
                        // Si no tenemos el ID específico pero existe la asignación, la eliminamos
                        log.info("Eliminando acción por actionId: {} (userModuleActionId: {})", actionId, 
                                currentAssignmentsMap.get(actionId).getId());
                        userModuleActionService.removeUserModuleActionById(currentAssignmentsMap.get(actionId).getId());
                    } else if (userModule != null) {
                        // Intentar buscar la acción por userModuleId y actionId
                        log.info("Buscando acción por userModuleId: {} y actionId: {}", userModule.getId(), actionId);
                        List<UserModuleAction> userModuleActions = 
                            userModuleActionService.getActionsByUserModuleId(userModule.getId());
                        
                        Optional<UserModuleAction> actionToRemove = userModuleActions.stream()
                            .filter(uma -> uma.getAction().getId().equals(actionId))
                            .findFirst();
                        
                        if (actionToRemove.isPresent()) {
                            log.info("Eliminando acción encontrada por userModuleId y actionId: {}", 
                                    actionToRemove.get().getId());
                            userModuleActionService.removeUserModuleActionById(actionToRemove.get().getId());
                        } else {
                            log.info("No se encontró ninguna acción para eliminar con userModuleId: {} y actionId: {}", 
                                    userModule.getId(), actionId);
                        }
                    }
                    // Si no existe asignación, no hay que hacer nada
                }
            } catch (Exception e) {
                log.error("Error al procesar acción {}: {}", actionId, e.getMessage());
            }
        }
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
     * Clase interna para representar un módulo con sus acciones y estado de asignación.
     * Utilizada para la actualización de módulos y acciones de un usuario.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ModuleWithActionsDTO {
        private Long id;
        private String name;
        private String description;
        private String path;
        private String icon;
        private Boolean assigned;
        private Long userModuleId;
        private List<ActionDTO> actions;
    }
}
