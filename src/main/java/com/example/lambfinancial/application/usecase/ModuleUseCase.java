package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.service.ModuleService;
import com.example.lambfinancial.domain.service.UserModuleActionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Caso de uso para la gestión de módulos.
 * Implementa la lógica de negocio relacionada con los módulos,
 * orquestando las operaciones entre el dominio y la infraestructura.
 */
@Service
@Slf4j
public class ModuleUseCase {
    
    private final ModuleService moduleService;
    private final ModuleActionUseCase moduleActionUseCase;
    private final UserModuleActionService userModuleActionService;
    
    public ModuleUseCase(ModuleService moduleService, ModuleActionUseCase moduleActionUseCase, 
                         UserModuleActionService userModuleActionService) {
        this.moduleService = moduleService;
        this.moduleActionUseCase = moduleActionUseCase;
        this.userModuleActionService = userModuleActionService;
    }
    
    /**
     * Busca un módulo por su nombre
     * 
     * @param name Nombre del módulo
     * @return Optional que contiene el módulo si se encuentra
     */
    public Optional<Module> findByName(String name) {
        return moduleService.findByName(name);
    }
    
    /**
     * Obtiene todos los módulos
     * 
     * @return Lista de todos los módulos
     */
    public List<Module> findAll() {
        return moduleService.findAll();
    }
    
    /**
     * Crea un nuevo módulo
     * 
     * @param module Módulo a crear
     * @return Módulo creado
     */
    @Transactional
    public Module createModule(Module module) {
        return moduleService.createModule(module);
    }
    
    /**
     * Actualiza un módulo existente
     * 
     * @param id ID del módulo a actualizar
     * @param module Datos actualizados del módulo
     * @return Módulo actualizado
     */
    @Transactional
    public Module updateModule(Long id, Module module) {
        return moduleService.updateModule(id, module);
    }
    
    /**
     * Elimina un módulo por su ID
     * 
     * @param id ID del módulo a eliminar
     */
    @Transactional
    public void deleteModule(Long id) {
        moduleService.delete(id);
    }
    
    /**
     * Busca un módulo por su ID
     * 
     * @param id ID del módulo
     * @return Optional que contiene el módulo si se encuentra
     */
    public Optional<Module> findById(Long id) {
        return moduleService.findById(id);
    }
    
    /**
     * Alias para findById, para mantener consistencia con otros métodos
     * 
     * @param id ID del módulo
     * @return Optional que contiene el módulo si se encuentra
     */
    public Optional<Module> getModuleById(Long id) {
        return findById(id);
    }
    
