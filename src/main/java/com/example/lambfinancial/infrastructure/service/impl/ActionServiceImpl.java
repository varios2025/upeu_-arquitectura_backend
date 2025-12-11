package com.example.lambfinancial.infrastructure.service.impl;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.repository.ActionRepository;
import com.example.lambfinancial.domain.service.ActionService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio de dominio para Action.
 * Proporciona la lógica de negocio relacionada con las acciones.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ActionServiceImpl implements ActionService {

    private final ActionRepository actionRepository;

    @Override
    public Optional<Action> findByName(String name) {
        return actionRepository.findByName(name);
    }

    @Override
    public List<Action> findAll() {
        return actionRepository.findAll();
    }

    @Override
    @Transactional
    public Action save(Action action) {
        return actionRepository.save(action);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!actionRepository.findById(id).isPresent()) {
            throw new EntityNotFoundException("Acción no encontrada con id: " + id);
        }
        actionRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Action createAction(Action action) {
        // Verificar si la acción ya existe
        if (actionRepository.findByName(action.getName()).isPresent()) {
            throw new IllegalArgumentException("Ya existe una acción con el nombre " + action.getName());
        }
        
        log.info("Creando nueva acción: {}", action.getName());
        return actionRepository.save(action);
    }

    @Override
    @Transactional
    public Action updateAction(Long id, Action action) {
        // Verificar si la acción existe
        Action existingAction = actionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Acción no encontrada con id: " + id));
        
        // Actualizar campos
        existingAction.setName(action.getName());
        existingAction.setDescription(action.getDescription());
        
        log.info("Actualizando acción con ID {}: {}", id, action.getName());
        return actionRepository.save(existingAction);
    }

    @Override
    public Optional<Action> findById(Long id) {
        return actionRepository.findById(id);
    }
}
