package com.example.lambfinancial.infrastructure.persistence.mapper;

import com.example.lambfinancial.domain.model.UserModule;
import com.example.lambfinancial.domain.model.UserModuleAction;
import com.example.lambfinancial.domain.service.UserModuleService;
import com.example.lambfinancial.infrastructure.persistence.entity.UserModuleActionEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Mapper para convertir entre la entidad UserModuleActionEntity y el modelo de dominio UserModuleAction.
 */
@Component
@RequiredArgsConstructor
public class UserModuleActionMapper {

    private final ActionMapper actionMapper;
    private final UserModuleService userModuleService;

    /**
     * Convierte una entidad JPA a un modelo de dominio.
     * 
     * @param entity La entidad JPA
     * @return El modelo de dominio
     */
    public UserModuleAction entityToModel(UserModuleActionEntity entity) {
        if (entity == null) {
            return null;
        }
        UserModuleAction userModuleAction = new UserModuleAction();
        userModuleAction.setId(entity.getId());
        userModuleAction.setAction(actionMapper.entityToModel(entity.getAction()));
        userModuleAction.setUserModuleId(entity.getUserModuleId());
        
        // Obtener el módulo y el userId a través de UserModule si userModuleId está presente
        if (entity.getUserModuleId() != null) {
            Optional<UserModule> userModuleOpt = userModuleService.getUserModuleById(entity.getUserModuleId());
            if (userModuleOpt.isPresent()) {
                UserModule userModule = userModuleOpt.get();
                userModuleAction.setModule(userModule.getModule());
                userModuleAction.setUserId(userModule.getUserId());
            } else {
                // Log si no se encontró el userModule - esto podría indicar un problema
                System.out.println("WARNING: No se encontró UserModule con ID: " + entity.getUserModuleId() + " para UserModuleAction ID: " + entity.getId());
            }
        } else {
            // Log si userModuleId es null - esto no debería ocurrir
            System.out.println("ERROR: userModuleId es null para UserModuleAction ID: " + entity.getId());
        }
        return userModuleAction;
    }
    
    /**
     * Alias para entityToModel para mantener compatibilidad con el código existente.
     */
    public UserModuleAction toDomain(UserModuleActionEntity entity) {
        return entityToModel(entity);
    }

    /**
     * Convierte un modelo de dominio a una entidad JPA.
     * 
     * @param domain El modelo de dominio
     * @return La entidad JPA
     */
    public UserModuleActionEntity modelToEntity(UserModuleAction domain) {
        if (domain == null) {
            return null;
        }
        UserModuleActionEntity userModuleActionEntity = new UserModuleActionEntity();
        userModuleActionEntity.setId(domain.getId());
        userModuleActionEntity.setAction(actionMapper.modelToEntity(domain.getAction()));
        userModuleActionEntity.setUserModuleId(domain.getUserModuleId());
        
        // Ya no necesitamos establecer el módulo directamente en la entidad
        // La relación con el módulo ahora se maneja a través de userModuleId
        return userModuleActionEntity;
    }
    
    /**
     * Alias para modelToEntity para mantener compatibilidad con el código existente.
     */
    public UserModuleActionEntity toEntity(UserModuleAction domain) {
        return modelToEntity(domain);
    }
    
    /**
     * Convierte una lista de entidades a una lista de modelos de dominio.
     * 
     * @param entities Lista de entidades
     * @return Lista de modelos de dominio
     */
    public List<UserModuleAction> entitiesToModels(List<UserModuleActionEntity> entities) {
        if (entities == null) {
            return null;
        }
        return entities.stream()
                .map(this::entityToModel)
                .collect(Collectors.toList());
    }
    
    /**
     * Convierte una lista de modelos de dominio a una lista de entidades.
     * 
     * @param models Lista de modelos de dominio
     * @return Lista de entidades
     */
    public List<UserModuleActionEntity> modelsToEntities(List<UserModuleAction> models) {
        if (models == null) {
            return null;
        }
        return models.stream()
                .map(this::modelToEntity)
                .collect(Collectors.toList());
    }
}
