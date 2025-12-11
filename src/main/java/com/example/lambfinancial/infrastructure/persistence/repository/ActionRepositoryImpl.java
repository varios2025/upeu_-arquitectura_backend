package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.repository.ActionRepository;
import com.example.lambfinancial.infrastructure.persistence.entity.ActionEntity;
import com.example.lambfinancial.infrastructure.persistence.mapper.ActionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio de dominio para Action.
 * Actúa como un adaptador entre el dominio y la infraestructura de persistencia.
 */
@Repository
@RequiredArgsConstructor
public class ActionRepositoryImpl implements ActionRepository {

    private final ActionJpaRepository actionJpaRepository;
    private final ActionMapper actionMapper;

    @Override
    public Optional<Action> findByName(String name) {
        return actionJpaRepository.findByName(name)
                .map(actionMapper::entityToModel);
    }

    @Override
    public List<Action> findAll() {
        return actionMapper.entitiesToModels(actionJpaRepository.findAll());
    }

    @Override
    public Action save(Action action) {
        ActionEntity actionEntity = actionMapper.modelToEntity(action);
        ActionEntity savedEntity = actionJpaRepository.save(actionEntity);
        return actionMapper.entityToModel(savedEntity);
    }

    @Override
    public void deleteById(Long id) {
        actionJpaRepository.deleteById(id);
    }

    @Override
    public Optional<Action> findById(Long id) {
        return actionJpaRepository.findById(id)
                .map(actionMapper::entityToModel);
    }
}
