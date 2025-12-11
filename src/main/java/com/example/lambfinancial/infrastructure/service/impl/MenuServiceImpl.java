package com.example.lambfinancial.infrastructure.service.impl;

import com.example.lambfinancial.domain.model.Menu;
import com.example.lambfinancial.domain.repository.MenuRepository;
import com.example.lambfinancial.domain.service.MenuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de dominio MenuService.
 * Proporciona la lógica de negocio para operaciones relacionadas con menús.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MenuServiceImpl implements MenuService {

    private final MenuRepository menuRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Menu> getAllMenus() {
        log.info("Obteniendo todos los menús");
        return menuRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Menu> getMenuById(Long id) {
        log.info("Obteniendo menú con ID: {}", id);
        return menuRepository.findById(id);
    }

    @Override
    @Transactional
    public Menu createMenu(Menu menu) {
        log.info("Creando nuevo menú: {}", menu.getName());
        return menuRepository.save(menu);
    }

    @Override
    @Transactional
    public Menu updateMenu(Long id, Menu menu) {
        log.info("Actualizando menú con ID: {}", id);
        
        return menuRepository.findById(id)
                .map(existingMenu -> {
                    menu.setId(id);
                    return menuRepository.save(menu);
                })
                .orElseThrow(() -> {
                    log.error("No se encontró el menú con ID: {}", id);
                    return new IllegalArgumentException("Menú no encontrado con ID: " + id);
                });
    }

    @Override
    @Transactional
    public void deleteMenu(Long id) {
        log.info("Eliminando menú con ID: {}", id);
        menuRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Menu> getMenusByParentId(Long parentId) {
        log.info("Obteniendo menús hijos del menú con ID: {}", parentId);
        return menuRepository.findByParentId(parentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Menu> getRootMenus() {
        log.info("Obteniendo menús raíz");
        return menuRepository.findRootMenus();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Menu> getMenuHierarchy() {
        log.info("Obteniendo jerarquía completa de menús");
        List<Menu> rootMenus = menuRepository.findRootMenus();
        
        // Para cada menú raíz, cargar recursivamente sus hijos
        rootMenus.forEach(this::loadChildren);
        
        return rootMenus;
    }
    
    /**
     * Carga recursivamente los hijos de un menú.
     * 
     * @param menu El menú para el cual cargar los hijos
     */
    private void loadChildren(Menu menu) {
        List<Menu> children = menuRepository.findByParentId(menu.getId());
        menu.setChildren(children);
        
        // Recursivamente cargar los hijos de cada hijo
        if (!children.isEmpty()) {
            children.forEach(this::loadChildren);
        }
    }
}
