package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.model.RoleModuleAction;
import com.example.lambfinancial.domain.repository.RoleModuleActionRepository;
import com.example.lambfinancial.infrastructure.persistence.entity.ActionEntity;
import com.example.lambfinancial.infrastructure.persistence.entity.RoleModuleActionEntity;
import com.example.lambfinancial.infrastructure.persistence.entity.RoleModuleEntity;
import com.example.lambfinancial.infrastructure.persistence.mapper.ActionMapper;
import com.example.lambfinancial.infrastructure.persistence.mapper.RoleModuleActionMapper;
import com.example.lambfinancial.infrastructure.persistence.mapper.RoleModuleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementación del repositorio para el modelo de dominio RoleModuleAction.
 */
@Repository
@RequiredArgsConstructor
public class RoleModuleActionRepositoryImpl implements RoleModuleActionRepository {

    private final RoleModuleActionJpaRepository roleModuleActionJpaRepository;
    private final RoleModuleActionMapper roleModuleActionMapper;
    private final RoleModuleMapper roleModuleMapper;
    private final ActionMapper actionMapper;

    @Override
    public RoleModuleAction save(RoleModuleAction roleModuleAction) {
        RoleModuleActionEntity entity = roleModuleActionMapper.toEntity(roleModuleAction);
        RoleModuleActionEntity savedEntity = roleModuleActionJpaRepository.save(entity);
        return roleModuleActionMapper.toDomain(savedEntity);
    }

    @Override
    public List<RoleModuleAction> findAll() {
        return roleModuleActionJpaRepository.findAll().stream()
                .map(roleModuleActionMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<RoleModuleAction> findById(Long id) {
        return roleModuleActionJpaRepository.findById(id)
                .map(roleModuleActionMapper::toDomain);
    }

    @Override
    public List<RoleModuleAction> findByRoleModule(RoleModule roleModule) {
        RoleModuleEntity roleModuleEntity = roleModuleMapper.toEntity(roleModule);
        return roleModuleActionJpaRepository.findByRoleModule(roleModuleEntity).stream()
                .map(roleModuleActionMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<RoleModuleAction> findByAction(Action action) {
        ActionEntity actionEntity = actionMapper.modelToEntity(action);
        return roleModuleActionJpaRepository.findByAction(actionEntity).stream()
                .map(roleModuleActionMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<RoleModuleAction> findByRoleModuleAndAction(RoleModule roleModule, Action action) {
        RoleModuleEntity roleModuleEntity = roleModuleMapper.toEntity(roleModule);
        ActionEntity actionEntity = actionMapper.modelToEntity(action);
        return roleModuleActionJpaRepository.findByRoleModuleAndAction(roleModuleEntity, actionEntity)
                .map(roleModuleActionMapper::toDomain);
    }

    @Override
    public void delete(RoleModuleAction roleModuleAction) {
        RoleModuleActionEntity entity = roleModuleActionMapper.toEntity(roleModuleAction);
        roleModuleActionJpaRepository.delete(entity);
    }

    @Override
    public void deleteById(Long id) {
        roleModuleActionJpaRepository.deleteById(id);
    }

    @Override
    public void deleteByRoleModule(RoleModule roleModule) {
        RoleModuleEntity roleModuleEntity = roleModuleMapper.toEntity(roleModule);
        roleModuleActionJpaRepository.deleteByRoleModule(roleModuleEntity);
    }
    
    @Override
    public List<RoleModuleAction> findByRoleModuleModuleId(Long moduleId) {
        return roleModuleActionJpaRepository.findByRoleModuleModuleId(moduleId).stream()
                .map(roleModuleActionMapper::toDomain)
                .collect(Collectors.toList());
    }
}
