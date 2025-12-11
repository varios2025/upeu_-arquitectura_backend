package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.UserModule;
import com.example.lambfinancial.domain.service.ModuleService;
import com.example.lambfinancial.domain.service.UserModuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Caso de uso para la gestión de relaciones usuario-módulo.
 * Proporciona operaciones de alto nivel para asignar y gestionar módulos a usuarios.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class UserModuleUseCase {

    private final UserModuleService userModuleService;
    private final ModuleService moduleService;

    /**
     * Asigna un módulo a un usuario.
     * 
     * @param userId ID del usuario
     * @param moduleId ID del módulo
     * @return La relación usuario-módulo creada
     */
    @Transactional
    public UserModule assignModuleToUser(String userId, Long moduleId) {
        log.info("Asignando módulo {} al usuario {}", moduleId, userId);
        
        // Verificar si ya existe la asignación
        Optional<UserModule> existingAssignment = userModuleService.getUserModuleByUserIdAndModuleId(userId, moduleId);
        if (existingAssignment.isPresent()) {
            UserModule userModule = existingAssignment.get();
            if (!userModule.isActive()) {
                userModule.setActive(true);
                return userModuleService.saveUserModule(userModule);
            }
            return userModule;
        }
        
        // Crear nueva asignación
        Module module = moduleService.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + moduleId));
        
        UserModule userModule = new UserModule();
        userModule.setUserId(userId);
        userModule.setModule(module);
        userModule.setActive(true);
        
        return userModuleService.saveUserModule(userModule);
    }
    
    /**
     * Asigna múltiples módulos a un usuario.
     * 
     * @param userId ID del usuario
     * @param moduleIds Lista de IDs de módulos
     * @return Lista de relaciones usuario-módulo creadas
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public List<UserModule> assignModulesToUser(String userId, List<Long> moduleIds) {
        log.info("Asignando {} módulos al usuario {}", moduleIds.size(), userId);
        
        // Obtener módulos existentes para el usuario
        List<UserModule> existingModules = userModuleService.getUserModulesByUserId(userId);
        Map<Long, UserModule> existingModulesMap = existingModules.stream()
                .collect(Collectors.toMap(um -> um.getModule().getId(), um -> um));
        
        List<UserModule> result = new ArrayList<>();
        
        for (Long moduleId : moduleIds) {
            if (existingModulesMap.containsKey(moduleId)) {
                // Si ya existe, asegurarse de que esté activo
                UserModule existing = existingModulesMap.get(moduleId);
                if (!existing.isActive()) {
                    existing.setActive(true);
                    result.add(userModuleService.saveUserModule(existing));
                } else {
                    result.add(existing);
                }
            } else {
                // Crear nueva asignación
                Module module = moduleService.findById(moduleId)
                        .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + moduleId));
                
                UserModule userModule = new UserModule();
                userModule.setUserId(userId);
                userModule.setModule(module);
                userModule.setActive(true);
                
                result.add(userModuleService.saveUserModule(userModule));
            }
        }
        
        return result;
    }
    
    /**
     * Actualiza las asignaciones de módulos para un usuario.
     * Activa los módulos en la lista y desactiva los que no están en la lista.
     * 
     * @param userId ID del usuario
     * @param moduleIds Lista de IDs de módulos que deben estar activos
     * @return Lista de relaciones usuario-módulo actualizadas
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public List<UserModule> updateUserModules(String userId, List<Long> moduleIds) {
        log.info("Actualizando asignaciones de módulos para el usuario {}", userId);
        
        // Obtener todos los módulos asignados al usuario
        List<UserModule> existingModules = userModuleService.getUserModulesByUserId(userId);
        Map<Long, UserModule> existingModulesMap = existingModules.stream()
                .collect(Collectors.toMap(um -> um.getModule().getId(), um -> um));
        
        List<UserModule> result = new ArrayList<>();
        
        // Activar módulos en la lista
        for (Long moduleId : moduleIds) {
            if (existingModulesMap.containsKey(moduleId)) {
                // Si ya existe, asegurarse de que esté activo
                UserModule existing = existingModulesMap.get(moduleId);
                if (!existing.isActive()) {
                    existing.setActive(true);
                    result.add(userModuleService.saveUserModule(existing));
                } else {
                    result.add(existing);
                }
                // Remover del mapa para saber cuáles desactivar después
                existingModulesMap.remove(moduleId);
            } else {
                // Crear nueva asignación
                Module module = moduleService.findById(moduleId)
                        .orElseThrow(() -> new IllegalArgumentException("Módulo no encontrado con ID: " + moduleId));
                
                UserModule userModule = new UserModule();
                userModule.setUserId(userId);
                userModule.setModule(module);
                userModule.setActive(true);
                
                result.add(userModuleService.saveUserModule(userModule));
            }
        }
        
        // Desactivar módulos que no están en la lista
        for (UserModule toDeactivate : existingModulesMap.values()) {
            if (toDeactivate.isActive()) {
                toDeactivate.setActive(false);
                result.add(userModuleService.saveUserModule(toDeactivate));
            }
        }
        
        return result;
    }
    
    /**
     * Revoca un módulo de un usuario.
     * 
     * @param userId ID del usuario
     * @param moduleId ID del módulo
     */
    @Transactional
    public void revokeModuleFromUser(String userId, Long moduleId) {
        log.info("Revocando módulo {} del usuario {}", moduleId, userId);
        
        Optional<UserModule> existingAssignment = userModuleService.getUserModuleByUserIdAndModuleId(userId, moduleId);
        existingAssignment.ifPresent(userModule -> {
            userModule.setActive(false);
            userModuleService.saveUserModule(userModule);
        });
    }
    
    /**
     * Obtiene todos los módulos asignados a un usuario.
     * 
     * @param userId ID del usuario
     * @return Lista de relaciones usuario-módulo
     */
    @Transactional(readOnly = true)
    public List<UserModule> getUserModules(String userId) {
        log.info("Obteniendo módulos para el usuario {}", userId);
        return userModuleService.getUserModulesByUserId(userId);
    }
    
    /**
     * Obtiene todos los módulos activos asignados a un usuario.
     * 
     * @param userId ID del usuario
     * @return Lista de relaciones usuario-módulo activas
     */
    @Transactional(readOnly = true)
    public List<UserModule> getActiveUserModules(String userId) {
        log.info("Obteniendo módulos activos para el usuario {}", userId);
        return userModuleService.getUserModulesByUserId(userId).stream()
                .filter(UserModule::isActive)
                .collect(Collectors.toList());
    }
}
