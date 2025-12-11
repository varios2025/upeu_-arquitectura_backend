package com.example.lambfinancial.infrastructure.persistence.mapper;

import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.infrastructure.persistence.entity.ModuleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio Module y la entidad ModuleEntity.
 * Utiliza MapStruct para generar automáticamente el código de mapeo.
 */
@Mapper(componentModel = "spring")
public interface ModuleMapper {
    
    /**
     * Convierte de entidad a modelo de dominio
     * 
     * @param entity Entidad de módulo
     * @return Modelo de dominio de módulo
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "code", target = "code")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "path", target = "path")
    @Mapping(source = "icon", target = "icon")
    @Mapping(source = "order", target = "order")
    @Mapping(source = "visible", target = "visible")
    @Mapping(source = "parent", target = "parent")
    @Mapping(target = "children", ignore = true)
    Module entityToModel(ModuleEntity entity);
    
    /**
     * Convierte de modelo de dominio a entidad
     * 
     * @param model Modelo de dominio de módulo
     * @return Entidad de módulo
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "code", target = "code")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "path", target = "path")
    @Mapping(source = "icon", target = "icon")
    @Mapping(source = "order", target = "order")
    @Mapping(source = "visible", target = "visible")
    @Mapping(source = "parent", target = "parent")
    ModuleEntity modelToEntity(Module model);
    
    /**
     * Convierte una lista de entidades a una lista de modelos de dominio
     * 
     * @param entities Lista de entidades de módulo
     * @return Lista de modelos de dominio de módulo
     */
    List<Module> entitiesToModels(List<ModuleEntity> entities);
    
    /**
     * Convierte una lista de modelos de dominio a una lista de entidades
     * 
     * @param models Lista de modelos de dominio de módulo
     * @return Lista de entidades de módulo
     */
    List<ModuleEntity> modelsToEntities(List<Module> models);
}
