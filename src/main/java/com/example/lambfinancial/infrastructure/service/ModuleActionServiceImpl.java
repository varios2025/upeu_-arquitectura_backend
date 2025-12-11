package com.example.lambfinancial.infrastructure.service;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.ModuleAction;
import com.example.lambfinancial.domain.repository.ModuleActionRepository;
import com.example.lambfinancial.domain.service.ModuleActionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de ModuleAction.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ModuleActionServiceImpl implements ModuleActionService {

    private final ModuleActionRepository moduleActionRepository;

    @Override
    @Transactional
    public ModuleAction assignActionToModule(ModuleAction moduleAction) {
        log.info("Asignando acción {} al módulo {}", moduleAction.getAction().getId(), moduleAction.getModule().getId());
        return moduleActionRepository.save(moduleAction);
    }

    @Override
    public Optional<ModuleAction> findById(Long id) {
        log.info("Buscando ModuleAction con ID: {}", id);
        return moduleActionRepository.findById(id);
    }

    @Override
    public List<Action> getActionsByModuleId(Long moduleId) {
        log.info("Obteniendo acciones para el módulo con ID: {}", moduleId);
        return moduleActionRepository.findByModuleId(moduleId).stream()
                .map(ModuleAction::getAction)
                .collect(Collectors.toList());
    }

    @Override
    public List<ModuleAction> getModuleActionsByModuleId(Long moduleId) {
        log.info("Obteniendo relaciones ModuleAction para el módulo con ID: {}", moduleId);
        return moduleActionRepository.findByModuleId(moduleId);
    }

    @Override
    @Transactional
    public boolean removeActionFromModule(Long moduleId, Long actionId) {
        log.info("Eliminando asignación de la acción {} al módulo {}", actionId, moduleId);
        if (moduleActionRepository.existsByModuleIdAndActionId(moduleId, actionId)) {
            List<ModuleAction> moduleActions = moduleActionRepository.findByModuleId(moduleId).stream()
                    .filter(ma -> ma.getAction().getId().equals(actionId))
                    .collect(Collectors.toList());
            
            if (!moduleActions.isEmpty()) {
                moduleActionRepository.deleteById(moduleActions.get(0).getId());
                return true;
            }
        }
        return false;
    }

    @Override
    @Transactional
    public void removeModuleAction(ModuleAction moduleAction) {
        log.info("Eliminando ModuleAction con ID: {}", moduleAction.getId());
        moduleActionRepository.deleteById(moduleAction.getId());
    }

    @Override
    public boolean isActionAssignedToModule(Module module, Action action) {
        log.info("Verificando si la acción {} está asignada al módulo {}", action.getId(), module.getId());
        return moduleActionRepository.existsByModuleIdAndActionId(module.getId(), action.getId());
    }
}
