package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.service.UserMenuService;
import com.example.lambfinancial.interfaces.dto.MenuItemDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Caso de uso para obtener menús basados en los roles y permisos de los usuarios.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserMenuUseCase {

    private final UserMenuService userMenuService;

    /**
     * Obtiene los ítems de menú para el usuario actual basado en sus roles.
     * 
     * @return Lista de ítems de menú a los que el usuario tiene acceso
     */
    public List<MenuItemDTO> getCurrentUserMenu() {
        log.info("Obteniendo menú para el usuario actual");
        return userMenuService.getCurrentUserMenu();
    }
    
    /**
     * Obtiene los ítems de menú para un rol específico.
     * 
     * @param roleName Nombre del rol
     * @return Lista de ítems de menú a los que el rol tiene acceso
     */
    public List<MenuItemDTO> getMenuByRole(String roleName) {
        log.info("Obteniendo menú para el rol: {}", roleName);
        return userMenuService.getMenuByRole(roleName);
    }
    
    /**
     * Obtiene los ítems de menú para una lista de roles.
     * 
     * @param roleNames Lista de nombres de roles
     * @return Lista de ítems de menú a los que los roles tienen acceso
     */
    public List<MenuItemDTO> getMenuByRoles(List<String> roleNames) {
        log.info("Obteniendo menú para los roles: {}", roleNames);
        return userMenuService.getMenuByRoles(roleNames);
    }
}
