package com.example.lambfinancial.interfaces.mapper;

import com.example.lambfinancial.domain.model.KeycloakUser;
import com.example.lambfinancial.interfaces.dto.KeycloakUserDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio KeycloakUser y su DTO.
 * Utiliza MapStruct para generar automáticamente las implementaciones.
 */
@Mapper(componentModel = "spring")
public interface KeycloakUserDTOMapper {
    
    KeycloakUserDTOMapper INSTANCE = Mappers.getMapper(KeycloakUserDTOMapper.class);
    
    /**
     * Convierte de modelo de dominio a DTO
     * 
     * @param user Modelo de dominio
     * @return DTO correspondiente
     */
    KeycloakUserDTO toDto(KeycloakUser user);
    
    /**
     * Convierte de DTO a modelo de dominio
     * 
     * @param userDTO DTO
     * @return Modelo de dominio correspondiente
     */
    KeycloakUser toModel(KeycloakUserDTO userDTO);
    
    /**
     * Convierte una lista de modelos de dominio a lista de DTOs
     * 
     * @param users Lista de modelos de dominio
     * @return Lista de DTOs correspondientes
     */
    List<KeycloakUserDTO> toDtoList(List<KeycloakUser> users);
    
    /**
     * Convierte una lista de DTOs a lista de modelos de dominio
     * 
     * @param userDTOs Lista de DTOs
     * @return Lista de modelos de dominio correspondientes
     */
    List<KeycloakUser> toModelList(List<KeycloakUserDTO> userDTOs);
}
