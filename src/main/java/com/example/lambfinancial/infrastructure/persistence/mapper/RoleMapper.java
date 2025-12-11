package com.example.lambfinancial.infrastructure.persistence.mapper;

import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.infrastructure.persistence.entity.RoleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio Role y la entidad RoleEntity.
 * Utiliza MapStruct para generar automáticamente el código de mapeo.
 */
@Mapper(componentModel = "spring")
public interface RoleMapper {
    
    RoleMapper INSTANCE = Mappers.getMapper(RoleMapper.class);
    
    /**
     * Convierte de entidad a modelo de dominio
     * 
     * @param entity Entidad de rol
     * @return Modelo de dominio de rol
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    Role entityToModel(RoleEntity entity);
    
    /**
     * Convierte de modelo de dominio a entidad
     * 
     * @param model Modelo de dominio de rol
     * @return Entidad de rol
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    RoleEntity modelToEntity(Role model);
    
    /**
     * Convierte una lista de entidades a una lista de modelos de dominio
     * 
     * @param entities Lista de entidades de rol
     * @return Lista de modelos de dominio de rol
     */
    List<Role> entitiesToModels(List<RoleEntity> entities);
    
    /**
     * Convierte una lista de modelos de dominio a una lista de entidades
     * 
     * @param models Lista de modelos de dominio de rol
     * @return Lista de entidades de rol
     */
    List<RoleEntity> modelsToEntities(List<Role> models);
}
