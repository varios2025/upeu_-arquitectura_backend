package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.infrastructure.persistence.entity.MenuEntity;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio JPA para operaciones CRUD en la entidad MenuEntity.
 */
@Repository
public interface MenuJpaRepository extends JpaRepository<MenuEntity, Long> {
    
    /**
     * Encuentra todos los menús que tienen un padre específico.
     * 
     * @param parentId ID del menú padre
     * @return Lista de entidades MenuEntity que son hijos del menú padre especificado
     */
    List<MenuEntity> findByParentId(Long parentId);
    
    /**
     * Encuentra todos los menús raíz (sin padre).
     * 
     * @return Lista de entidades MenuEntity que no tienen padre
     */
    @Query("SELECT m FROM MenuEntity m WHERE m.parent IS NULL ORDER BY m.order ASC")
    List<MenuEntity> findRootMenus();
    
    /**
     * Encuentra un menú por su nombre.
     * 
     * @param name Nombre del menú
     * @return Entidad MenuEntity con el nombre especificado
     */
    Optional<MenuEntity> findByName(String name);
    
    /**
     * Encuentra un menú por su nombre y ID del padre.
     * 
     * @param name Nombre del menú
     * @param parentId ID del menú padre
     * @return Entidad MenuEntity con el nombre y padre especificados
     */
    Optional<MenuEntity> findByNameAndParentId(String name, Long parentId);
}
