package com.example.lambfinancial.interfaces.mapper;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.interfaces.dto.ActionDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio Action y su DTO.
 * Utiliza MapStruct para generar automáticamente las implementaciones.
 */
@Mapper(componentModel = "spring")
public interface ActionDTOMapper {
    
    ActionDTOMapper INSTANCE = Mappers.getMapper(ActionDTOMapper.class);
    
    /**
     * Convierte de modelo de dominio a DTO
     * 
     * @param action Modelo de dominio
     * @return DTO correspondiente
     */
    ActionDTO toDto(Action action);
    
    /**
     * Convierte de DTO a modelo de dominio
     * 
     * @param actionDTO DTO
     * @return Modelo de dominio correspondiente
     */
    Action toModel(ActionDTO actionDTO);
    
    /**
     * Convierte una lista de modelos de dominio a lista de DTOs
     * 
     * @param actions Lista de modelos de dominio
     * @return Lista de DTOs correspondientes
     */
    List<ActionDTO> toDtoList(List<Action> actions);
    
    /**
     * Convierte una lista de DTOs a lista de modelos de dominio
     * 
     * @param actionDTOs Lista de DTOs
     * @return Lista de modelos de dominio correspondientes
     */
    List<Action> toModelList(List<ActionDTO> actionDTOs);
}
