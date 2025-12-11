package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.Menu;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de servicio para operaciones relacionadas con Menu.
 * Define las operaciones de negocio para el modelo de dominio Menu.
 */
public interface MenuService {
    List<Menu> getAllMenus();
    Optional<Menu> getMenuById(Long id);
    Menu createMenu(Menu menu);
    Menu updateMenu(Long id, Menu menu);
    void deleteMenu(Long id);
    List<Menu> getMenusByParentId(Long parentId);
    List<Menu> getRootMenus();
    List<Menu> getMenuHierarchy();
}
