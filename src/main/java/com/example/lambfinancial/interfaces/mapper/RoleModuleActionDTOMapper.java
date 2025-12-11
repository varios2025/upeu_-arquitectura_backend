package com.example.lambfinancial.interfaces.mapper;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.model.RoleModuleAction;
import com.example.lambfinancial.interfaces.dto.RoleModuleActionDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio RoleModuleAction y su DTO.
 * Utiliza MapStruct para generar automáticamente las implementaciones de mapeo.
 */
@Mapper(componentModel = "spring")
public interface RoleModuleActionDTOMapper {
    
    RoleModuleActionDTOMapper INSTANCE = Mappers.getMapper(RoleModuleActionDTOMapper.class);
    
    /**
     * Convierte un modelo de dominio RoleModuleAction a su DTO correspondiente.
     * 
     * @param roleModuleAction Modelo de dominio a convertir
     * @return DTO con los datos del modelo
     */
    @Mapping(source = "roleModule.id", target = "roleModuleId")
    @Mapping(source = "roleModule", target = "roleModuleName", qualifiedByName = "getRoleModuleName")
    @Mapping(source = "action.id", target = "actionId")
    @Mapping(source = "action.name", target = "actionName")
    RoleModuleActionDTO toDTO(RoleModuleAction roleModuleAction);
    
    /**
     * Método auxiliar para obtener el nombre del módulo a partir del roleModule.
     */
    @Named("getRoleModuleName")
    default String getRoleModuleName(RoleModule roleModule) {
        if (roleModule != null && roleModule.getModule() != null) {
            return roleModule.getModule().getName();
        }
        return null;
    }
    
    /**
     * Convierte una lista de modelos de dominio RoleModuleAction a una lista de DTOs.
     * 
     * @param roleModuleActions Lista de modelos de dominio a convertir
     * @return Lista de DTOs con los datos de los modelos
     */
    List<RoleModuleActionDTO> toDTOList(List<RoleModuleAction> roleModuleActions);
    
    /**
     * Convierte un DTO de RoleModuleAction a su modelo de dominio correspondiente.
     * 
     * @param dto DTO a convertir
     * @return Modelo de dominio con los datos del DTO
     */
    @Mapping(target = "roleModule", ignore = true)
    @Mapping(target = "action", ignore = true)
    RoleModuleAction toModel(RoleModuleActionDTO dto);
}
