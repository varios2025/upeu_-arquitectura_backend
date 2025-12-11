package com.example.lambfinancial.infrastructure.persistence.mapper;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.infrastructure.persistence.entity.ActionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio Action y la entidad ActionEntity.
 * Utiliza MapStruct para generar automáticamente el código de mapeo.
 */
@Mapper(componentModel = "spring")
public interface ActionMapper {
    
    ActionMapper INSTANCE = Mappers.getMapper(ActionMapper.class);
    
    /**
     * Convierte de entidad a modelo de dominio
     * 
     * @param entity Entidad de acción
     * @return Modelo de dominio de acción
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    Action entityToModel(ActionEntity entity);
    
    /**
     * Convierte de modelo de dominio a entidad
     * 
     * @param model Modelo de dominio de acción
     * @return Entidad de acción
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    ActionEntity modelToEntity(Action model);
    
    /**
     * Convierte una lista de entidades a una lista de modelos de dominio
     * 
     * @param entities Lista de entidades de acción
     * @return Lista de modelos de dominio de acción
     */
    List<Action> entitiesToModels(List<ActionEntity> entities);
    
    /**
     * Convierte una lista de modelos de dominio a una lista de entidades
     * 
     * @param models Lista de modelos de dominio de acción
     * @return Lista de entidades de acción
     */
    List<ActionEntity> modelsToEntities(List<Action> models);
}
