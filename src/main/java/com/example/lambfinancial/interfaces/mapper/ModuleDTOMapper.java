package com.example.lambfinancial.interfaces.mapper;

import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.interfaces.dto.ModuleDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio Module y su DTO.
 * Utiliza MapStruct para generar automáticamente las implementaciones.
 */
@Mapper(componentModel = "spring")
public interface ModuleDTOMapper {
    
    ModuleDTOMapper INSTANCE = Mappers.getMapper(ModuleDTOMapper.class);
    
    /**
     * Convierte de modelo de dominio a DTO
     * 
     * @param module Modelo de dominio
     * @return DTO correspondiente
     */
    @Mapping(source = "path", target = "path")
    @Mapping(source = "icon", target = "icon")
    @Mapping(source = "order", target = "order")
    @Mapping(source = "visible", target = "visible")
    @Mapping(source = "parent.id", target = "parentId")
    @Mapping(source = "children", target = "children")
    ModuleDTO toDto(Module module);
    
    /**
     * Convierte de DTO a modelo de dominio
     * 
     * @param moduleDTO DTO
     * @return Modelo de dominio correspondiente
     */
    @Mapping(source = "path", target = "path")
    @Mapping(source = "icon", target = "icon")
    @Mapping(source = "order", target = "order")
    @Mapping(source = "visible", target = "visible")
    @Mapping(source = "parentId", target = "parent", qualifiedByName = "parentIdToModule")
    @Mapping(target = "children", ignore = true)
    Module toModel(ModuleDTO moduleDTO);
    
    /**
     * Convierte un ID de módulo padre a un objeto Module
     * 
     * @param parentId ID del módulo padre
     * @return Objeto Module con solo el ID establecido
     */
    @Named("parentIdToModule")
    default Module parentIdToModule(Long parentId) {
        if (parentId == null) {
            return null;
        }
        Module parent = new Module();
        parent.setId(parentId);
        return parent;
    }
    
    /**
     * Convierte una lista de modelos de dominio a lista de DTOs
     * 
     * @param modules Lista de modelos de dominio
     * @return Lista de DTOs correspondiente
     */
    default List<ModuleDTO> toDtoList(List<Module> modules) {
        if (modules == null) {
            return null;
        }
        
        List<ModuleDTO> moduleDTOs = new ArrayList<>();
        for (Module module : modules) {
            moduleDTOs.add(toDto(module));
        }
        
        return moduleDTOs;
    }
    
    /**
     * Convierte una lista de DTOs a lista de modelos de dominio
     * 
     * @param moduleDTOs Lista de DTOs
     * @return Lista de modelos de dominio correspondientes
     */
    default List<Module> toModelList(List<ModuleDTO> moduleDTOs) {
        if (moduleDTOs == null) {
            return null;
        }
        
        List<Module> modules = new ArrayList<>();
        for (ModuleDTO moduleDTO : moduleDTOs) {
            modules.add(toModel(moduleDTO));
        }
        
        return modules;
    }
}
