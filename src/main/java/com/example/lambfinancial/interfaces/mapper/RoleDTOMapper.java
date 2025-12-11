package com.example.lambfinancial.interfaces.mapper;

import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.interfaces.dto.RoleDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio Role y su DTO.
 * Utiliza MapStruct para generar automáticamente las implementaciones.
 */
@Mapper(componentModel = "spring")
public interface RoleDTOMapper {
    
    RoleDTOMapper INSTANCE = Mappers.getMapper(RoleDTOMapper.class);
    
    /**
     * Convierte de modelo de dominio a DTO
     * 
     * @param role Modelo de dominio
     * @return DTO correspondiente
     */
    RoleDTO toDto(Role role);
    
    /**
     * Convierte de DTO a modelo de dominio
     * 
     * @param roleDTO DTO
     * @return Modelo de dominio correspondiente
     */
    Role toModel(RoleDTO roleDTO);
    
    /**
     * Convierte una lista de modelos de dominio a lista de DTOs
     * 
     * @param roles Lista de modelos de dominio
     * @return Lista de DTOs correspondientes
     */
    List<RoleDTO> toDtoList(List<Role> roles);
    
    /**
     * Convierte una lista de DTOs a lista de modelos de dominio
     * 
     * @param roleDTOs Lista de DTOs
     * @return Lista de modelos de dominio correspondientes
     */
    List<Role> toModelList(List<RoleDTO> roleDTOs);
}
