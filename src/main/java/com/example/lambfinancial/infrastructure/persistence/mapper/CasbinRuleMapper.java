package com.example.lambfinancial.infrastructure.persistence.mapper;

import com.example.lambfinancial.domain.model.CasbinRule;
import com.example.lambfinancial.infrastructure.persistence.entity.CasbinRuleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio CasbinRule y la entidad CasbinRuleEntity.
 * Utiliza MapStruct para generar automáticamente el código de mapeo.
 */
@Mapper(componentModel = "spring")
public interface CasbinRuleMapper {
    
    CasbinRuleMapper INSTANCE = Mappers.getMapper(CasbinRuleMapper.class);
    
    /**
     * Convierte de entidad a modelo de dominio
     * 
     * @param entity Entidad de regla Casbin
     * @return Modelo de dominio de regla Casbin
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "ptype", target = "ptype")
    @Mapping(source = "v0", target = "v0")
    @Mapping(source = "v1", target = "v1")
    @Mapping(source = "v2", target = "v2")
    @Mapping(source = "v3", target = "v3")
    @Mapping(source = "v4", target = "v4")
    @Mapping(source = "v5", target = "v5")
    CasbinRule entityToModel(CasbinRuleEntity entity);
    
    /**
     * Convierte de modelo de dominio a entidad
     * 
     * @param model Modelo de dominio de regla Casbin
     * @return Entidad de regla Casbin
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "ptype", target = "ptype")
    @Mapping(source = "v0", target = "v0")
    @Mapping(source = "v1", target = "v1")
    @Mapping(source = "v2", target = "v2")
    @Mapping(source = "v3", target = "v3")
    @Mapping(source = "v4", target = "v4")
    @Mapping(source = "v5", target = "v5")
    CasbinRuleEntity modelToEntity(CasbinRule model);
    
    /**
     * Convierte una lista de entidades a una lista de modelos de dominio
     * 
     * @param entities Lista de entidades de regla Casbin
     * @return Lista de modelos de dominio de regla Casbin
     */
    List<CasbinRule> entitiesToModels(List<CasbinRuleEntity> entities);
    
    /**
     * Convierte una lista de modelos de dominio a una lista de entidades
     * 
     * @param models Lista de modelos de dominio de regla Casbin
     * @return Lista de entidades de regla Casbin
     */
    List<CasbinRuleEntity> modelsToEntities(List<CasbinRule> models);
}
