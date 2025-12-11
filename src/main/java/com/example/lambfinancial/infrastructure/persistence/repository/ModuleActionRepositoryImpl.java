package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.domain.model.ModuleAction;
import com.example.lambfinancial.domain.repository.ModuleActionRepository;
import com.example.lambfinancial.infrastructure.persistence.entity.ModuleActionEntity;
import com.example.lambfinancial.infrastructure.persistence.mapper.ModuleActionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio de dominio para ModuleAction.
 * Actúa como un adaptador entre el dominio y la infraestructura de persistencia.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class ModuleActionRepositoryImpl implements ModuleActionRepository {

    private final ModuleActionJpaRepository moduleActionJpaRepository;
    private final ModuleActionMapper moduleActionMapper;

    @Override
    public ModuleAction save(ModuleAction moduleAction) {
        log.debug("Guardando ModuleAction: {}", moduleAction);
        ModuleActionEntity entity = moduleActionMapper.modelToEntity(moduleAction);
        ModuleActionEntity savedEntity = moduleActionJpaRepository.save(entity);
        return moduleActionMapper.entityToModel(savedEntity);
    }

    @Override
    public Optional<ModuleAction> findById(Long id) {
        log.debug("Buscando ModuleAction por ID: {}", id);
        return moduleActionJpaRepository.findById(id)
                .map(moduleActionMapper::entityToModel);
    }

    @Override
    public List<ModuleAction> findByModuleId(Long moduleId) {
        log.debug("Buscando ModuleActions por moduleId: {}", moduleId);
        return moduleActionMapper.entitiesToModels(
                moduleActionJpaRepository.findByModuleId(moduleId)
        );
    }

    @Override
    public List<ModuleAction> findByActionId(Long actionId) {
        log.debug("Buscando ModuleActions por actionId: {}", actionId);
        return moduleActionMapper.entitiesToModels(
                moduleActionJpaRepository.findByActionId(actionId)
        );
    }

    @Override
    public List<ModuleAction> findAll() {
        log.debug("Buscando todos los ModuleActions");
        return moduleActionMapper.entitiesToModels(
                moduleActionJpaRepository.findAll()
        );
    }

    @Override
    public void deleteById(Long id) {
        log.debug("Eliminando ModuleAction por ID: {}", id);
        moduleActionJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByModuleIdAndActionId(Long moduleId, Long actionId) {
        log.debug("Verificando existencia de ModuleAction por moduleId: {} y actionId: {}", moduleId, actionId);
        return moduleActionJpaRepository.existsByModuleIdAndActionId(moduleId, actionId);
    }
}
