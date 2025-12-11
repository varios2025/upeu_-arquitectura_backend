package com.example.lambfinancial.interfaces.mapper;

import com.example.lambfinancial.domain.model.KeycloakToken;
import com.example.lambfinancial.interfaces.dto.KeycloakTokenDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * Mapper para convertir entre el modelo de dominio KeycloakToken y su DTO.
 * Utiliza MapStruct para generar automáticamente las implementaciones.
 */
@Mapper(componentModel = "spring")
public interface KeycloakTokenDTOMapper {
    
    KeycloakTokenDTOMapper INSTANCE = Mappers.getMapper(KeycloakTokenDTOMapper.class);
    
    /**
     * Convierte de modelo de dominio a DTO
     * 
     * @param token Modelo de dominio
     * @return DTO correspondiente
     */
    KeycloakTokenDTO toDto(KeycloakToken token);
    
    /**
     * Convierte de DTO a modelo de dominio
     * 
     * @param tokenDTO DTO
     * @return Modelo de dominio correspondiente
     */
    KeycloakToken toModel(KeycloakTokenDTO tokenDTO);
}
