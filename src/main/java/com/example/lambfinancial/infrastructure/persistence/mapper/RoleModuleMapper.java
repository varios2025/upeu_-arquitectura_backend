package com.example.lambfinancial.infrastructure.persistence.mapper;

import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.infrastructure.persistence.entity.RoleModuleEntity;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio RoleModule y la entidad RoleModuleEntity.
 * Utiliza MapStruct para generar automáticamente el código de mapeo.
 */
@Mapper(componentModel = "spring", 
        uses = {RoleMapper.class, ModuleMapper.class},
        injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface RoleModuleMapper {
    
    /**
     * Convierte una entidad RoleModuleEntity a un modelo de dominio RoleModule.
     * 
     * @param entity La entidad RoleModuleEntity a convertir
     * @return El modelo de dominio RoleModule resultante
     */
    RoleModule toDomain(RoleModuleEntity entity);
    
    /**
     * Convierte un modelo de dominio RoleModule a una entidad RoleModuleEntity.
     * 
     * @param domain El modelo de dominio RoleModule a convertir
     * @return La entidad RoleModuleEntity resultante
     */
    RoleModuleEntity toEntity(RoleModule domain);
    
    /**
     * Convierte una lista de entidades RoleModuleEntity a una lista de modelos de dominio RoleModule.
     * 
     * @param entities La lista de entidades RoleModuleEntity a convertir
     * @return La lista de modelos de dominio RoleModule resultante
     */
    List<RoleModule> toDomainList(List<RoleModuleEntity> entities);
    
    /**
     * Convierte una lista de modelos de dominio RoleModule a una lista de entidades RoleModuleEntity.
     * 
     * @param domains La lista de modelos de dominio RoleModule a convertir
     * @return La lista de entidades RoleModuleEntity resultante
     */
    List<RoleModuleEntity> toEntityList(List<RoleModule> domains);
    
    /**
     * Actualiza una entidad RoleModuleEntity existente con los datos de un modelo de dominio RoleModule.
     * 
     * @param domain El modelo de dominio RoleModule con los datos actualizados
     * @param entity La entidad RoleModuleEntity a actualizar
     */
    @Mapping(target = "id", ignore = true)
    void updateEntityFromDomain(RoleModule domain, @MappingTarget RoleModuleEntity entity);
}
