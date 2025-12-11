package com.example.lambfinancial.infrastructure.persistence.mapper;

import com.example.lambfinancial.domain.model.UserModule;
import com.example.lambfinancial.infrastructure.persistence.entity.UserModuleEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para convertir entre la entidad UserModuleEntity y el modelo de dominio UserModule.
 */
@Component
@RequiredArgsConstructor
public class UserModuleMapper {

    private final ModuleMapper moduleMapper;

    /**
     * Convierte una entidad JPA a un modelo de dominio.
     * 
     * @param entity La entidad JPA
     * @return El modelo de dominio
     */
    public UserModule entityToModel(UserModuleEntity entity) {
        if (entity == null) {
            return null;
        }
        UserModule userModule = new UserModule();
        userModule.setId(entity.getId());
        userModule.setUserId(entity.getUserId());
        userModule.setModule(moduleMapper.entityToModel(entity.getModule()));
        userModule.setActive(entity.isActive());
        return userModule;
    }
    
    /**
     * Alias para entityToModel para mantener compatibilidad con el código existente.
     */
    public UserModule toDomain(UserModuleEntity entity) {
        return entityToModel(entity);
    }

    /**
     * Convierte un modelo de dominio a una entidad JPA.
     * 
     * @param domain El modelo de dominio
     * @return La entidad JPA
     */
    public UserModuleEntity modelToEntity(UserModule domain) {
        if (domain == null) {
            return null;
        }
        UserModuleEntity userModuleEntity = new UserModuleEntity();
        userModuleEntity.setId(domain.getId());
        userModuleEntity.setUserId(domain.getUserId());
        userModuleEntity.setModule(moduleMapper.modelToEntity(domain.getModule()));
        userModuleEntity.setActive(domain.isActive());
        return userModuleEntity;
    }
    
    /**
     * Alias para modelToEntity para mantener compatibilidad con el código existente.
     */
    public UserModuleEntity toEntity(UserModule domain) {
        return modelToEntity(domain);
    }
    
    /**
     * Convierte una lista de entidades a una lista de modelos de dominio.
     * 
     * @param entities Lista de entidades
     * @return Lista de modelos de dominio
     */
    public List<UserModule> entitiesToModels(List<UserModuleEntity> entities) {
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
    public List<UserModuleEntity> modelsToEntities(List<UserModule> models) {
        if (models == null) {
            return null;
        }
        return models.stream()
                .map(this::modelToEntity)
                .collect(Collectors.toList());
    }
}
