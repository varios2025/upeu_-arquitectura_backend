package com.example.lambfinancial.infrastructure.persistence.mapper;

import com.example.lambfinancial.domain.model.RoleModuleAction;
import com.example.lambfinancial.infrastructure.persistence.entity.RoleModuleActionEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Mapper para convertir entre el modelo de dominio RoleModuleAction y la entidad JPA RoleModuleActionEntity.
 */
@Component
@RequiredArgsConstructor
public class RoleModuleActionMapper {

    private final RoleModuleMapper roleModuleMapper;
    private final ActionMapper actionMapper;

    /**
     * Convierte una entidad JPA a un modelo de dominio.
     * 
     * @param entity La entidad JPA
     * @return El modelo de dominio
     */
    public RoleModuleAction toDomain(RoleModuleActionEntity entity) {
        if (entity == null) {
            return null;
        }
        RoleModuleAction roleModuleAction = new RoleModuleAction();
        roleModuleAction.setId(entity.getId());
        roleModuleAction.setRoleModule(roleModuleMapper.toDomain(entity.getRoleModule()));
        roleModuleAction.setAction(actionMapper.entityToModel(entity.getAction()));
        return roleModuleAction;
    }

    /**
     * Convierte un modelo de dominio a una entidad JPA.
     * 
     * @param domain El modelo de dominio
     * @return La entidad JPA
     */
    public RoleModuleActionEntity toEntity(RoleModuleAction domain) {
        if (domain == null) {
            return null;
        }
        RoleModuleActionEntity roleModuleActionEntity = new RoleModuleActionEntity();
        roleModuleActionEntity.setId(domain.getId());
        roleModuleActionEntity.setRoleModule(roleModuleMapper.toEntity(domain.getRoleModule()));
        roleModuleActionEntity.setAction(actionMapper.modelToEntity(domain.getAction()));
        return roleModuleActionEntity;
    }
}
