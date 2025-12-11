package com.example.lambfinancial.infrastructure.persistence.mapper;

import com.example.lambfinancial.domain.model.ModuleAction;
import com.example.lambfinancial.infrastructure.persistence.entity.ModuleActionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio ModuleAction y la entidad ModuleActionEntity.
 * Utiliza MapStruct para generar automáticamente el código de mapeo.
 */
@Mapper(componentModel = "spring", uses = {ModuleMapper.class, ActionMapper.class})
public interface ModuleActionMapper {
    
    /**
     * Convierte de entidad a modelo de dominio
     * 
     * @param entity Entidad de ModuleAction
     * @return Modelo de dominio de ModuleAction
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "module", target = "module")
    @Mapping(source = "action", target = "action")
    ModuleAction entityToModel(ModuleActionEntity entity);
    
    /**
     * Convierte de modelo de dominio a entidad
     * 
     * @param model Modelo de dominio de ModuleAction
     * @return Entidad de ModuleAction
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "module", target = "module")
    @Mapping(source = "action", target = "action")
    ModuleActionEntity modelToEntity(ModuleAction model);
    
    /**
     * Convierte una lista de entidades a una lista de modelos de dominio
     * 
     * @param entities Lista de entidades de ModuleAction
     * @return Lista de modelos de dominio de ModuleAction
     */
    List<ModuleAction> entitiesToModels(List<ModuleActionEntity> entities);
    
    /**
     * Convierte una lista de modelos de dominio a una lista de entidades
     * 
     * @param models Lista de modelos de dominio de ModuleAction
     * @return Lista de entidades de ModuleAction
     */
    List<ModuleActionEntity> modelsToEntities(List<ModuleAction> models);
}
