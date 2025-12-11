package com.example.lambfinancial.interfaces.mapper;

import com.example.lambfinancial.domain.model.CasbinRule;
import com.example.lambfinancial.interfaces.dto.CasbinRuleDTO;
import com.example.lambfinancial.interfaces.dto.PolicyDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio CasbinRule y sus DTOs.
 * Utiliza MapStruct para generar automáticamente las implementaciones.
 */
@Mapper(componentModel = "spring")
public interface CasbinRuleDTOMapper {
    
    CasbinRuleDTOMapper INSTANCE = Mappers.getMapper(CasbinRuleDTOMapper.class);
    
    /**
     * Convierte de modelo de dominio a DTO
     * 
     * @param casbinRule Modelo de dominio
     * @return DTO correspondiente
     */
    CasbinRuleDTO toDto(CasbinRule casbinRule);
    
    /**
     * Convierte de DTO a modelo de dominio
     * 
     * @param casbinRuleDTO DTO
     * @return Modelo de dominio correspondiente
     */
    CasbinRule toModel(CasbinRuleDTO casbinRuleDTO);
    
    /**
     * Convierte una lista de modelos de dominio a lista de DTOs
     * 
     * @param casbinRules Lista de modelos de dominio
     * @return Lista de DTOs correspondientes
     */
    List<CasbinRuleDTO> toDtoList(List<CasbinRule> casbinRules);
    
    /**
     * Convierte una lista de DTOs a lista de modelos de dominio
     * 
     * @param casbinRuleDTOs Lista de DTOs
     * @return Lista de modelos de dominio correspondientes
     */
    List<CasbinRule> toModelList(List<CasbinRuleDTO> casbinRuleDTOs);
    
    /**
     * Convierte de PolicyDTO a modelo de dominio CasbinRule
     * 
     * @param policyDTO DTO de política
     * @return Modelo de dominio CasbinRule
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ptype", constant = "p")
    @Mapping(target = "v0", source = "subject")
    @Mapping(target = "v1", source = "resource")
    @Mapping(target = "v2", source = "action")
    @Mapping(target = "v3", ignore = true)
    @Mapping(target = "v4", ignore = true)
    @Mapping(target = "v5", ignore = true)
    CasbinRule policyToModel(PolicyDTO policyDTO);
    
    /**
     * Convierte de modelo de dominio CasbinRule a PolicyDTO
     * 
     * @param casbinRule Modelo de dominio
     * @return DTO de política
     */
    @Mapping(target = "subject", source = "v0")
    @Mapping(target = "resource", source = "v1")
    @Mapping(target = "action", source = "v2")
    PolicyDTO modelToPolicy(CasbinRule casbinRule);
    
    /**
     * Convierte una lista de modelos de dominio CasbinRule a lista de PolicyDTO
     * 
     * @param casbinRules Lista de modelos de dominio
     * @return Lista de DTOs de política
     */
    List<PolicyDTO> modelToPolicyList(List<CasbinRule> casbinRules);
}
