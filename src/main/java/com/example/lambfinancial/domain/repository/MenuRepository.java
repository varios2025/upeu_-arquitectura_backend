package com.example.lambfinancial.domain.repository;

import com.example.lambfinancial.domain.model.Menu;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de repositorio para operaciones relacionadas con Menu.
 * Define las operaciones de persistencia para el modelo de dominio Menu.
 */
public interface MenuRepository {
    List<Menu> findAll();
    Optional<Menu> findById(Long id);
    Menu save(Menu menu);
    void deleteById(Long id);
    List<Menu> findByParentId(Long parentId);
    List<Menu> findRootMenus();
    Optional<Menu> findByName(String name);
    Optional<Menu> findByNameAndParentId(String name, Long parentId);
}
