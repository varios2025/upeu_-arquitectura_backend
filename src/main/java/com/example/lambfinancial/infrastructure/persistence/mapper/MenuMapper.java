package com.example.lambfinancial.infrastructure.persistence.mapper;

import com.example.lambfinancial.domain.model.Menu;
import com.example.lambfinancial.infrastructure.persistence.entity.MenuEntity;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper para convertir entre el modelo de dominio Menu y la entidad MenuEntity.
 * Utiliza MapStruct para generar automáticamente el código de mapeo.
 */
@Mapper(componentModel = "spring", 
        uses = {ActionMapper.class},
        injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface MenuMapper {
    
    /**
     * Convierte una entidad MenuEntity a un modelo de dominio Menu.
     * 
     * @param entity La entidad MenuEntity a convertir
     * @return El modelo de dominio Menu resultante
     */
    @Mapping(target = "children", ignore = true)
    Menu toDomain(MenuEntity entity);
    
    /**
     * Convierte un modelo de dominio Menu a una entidad MenuEntity.
     * 
     * @param domain El modelo de dominio Menu a convertir
     * @return La entidad MenuEntity resultante
     */
    MenuEntity toEntity(Menu domain);
    
    /**
     * Convierte una lista de entidades MenuEntity a una lista de modelos de dominio Menu.
     * 
     * @param entities La lista de entidades MenuEntity a convertir
     * @return La lista de modelos de dominio Menu resultante
     */
    List<Menu> toDomainList(List<MenuEntity> entities);
    
    /**
     * Convierte una lista de modelos de dominio Menu a una lista de entidades MenuEntity.
     * 
     * @param domains La lista de modelos de dominio Menu a convertir
     * @return La lista de entidades MenuEntity resultante
     */
    List<MenuEntity> toEntityList(List<Menu> domains);
    
    /**
     * Actualiza una entidad MenuEntity existente con los datos de un modelo de dominio Menu.
     * 
     * @param domain El modelo de dominio Menu con los datos actualizados
     * @param entity La entidad MenuEntity a actualizar
     */
    @Mapping(target = "id", ignore = true)
    void updateEntityFromDomain(Menu domain, @MappingTarget MenuEntity entity);
}
