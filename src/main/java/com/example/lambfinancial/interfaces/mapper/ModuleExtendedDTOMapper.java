package com.example.lambfinancial.interfaces.mapper;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.interfaces.dto.ActionDTO;
import com.example.lambfinancial.interfaces.dto.ModuleWithActionsDTO;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para convertir entre entidades de dominio y DTOs relacionados con módulos y sus acciones.
 */
@Component
public class ModuleExtendedDTOMapper {

    private final ActionDTOMapper actionDTOMapper;
    
    public ModuleExtendedDTOMapper(ActionDTOMapper actionDTOMapper) {
        this.actionDTOMapper = actionDTOMapper;
    }

    /**
     * Convierte un módulo y sus acciones asociadas a un ModuleWithActionsDTO
     *
     * @param module El módulo
     * @param actions Las acciones asociadas al módulo
     * @return ModuleWithActionsDTO con la información del módulo y sus acciones
     */
    public ModuleWithActionsDTO toModuleWithActionsDTO(Module module, List<Action> actions) {
        if (module == null) {
            return null;
        }
        
        ModuleWithActionsDTO dto = new ModuleWithActionsDTO();
        dto.setId(module.getId());
        dto.setName(module.getName());
        dto.setCode(module.getCode());
        dto.setPath(module.getPath());
        
        if (actions != null && !actions.isEmpty()) {
            dto.setActions(actions.stream()
                    .map(actionDTOMapper::toDto)
                    .collect(Collectors.toList()));
        }
        
        return dto;
    }

    /**
     * Convierte una lista de módulos y sus acciones a una lista de DTOs
     *
     * @param modules Lista de módulos
     * @param actionsMap Mapa de IDs de módulos a listas de acciones
     * @return Lista de ModuleWithActionsDTO
     */
    public List<ModuleWithActionsDTO> toModuleWithActionsDTOList(List<Module> modules, java.util.Map<Long, List<Action>> actionsMap) {
        if (modules == null) {
            return java.util.Collections.emptyList();
        }
        
        return modules.stream()
                .map(module -> toModuleWithActionsDTO(module, actionsMap.getOrDefault(module.getId(), java.util.Collections.emptyList())))
                .collect(Collectors.toList());
    }
}
