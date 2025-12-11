package com.example.lambfinancial.interfaces.mapper;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.model.RoleModuleAction;
import com.example.lambfinancial.interfaces.dto.ActionDTO;
import com.example.lambfinancial.interfaces.dto.RoleWithModuleCountDTO;
import com.example.lambfinancial.interfaces.dto.RoleWithModulesAndActionsDTO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Mapper para convertir entre entidades de dominio y DTOs relacionados con roles y sus módulos/acciones.
 */
@Component
public class RoleExtendedDTOMapper {

    private final ActionDTOMapper actionDTOMapper;
    
    public RoleExtendedDTOMapper(ActionDTOMapper actionDTOMapper) {
        this.actionDTOMapper = actionDTOMapper;
    }

    /**
     * Convierte una entidad Role y un conteo de módulos a RoleWithModuleCountDTO
     *
     * @param role La entidad Role
     * @param moduleCount El número de módulos asignados al rol
     * @return RoleWithModuleCountDTO con la información del rol y el conteo de módulos
     */
    public RoleWithModuleCountDTO toRoleWithModuleCountDTO(Role role, int moduleCount) {
        if (role == null) {
            return null;
        }
        
        RoleWithModuleCountDTO dto = new RoleWithModuleCountDTO();
        dto.setId(role.getId());
        dto.setName(role.getName());
        dto.setDescription(role.getDescription());
        dto.setModuleCount(moduleCount);
        return dto;
    }

    /**
     * Convierte una lista de roles y sus conteos de módulos a una lista de DTOs
     *
     * @param roles Lista de entidades Role
     * @param moduleCounts Mapa de IDs de roles a conteos de módulos
     * @return Lista de RoleWithModuleCountDTO
     */
    public List<RoleWithModuleCountDTO> toRoleWithModuleCountDTOList(List<Role> roles, Map<Long, Integer> moduleCounts) {
        if (roles == null) {
            return new ArrayList<>();
        }
        
        return roles.stream()
                .map(role -> toRoleWithModuleCountDTO(role, moduleCounts.getOrDefault(role.getId(), 0)))
                .collect(Collectors.toList());
    }

    /**
     * Convierte una entidad Role, sus módulos asignados y acciones a un RoleWithModulesAndActionsDTO
     *
     * @param role La entidad Role
     * @param roleModules Lista de RoleModule asignados a este rol
     * @param roleModuleActionsMap Mapa de IDs de RoleModule a listas de RoleModuleAction
     * @return RoleWithModulesAndActionsDTO con la jerarquía completa
     */
    public RoleWithModulesAndActionsDTO toRoleWithModulesAndActionsDTO(
            Role role,
            List<RoleModule> roleModules,
            Map<Long, List<RoleModuleAction>> roleModuleActionsMap) {
        
        if (role == null) {
            return null;
        }
        
        RoleWithModulesAndActionsDTO dto = new RoleWithModulesAndActionsDTO();
        dto.setId(role.getId());
        dto.setName(role.getName());
        dto.setDescription(role.getDescription());
        
        // Convertir los módulos con sus acciones
        List<RoleWithModulesAndActionsDTO.ModuleWithActionsDTO> moduleDTOs = new ArrayList<>();
        for (RoleModule roleModule : roleModules) {
            Module module = roleModule.getModule();
            
            RoleWithModulesAndActionsDTO.ModuleWithActionsDTO moduleDTO = 
                    new RoleWithModulesAndActionsDTO.ModuleWithActionsDTO();
            moduleDTO.setId(module.getId());
            moduleDTO.setName(module.getName());
            moduleDTO.setCode(module.getCode());
            moduleDTO.setPath(module.getPath());
            moduleDTO.setRoleModuleId(roleModule.getId());
            moduleDTO.setAssigned(true); // Si existe un roleModule, está asignado
            
            // Obtener y convertir las acciones para este módulo
            List<RoleModuleAction> roleModuleActions = roleModuleActionsMap.getOrDefault(roleModule.getId(), new ArrayList<>());
            List<ActionDTO> actionDTOs = roleModuleActions.stream()
                    .map(rma -> {
                        ActionDTO actionDTO = actionDTOMapper.toDto(rma.getAction());
                        actionDTO.setModuleRoleActionId(rma.getId());
                        actionDTO.setAssigned(true); // Si existe un rma, está asignada
                        return actionDTO;
                    })
                    .collect(Collectors.toList());
            
            moduleDTO.setActions(actionDTOs);
            moduleDTOs.add(moduleDTO);
        }
        
        dto.setModules(moduleDTOs);
        return dto;
    }
}
