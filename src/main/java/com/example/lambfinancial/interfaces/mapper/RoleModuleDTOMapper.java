package com.example.lambfinancial.interfaces.mapper;

import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.repository.ModuleRepository;
import com.example.lambfinancial.domain.repository.RoleRepository;
import com.example.lambfinancial.interfaces.dto.RoleModuleDTO;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio RoleModule y el DTO RoleModuleDTO.
 * Utiliza MapStruct para generar automáticamente el código de mapeo.
 */
@Mapper(componentModel = "spring", 
        injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public abstract class RoleModuleDTOMapper {
    
    @Autowired
    protected RoleRepository roleRepository;
    
    @Autowired
    protected ModuleRepository moduleRepository;
    
    /**
     * Convierte un modelo de dominio RoleModule a un DTO RoleModuleDTO.
     * 
     * @param domain El modelo de dominio RoleModule a convertir
     * @return El DTO RoleModuleDTO resultante
     */
    @Mapping(target = "roleId", source = "role.id")
    @Mapping(target = "moduleId", source = "module.id")
    public abstract RoleModuleDTO toDto(RoleModule domain);
    
    /**
     * Convierte un DTO RoleModuleDTO a un modelo de dominio RoleModule.
     * 
     * @param dto El DTO RoleModuleDTO a convertir
     * @return El modelo de dominio RoleModule resultante
     */
    @Mapping(target = "role", expression = "java(roleRepository.findById(dto.getRoleId()).orElse(null))")
    @Mapping(target = "module", expression = "java(moduleRepository.findById(dto.getModuleId()).orElse(null))")
    public abstract RoleModule toDomain(RoleModuleDTO dto);
    
    /**
     * Convierte una lista de modelos de dominio RoleModule a una lista de DTOs RoleModuleDTO.
     * 
     * @param domains La lista de modelos de dominio RoleModule a convertir
     * @return La lista de DTOs RoleModuleDTO resultante
     */
    public abstract List<RoleModuleDTO> toDtoList(List<RoleModule> domains);
    
    /**
     * Convierte una lista de DTOs RoleModuleDTO a una lista de modelos de dominio RoleModule.
     * 
     * @param dtos La lista de DTOs RoleModuleDTO a convertir
     * @return La lista de modelos de dominio RoleModule resultante
     */
    public abstract List<RoleModule> toDomainList(List<RoleModuleDTO> dtos);
    
    /**
     * Actualiza un modelo de dominio RoleModule existente con los datos de un DTO RoleModuleDTO.
     * 
     * @param dto El DTO RoleModuleDTO con los datos actualizados
     * @param domain El modelo de dominio RoleModule a actualizar
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", expression = "java(roleRepository.findById(dto.getRoleId()).orElse(domain.getRole()))")
    @Mapping(target = "module", expression = "java(moduleRepository.findById(dto.getModuleId()).orElse(domain.getModule()))")
    public abstract void updateDomainFromDto(RoleModuleDTO dto, @MappingTarget RoleModule domain);
}
