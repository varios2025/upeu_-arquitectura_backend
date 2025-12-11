package com.example.lambfinancial.infrastructure.persistence.mapper;

import com.example.lambfinancial.domain.model.Document;
import com.example.lambfinancial.infrastructure.persistence.entity.DocumentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio Document y la entidad DocumentEntity.
 * Utiliza MapStruct para generar automáticamente el código de mapeo.
 */
@Mapper(componentModel = "spring")
public interface DocumentMapper {
    
    DocumentMapper INSTANCE = Mappers.getMapper(DocumentMapper.class);
    
    /**
     * Convierte de entidad a modelo de dominio
     * 
     * @param entity Entidad de documento
     * @return Modelo de dominio de documento
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "contentType", target = "contentType")
    @Mapping(source = "path", target = "path")
    @Mapping(source = "size", target = "size")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "updatedAt", target = "updatedAt")
    @Mapping(source = "createdBy", target = "createdBy")
    @Mapping(source = "updatedBy", target = "updatedBy")
    @Mapping(source = "content", target = "content")
    Document entityToModel(DocumentEntity entity);
    
    /**
     * Convierte de modelo de dominio a entidad
     * 
     * @param model Modelo de dominio de documento
     * @return Entidad de documento
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "contentType", target = "contentType")
    @Mapping(source = "path", target = "path")
    @Mapping(source = "size", target = "size")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "updatedAt", target = "updatedAt")
    @Mapping(source = "createdBy", target = "createdBy")
    @Mapping(source = "updatedBy", target = "updatedBy")
    @Mapping(source = "content", target = "content")
    DocumentEntity modelToEntity(Document model);
    
    /**
     * Convierte una lista de entidades a una lista de modelos de dominio
     * 
     * @param entities Lista de entidades de documento
     * @return Lista de modelos de dominio de documento
     */
    List<Document> entitiesToModels(List<DocumentEntity> entities);
    
    /**
     * Convierte una lista de modelos de dominio a una lista de entidades
     * 
     * @param models Lista de modelos de dominio de documento
     * @return Lista de entidades de documento
     */
    List<DocumentEntity> modelsToEntities(List<Document> models);
}
