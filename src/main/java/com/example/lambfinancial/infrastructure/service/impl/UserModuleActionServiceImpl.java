package com.example.lambfinancial.infrastructure.service.impl;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.UserModule;
import com.example.lambfinancial.domain.model.UserModuleAction;
import com.example.lambfinancial.domain.repository.UserModuleActionRepository;
import com.example.lambfinancial.domain.service.UserModuleActionService;
import com.example.lambfinancial.domain.service.UserModuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementación del servicio UserModuleActionService.
 */
@Service
@Slf4j
@Transactional
public class UserModuleActionServiceImpl implements UserModuleActionService {

    private final UserModuleActionRepository userModuleActionRepository;
    private final UserModuleService userModuleService;
    
    public UserModuleActionServiceImpl(UserModuleActionRepository userModuleActionRepository, 
                                     UserModuleService userModuleService) {
        this.userModuleActionRepository = userModuleActionRepository;
        this.userModuleService = userModuleService;
    }

    @Override
    public UserModuleAction assignActionToUser(UserModuleAction userModuleAction) {
        log.info("Asignando acción {} al userModule {}", 
                userModuleAction.getAction().getName(), 
                userModuleAction.getUserModuleId());
        return userModuleActionRepository.save(userModuleAction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserModuleAction> getAllUserModuleActions() {
        log.info("Obteniendo todas las asignaciones de acciones a usuarios");
        return userModuleActionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserModuleAction> getUserModuleActionById(Long id) {
        log.info("Buscando asignación de acción a usuario por ID: {}", id);
        return userModuleActionRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserModuleAction> getActionsByUserId(String userId) {
        log.info("Buscando acciones asignadas al usuario: {}", userId);
        // Primero obtenemos todos los userModules asociados al usuario
        List<UserModule> userModules = userModuleService.getUserModulesByUserId(userId);
        
        if (userModules.isEmpty()) {
            log.warn("No se encontraron módulos asignados al usuario: {}", userId);
            return List.of();
        }
        
        log.info("Se encontraron {} módulos asociados al usuario: {}", userModules.size(), userId);
        
        // Extraemos los IDs de los módulos para usarlos en la consulta
        List<Long> userModuleIds = userModules.stream()
                .map(UserModule::getId)
                .collect(Collectors.toList());
        
        // Luego buscamos las acciones por esos userModuleIds
        List<UserModuleAction> actions = getActionsByUserModuleIds(userModuleIds);
        log.info("Se encontraron {} acciones para el usuario: {}", actions.size(), userId);
        
        return actions;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UserModuleAction> getActionsByUserModuleIds(List<Long> userModuleIds) {
        log.info("Buscando acciones asignadas a los userModuleIds: {}", userModuleIds);
        return userModuleActionRepository.findByUserModuleIds(userModuleIds);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserModuleAction> getActionsByModule(Module module) {
        log.info("Buscando acciones asignadas en el módulo: {}", module.getName());
        return userModuleActionRepository.findByModule(module);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserModuleAction> getUsersByAction(Action action) {
        log.info("Buscando usuarios con la acción: {}", action.getName());
        return userModuleActionRepository.findByAction(action);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserModuleAction> findByUserIdAndModuleAndAction(String userId, Module module, Action action) {
        log.info("Buscando asignación específica para usuario: {}, módulo: {}, acción: {}", 
                userId, module.getName(), action.getName());
        
        // Primero obtenemos el userModuleId correspondiente
        Optional<UserModule> userModule = userModuleService.getUserModuleByUserIdAndModuleId(userId, module.getId());
        
        if (userModule.isPresent()) {
            // Luego buscamos la asignación por userModuleId y action
            List<UserModuleAction> actions = userModuleActionRepository.findByUserModuleId(userModule.get().getId());
            return actions.stream()
                    .filter(uma -> uma.getAction().getId().equals(action.getId()))
                    .findFirst();
        }
        
        return Optional.empty();
    }

    @Override
    public void removeUserModuleAction(UserModuleAction userModuleAction) {
        log.info("Eliminando asignación de acción a usuario: {}", userModuleAction.getId());
        userModuleActionRepository.delete(userModuleAction);
    }

    @Override
    public void removeUserModuleActionById(Long id) {
        log.info("Eliminando asignación de acción a usuario por ID: {}", id);
        userModuleActionRepository.deleteById(id);
    }

    @Override
    public void removeAllActionsFromUser(String userId) {
        log.info("Eliminando todas las asignaciones para el usuario: {}", userId);
        // Primero obtenemos todos los userModuleIds asociados al usuario
        List<UserModule> userModules = userModuleService.getUserModulesByUserId(userId);
        
        // Luego eliminamos las acciones para cada userModuleId
        userModules.forEach(userModule -> {
            List<UserModuleAction> userModuleActions = userModuleActionRepository.findByUserModuleId(userModule.getId());
            userModuleActions.forEach(action -> userModuleActionRepository.deleteById(action.getId()));
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserModuleAction> getActionsByUserIdAndModuleId(String userId, Long moduleId) {
        log.info("Buscando acciones asignadas al usuario: {} en el módulo: {}", userId, moduleId);
        // Primero obtenemos el userModuleId correspondiente
        Optional<UserModule> userModule = userModuleService.getUserModuleByUserIdAndModuleId(userId, moduleId);
        
        // Si existe el userModule, buscamos sus acciones
        if (userModule.isPresent()) {
            return userModuleActionRepository.findByUserModuleId(userModule.get().getId());
        }
        
        return List.of(); // Retornamos lista vacía si no existe el userModule
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UserModuleAction> getActionsByUserModuleId(Long userModuleId) {
        log.info("Buscando acciones asignadas al userModuleId: {}", userModuleId);
        
        if (userModuleId == null) {
            log.error("Se intentó buscar acciones con userModuleId null");
            return List.of();
        }
        
        // Verificar que el UserModule existe
        boolean userModuleExists = userModuleService.getUserModuleById(userModuleId).isPresent();
        if (!userModuleExists) {
            log.warn("No se encontró UserModule con ID: {}", userModuleId);
            return List.of();
        }
        
        List<UserModuleAction> actions = userModuleActionRepository.findByUserModuleId(userModuleId);
        log.info("Se encontraron {} acciones para el userModuleId: {}", actions.size(), userModuleId);
        
        return actions;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Long> getModuleIdsWithAssignedActions() {
        log.info("Obteniendo IDs de módulos con acciones asignadas");
        return userModuleActionRepository.findModuleIdsWithAssignedActions();
    }
}