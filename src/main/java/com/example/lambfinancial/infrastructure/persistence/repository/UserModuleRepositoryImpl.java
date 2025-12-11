package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.domain.model.UserModule;
import com.example.lambfinancial.domain.repository.UserModuleRepository;
import com.example.lambfinancial.infrastructure.persistence.entity.UserModuleEntity;
import com.example.lambfinancial.infrastructure.persistence.mapper.UserModuleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio UserModuleRepository que utiliza JPA.
 */
@Repository
@RequiredArgsConstructor
public class UserModuleRepositoryImpl implements UserModuleRepository {

    private final UserModuleJpaRepository userModuleJpaRepository;
    private final UserModuleMapper userModuleMapper;

    @Override
    public UserModule save(UserModule userModule) {
        UserModuleEntity entity = userModuleMapper.modelToEntity(userModule);
        UserModuleEntity savedEntity = userModuleJpaRepository.save(entity);
        return userModuleMapper.entityToModel(savedEntity);
    }

    @Override
    public List<UserModule> saveAll(List<UserModule> userModules) {
        List<UserModuleEntity> entities = userModuleMapper.modelsToEntities(userModules);
        List<UserModuleEntity> savedEntities = userModuleJpaRepository.saveAll(entities);
        return userModuleMapper.entitiesToModels(savedEntities);
    }

    @Override
    public Optional<UserModule> findById(Long id) {
        return userModuleJpaRepository.findById(id)
                .map(userModuleMapper::entityToModel);
    }

    @Override
    public List<UserModule> findByUserId(String userId) {
        List<UserModuleEntity> entities = userModuleJpaRepository.findByUserId(userId);
        
        // Añadir logs detallados para depuración
        if (entities.isEmpty()) {
            System.out.println("WARNING: No se encontraron UserModuleEntity para el usuario " + userId);
        } else {
            System.out.println("INFO: Se encontraron " + entities.size() + " UserModuleEntity para el usuario " + userId);
            for (UserModuleEntity entity : entities) {
                System.out.println("DEBUG: UserModuleEntity [id=" + entity.getId() + ", userId=" + entity.getUserId() + ", moduleId=" + 
                    (entity.getModule() != null ? entity.getModule().getId() : "null") + ", active=" + entity.isActive() + "]");
            }
        }
        
        List<UserModule> models = userModuleMapper.entitiesToModels(entities);
        
        // Verificar el mapeo de entidades a modelos
        if (models.size() != entities.size()) {
            System.out.println("ERROR: El número de modelos mapeados " + models.size() + 
                " no coincide con el número de entidades " + entities.size());
        } else if (!models.isEmpty()) {
            System.out.println("INFO: Mapeo correcto de " + models.size() + " entidades a modelos");
            for (UserModule model : models) {
                System.out.println("DEBUG: UserModule [id=" + model.getId() + ", userId=" + model.getUserId() + ", moduleId=" + 
                    (model.getModule() != null ? model.getModule().getId() : "null") + ", active=" + model.isActive() + "]");
            }
        }
        
        return models;
    }

    @Override
    public Optional<UserModule> findByUserIdAndModuleId(String userId, Long moduleId) {
        return userModuleJpaRepository.findByUserIdAndModuleId(userId, moduleId)
                .map(userModuleMapper::entityToModel);
    }

    @Override
    public void delete(UserModule userModule) {
        UserModuleEntity entity = userModuleMapper.modelToEntity(userModule);
        userModuleJpaRepository.delete(entity);
    }

    @Override
    public void deleteById(Long id) {
        userModuleJpaRepository.deleteById(id);
    }

    @Override
    public void deleteByUserId(String userId) {
        userModuleJpaRepository.deleteByUserId(userId);
    }
    
    @Override
    public List<UserModule> findByModuleId(Long moduleId) {
        List<UserModuleEntity> entities = userModuleJpaRepository.findByModuleId(moduleId);
        return userModuleMapper.entitiesToModels(entities);
    }
}
