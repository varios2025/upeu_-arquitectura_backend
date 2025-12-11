package com.example.lambfinancial.interfaces.mapper;

import com.example.lambfinancial.domain.model.Document;
import com.example.lambfinancial.interfaces.dto.DocumentDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio Document y su DTO.
 * Utiliza MapStruct para generar automáticamente las implementaciones.
 */
@Mapper(componentModel = "spring")
public interface DocumentDTOMapper {
    
    DocumentDTOMapper INSTANCE = Mappers.getMapper(DocumentDTOMapper.class);
    
    /**
     * Convierte de modelo de dominio a DTO
     * 
     * @param document Modelo de dominio
     * @return DTO correspondiente
     */
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "contentType", source = "contentType")
    @Mapping(target = "path", source = "path")
    @Mapping(target = "size", source = "size")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    @Mapping(target = "createdBy", source = "createdBy")
    @Mapping(target = "updatedBy", source = "updatedBy")
    // No mapeamos el contenido para evitar transferencias innecesarias de datos
    DocumentDTO toDto(Document document);
    
    /**
     * Convierte de DTO a modelo de dominio
     * 
     * @param documentDTO DTO
     * @return Modelo de dominio correspondiente
     */
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "contentType", source = "contentType")
    @Mapping(target = "path", source = "path")
    @Mapping(target = "size", source = "size")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    @Mapping(target = "createdBy", source = "createdBy")
    @Mapping(target = "updatedBy", source = "updatedBy")
    @Mapping(target = "content", ignore = true) // No mapeamos el contenido desde el DTO
    Document toModel(DocumentDTO documentDTO);
    
    /**
     * Convierte una lista de modelos de dominio a lista de DTOs
     * 
     * @param documents Lista de modelos de dominio
     * @return Lista de DTOs correspondientes
     */
    List<DocumentDTO> toDtoList(List<Document> documents);
    
    /**
     * Convierte una lista de DTOs a lista de modelos de dominio
     * 
     * @param documentDTOs Lista de DTOs
     * @return Lista de modelos de dominio correspondientes
     */
    List<Document> toModelList(List<DocumentDTO> documentDTOs);
}
