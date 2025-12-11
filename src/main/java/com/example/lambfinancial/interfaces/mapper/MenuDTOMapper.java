package com.example.lambfinancial.interfaces.mapper;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.Menu;
import com.example.lambfinancial.interfaces.dto.MenuDTO;
import org.mapstruct.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para convertir entre el modelo de dominio Menu y el DTO MenuDTO.
 * Utiliza MapStruct para generar automáticamente el código de mapeo.
 */
@Mapper(componentModel = "spring", 
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        uses = {ActionDTOMapper.class})
public interface MenuDTOMapper {
    
    /**
     * Convierte un modelo de dominio Menu a un DTO MenuDTO.
     * 
     * @param domain El modelo de dominio Menu a convertir
     * @return El DTO MenuDTO resultante
     */
    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "actionIds", expression = "java(mapActionIds(domain.getActions()))")
    MenuDTO toDto(Menu domain);
    
    /**
     * Convierte un DTO MenuDTO a un modelo de dominio Menu.
     * 
     * @param dto El DTO MenuDTO a convertir
     * @return El modelo de dominio Menu resultante
     */
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "actions", ignore = true)
    Menu toDomain(MenuDTO dto);
    
    /**
     * Convierte una lista de modelos de dominio Menu a una lista de DTOs MenuDTO.
     * 
     * @param domains La lista de modelos de dominio Menu a convertir
     * @return La lista de DTOs MenuDTO resultante
     */
    List<MenuDTO> toDtoList(List<Menu> domains);
    
    /**
     * Convierte una lista de DTOs MenuDTO a una lista de modelos de dominio Menu.
     * 
     * @param dtos La lista de DTOs MenuDTO a convertir
     * @return La lista de modelos de dominio Menu resultante
     */
    List<Menu> toDomainList(List<MenuDTO> dtos);
    
    /**
     * Actualiza un modelo de dominio Menu existente con los datos de un DTO MenuDTO.
     * 
     * @param dto El DTO MenuDTO con los datos actualizados
     * @param domain El modelo de dominio Menu a actualizar
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "actions", ignore = true)
    @Mapping(target = "children", ignore = true)
    void updateDomainFromDto(MenuDTO dto, @MappingTarget Menu domain);
    
    /**
     * Método auxiliar para mapear las acciones a sus IDs.
     * 
     * @param actions Lista de acciones
     * @return Lista de IDs de acciones
     */
    default List<Long> mapActionIds(List<Action> actions) {
        if (actions == null) {
            return null;
        }
        return actions.stream()
                .map(Action::getId)
                .collect(Collectors.toList());
    }
}
