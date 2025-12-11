package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.interfaces.dto.MenuItemDTO;

import java.util.List;

/**
 * Servicio para obtener menús basados en los roles y permisos de los usuarios.
 */
public interface UserMenuService {
    
    /**
     * Obtiene los ítems de menú para el usuario actual basado en sus roles.
     * 
     * @return Lista de ítems de menú a los que el usuario tiene acceso
     */
    List<MenuItemDTO> getCurrentUserMenu();
    
    /**
     * Obtiene los ítems de menú para un rol específico.
     * 
     * @param roleName Nombre del rol
     * @return Lista de ítems de menú a los que el rol tiene acceso
     */
    List<MenuItemDTO> getMenuByRole(String roleName);
    
    /**
     * Obtiene los ítems de menú para una lista de roles.
     * 
     * @param roleNames Lista de nombres de roles
     * @return Lista de ítems de menú a los que los roles tienen acceso
     */
    List<MenuItemDTO> getMenuByRoles(List<String> roleNames);
}
