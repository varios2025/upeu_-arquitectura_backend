package com.example.lambfinancial.infrastructure.service.impl;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.model.RoleModuleAction;
import com.example.lambfinancial.domain.repository.RoleModuleActionRepository;
import com.example.lambfinancial.domain.service.RoleModuleActionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio para operaciones relacionadas con las asignaciones de acciones a rol-módulos.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RoleModuleActionServiceImpl implements RoleModuleActionService {

    private final RoleModuleActionRepository roleModuleActionRepository;

    @Override
    @Transactional
    public RoleModuleAction assignActionToRoleModule(RoleModuleAction roleModuleAction) {
        log.info("Asignando acción {} al rol-módulo {}", 
                roleModuleAction.getAction().getName(), 
                roleModuleAction.getRoleModule().getId());
        
        // Verificar si ya existe la asignación
        Optional<RoleModuleAction> existingAssignment = roleModuleActionRepository.findByRoleModuleAndAction(
                roleModuleAction.getRoleModule(), 
                roleModuleAction.getAction());
        
        if (existingAssignment.isPresent()) {
            log.info("La acción ya está asignada al rol-módulo");
            return existingAssignment.get();
        }
        
        return roleModuleActionRepository.save(roleModuleAction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleModuleAction> getAllRoleModuleActions() {
        log.info("Obteniendo todas las asignaciones de acciones a rol-módulos");
        return roleModuleActionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RoleModuleAction> getRoleModuleActionById(Long id) {
        log.info("Buscando asignación con ID: {}", id);
        return roleModuleActionRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleModuleAction> getActionsByRoleModule(RoleModule roleModule) {
        log.info("Obteniendo acciones asignadas al rol-módulo con ID: {}", roleModule.getId());
        return roleModuleActionRepository.findByRoleModule(roleModule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleModuleAction> getRoleModulesByAction(Action action) {
        log.info("Obteniendo rol-módulos asignados a la acción: {}", action.getName());
        return roleModuleActionRepository.findByAction(action);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isActionAssignedToRoleModule(RoleModule roleModule, Action action) {
        log.info("Verificando si la acción {} está asignada al rol-módulo {}", 
                action.getName(), roleModule.getId());
        return roleModuleActionRepository.findByRoleModuleAndAction(roleModule, action).isPresent();
    }

    @Override
    @Transactional
    public void removeRoleModuleAction(RoleModuleAction roleModuleAction) {
        log.info("Eliminando asignación de acción {} del rol-módulo {}", 
                roleModuleAction.getAction().getName(), 
                roleModuleAction.getRoleModule().getId());
        roleModuleActionRepository.delete(roleModuleAction);
    }

    @Override
    @Transactional
    public void removeRoleModuleActionById(Long id) {
        log.info("Eliminando asignación con ID: {}", id);
        roleModuleActionRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void removeAllActionsFromRoleModule(RoleModule roleModule) {
        log.info("Eliminando todas las acciones asignadas al rol-módulo con ID: {}", roleModule.getId());
        roleModuleActionRepository.deleteByRoleModule(roleModule);
    }
}
