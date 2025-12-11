package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.model.Menu;
import com.example.lambfinancial.domain.service.MenuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Caso de uso para operaciones relacionadas con menús.
 * Orquesta las operaciones de negocio utilizando el servicio de dominio.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MenuUseCase {

    private final MenuService menuService;

    /**
     * Obtiene todos los menús.
     *
     * @return Lista de todos los menús
     */
    public List<Menu> getAllMenus() {
        log.info("Caso de uso: Obteniendo todos los menús");
        return menuService.getAllMenus();
    }

    /**
     * Obtiene un menú por su ID.
     *
     * @param id ID del menú a obtener
     * @return Optional con el menú si existe, o vacío si no existe
     */
    public Optional<Menu> getMenuById(Long id) {
        log.info("Caso de uso: Obteniendo menú con ID: {}", id);
        return menuService.getMenuById(id);
    }

    /**
     * Crea un nuevo menú.
     *
     * @param menu Datos del menú a crear
     * @return El menú creado
     */
    public Menu createMenu(Menu menu) {
        log.info("Caso de uso: Creando nuevo menú: {}", menu.getName());
        return menuService.createMenu(menu);
    }

    /**
     * Actualiza un menú existente.
     *
     * @param id ID del menú a actualizar
     * @param menu Datos actualizados del menú
     * @return El menú actualizado
     */
    public Menu updateMenu(Long id, Menu menu) {
        log.info("Caso de uso: Actualizando menú con ID: {}", id);
        return menuService.updateMenu(id, menu);
    }

    /**
     * Elimina un menú por su ID.
     *
     * @param id ID del menú a eliminar
     */
    public void deleteMenu(Long id) {
        log.info("Caso de uso: Eliminando menú con ID: {}", id);
        menuService.deleteMenu(id);
    }

    /**
     * Obtiene los menús hijos de un menú padre.
     *
     * @param parentId ID del menú padre
     * @return Lista de menús hijos
     */
    public List<Menu> getMenusByParentId(Long parentId) {
        log.info("Caso de uso: Obteniendo menús hijos del menú con ID: {}", parentId);
        return menuService.getMenusByParentId(parentId);
    }

    /**
     * Obtiene los menús raíz (sin padre).
     *
     * @return Lista de menús raíz
     */
    public List<Menu> getRootMenus() {
        log.info("Caso de uso: Obteniendo menús raíz");
        return menuService.getRootMenus();
    }

    /**
     * Obtiene la jerarquía completa de menús.
     *
     * @return Lista de menús raíz con sus hijos cargados recursivamente
     */
    public List<Menu> getMenuHierarchy() {
        log.info("Caso de uso: Obteniendo jerarquía completa de menús");
        return menuService.getMenuHierarchy();
    }
}