    /**
     * Obtiene todos los módulos que tienen acciones asignadas en la tabla user_module_action.
     * 
     * @return Lista de módulos con acciones asignadas
     */
    @Transactional(readOnly = true)
    public List<Module> getModulesWithAssignedActions() {
        log.info("Obteniendo módulos con acciones asignadas");
        
        // Obtener los IDs de módulos que tienen acciones asignadas
        List<Long> moduleIdsWithActions = userModuleActionService.getModuleIdsWithAssignedActions();
        log.info("Se encontraron {} módulos con acciones asignadas", moduleIdsWithActions.size());
        
        // Obtener los módulos completos por sus IDs
        List<Module> modulesWithActions = moduleIdsWithActions.stream()
                .map(moduleService::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
        
        return modulesWithActions;
    }
    
    /**
     * Obtiene todos los módulos padre (sin módulo padre)
     * 
     * @return Lista de módulos padre
     */
    public List<Module> findParentModules() {
        return moduleService.findParentModules();
    }
    
    /**
     * Obtiene todos los módulos hijo de un módulo padre
     * 
     * @param parentId ID del módulo padre
     * @return Lista de módulos hijo
     */
    public List<Module> findChildModules(Long parentId) {
        return moduleService.findChildModules(parentId);
    }
    
    /**
     * Obtiene la estructura completa de módulos en forma de árbol
     * 
     * @return Lista de módulos padre con sus hijos
     */
    public List<Module> getModuleTree() {
        return moduleService.getModuleTree();
    }
    
    /**
     * Filtra módulos por nombre o código
     * 
     * @param query Texto a buscar
     * @return Lista de módulos que coinciden con la consulta
     */
    public List<Module> searchByNameOrCode(String query) {
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        
        String lowerQuery = query.toLowerCase();
        return findAll().stream()
            .filter(module -> {
                try {
                    // Use reflection to access private fields
                    java.lang.reflect.Field nameField = Module.class.getDeclaredField("name");
                    java.lang.reflect.Field codeField = Module.class.getDeclaredField("code");
                    nameField.setAccessible(true);
                    codeField.setAccessible(true);
                    
                    String name = (String) nameField.get(module);
                    String code = (String) codeField.get(module);
                    
                    boolean nameMatches = name != null && name.toLowerCase().contains(lowerQuery);
                    boolean codeMatches = code != null && code.toLowerCase().contains(lowerQuery);
                    return nameMatches || codeMatches;
                } catch (Exception e) {
                    // If reflection fails, we can't filter properly
                    return false;
                }
            })
            .collect(Collectors.toList());
    }
    
    /**
     * Obtiene un módulo con sus acciones disponibles
     * 
     * @param moduleId ID del módulo
     * @return Un mapa con el módulo y sus acciones
     */
    public Map<String, Object> getModuleWithActions(Long moduleId) {
        // Obtener el módulo
        Optional<Module> optionalModule = findById(moduleId);
        if (optionalModule.isEmpty()) {
            return null;
        }
        
        Module module = optionalModule.get();
        
        // Obtener las acciones asociadas a este módulo
        List<Action> actions = moduleActionUseCase.getActionsByModuleId(moduleId);
        
        // Crear el mapa de respuesta
        Map<String, Object> response = new HashMap<>();
        response.put("module", module);
        response.put("actions", actions);
        
        return response;
    }
    
    /**
     * Obtiene todos los módulos con sus respectivas acciones disponibles
     * 
     * @return Un mapa con los módulos y sus acciones
     */
    public Map<String, Object> getAllModulesWithActions() {
        // Obtener todos los módulos
        List<Module> modules = findAll();
        
        // Crear un mapa para almacenar las acciones por módulo
        Map<Long, List<Action>> moduleActionsMap = new HashMap<>();
        
        // Para cada módulo, obtener sus acciones
        for (Module module : modules) {
            // Access id using reflection to avoid Lombok issues
            Long moduleId;
            try {
                java.lang.reflect.Field field = Module.class.getDeclaredField("id");
                field.setAccessible(true);
                moduleId = (Long) field.get(module);
            } catch (Exception e) {
                throw new RuntimeException("Error accessing module ID", e);
            }
            List<Action> actions = moduleActionUseCase.getActionsByModuleId(moduleId);
            moduleActionsMap.put(moduleId, actions);
        }
        
        // Crear el mapa de respuesta
        Map<String, Object> response = new HashMap<>();
        response.put("modules", modules);
        response.put("moduleActionsMap", moduleActionsMap);
        
        return response;
    }
    
    /**
     * Obtiene módulos filtrados con sus acciones disponibles
     * 
     * @param query Texto para filtrar por nombre o código
     * @return Un mapa con los módulos filtrados y sus acciones
     */
    public Map<String, Object> getFilteredModulesWithActions(String query) {
        // Obtener módulos filtrados
        List<Module> modules = searchByNameOrCode(query);
        
        // Crear un mapa para almacenar las acciones por módulo
        Map<Long, List<Action>> moduleActionsMap = new HashMap<>();
        
        // Para cada módulo, obtener sus acciones
        for (Module module : modules) {
            // Access id using reflection to avoid Lombok issues
            Long moduleId;
            try {
                java.lang.reflect.Field field = Module.class.getDeclaredField("id");
                field.setAccessible(true);
                moduleId = (Long) field.get(module);
            } catch (Exception e) {
                throw new RuntimeException("Error accessing module ID", e);
            }
            List<Action> actions = moduleActionUseCase.getActionsByModuleId(moduleId);
            moduleActionsMap.put(moduleId, actions);
        }
        
        // Crear el mapa de respuesta
        Map<String, Object> response = new HashMap<>();
        response.put("modules", modules);
        response.put("moduleActionsMap", moduleActionsMap);
        
        return response;
    }
}
