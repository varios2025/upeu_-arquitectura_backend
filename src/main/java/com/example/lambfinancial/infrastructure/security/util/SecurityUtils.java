package com.example.lambfinancial.infrastructure.security.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utilidades de seguridad para obtener información del usuario autenticado.
 * Proporciona métodos para obtener roles, permisos y otros datos del token JWT.
 */
public class SecurityUtils {

    private static final Logger log = LoggerFactory.getLogger(SecurityUtils.class);

    /**
     * Obtiene los roles del usuario actualmente autenticado.
     * 
     * @return Lista de nombres de roles
     */
    public static List<String> getCurrentUserRoles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        log.info("Tipo de autenticación: {}", authentication.getClass().getName());
        
        if (authentication instanceof JwtAuthenticationToken) {
            JwtAuthenticationToken jwtAuth = (JwtAuthenticationToken) authentication;
            Jwt jwt = jwtAuth.getToken();
            
            // Obtener roles específicamente de resource_access.upeu-client-api-rest.roles
            Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
            if (resourceAccess != null && resourceAccess.containsKey("upeu-client-api-rest")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> clientResource = (Map<String, Object>) resourceAccess.get("upeu-client-api-rest");
                if (clientResource != null && clientResource.containsKey("roles")) {
                    @SuppressWarnings("unchecked")
                    List<String> rolesList = (List<String>) clientResource.get("roles");
                    log.info("Roles encontrados en resource_access.upeu-client-api-rest.roles: {}", rolesList);
                    return rolesList;
                }
            }
            
            // Si no se encuentran roles en resource_access.upeu-client-api-rest, intentar con realm_access
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess != null && realmAccess.containsKey("roles")) {
                @SuppressWarnings("unchecked")
                List<String> rolesList = (List<String>) realmAccess.get("roles");
                log.info("Roles encontrados en realm_access: {}", rolesList);
                return rolesList;
            }
            
            // Imprimir todas las claims para depuración
            log.info("Claims del token JWT: {}", jwt.getClaims());
        } else if (authentication != null) {
            // Obtener roles de las autoridades
            List<String> roles = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .map(auth -> auth.replace("ROLE_", ""))
                    .collect(Collectors.toList());
            log.info("Roles obtenidos de las autoridades: {}", roles);
            return roles;
        }
        
        log.warn("No se encontraron roles para el usuario actual");
        return new ArrayList<>();
    }
    
    /**
     * Obtiene el nombre de usuario del usuario actualmente autenticado.
     * 
     * @return Nombre de usuario o null si no está autenticado
     */
    public static String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null) {
            return authentication.getName();
        }
        
        return null;
    }
    
    /**
     * Verifica si el usuario actual tiene un rol específico.
     * 
     * @param role Nombre del rol a verificar
     * @return true si el usuario tiene el rol, false en caso contrario
     */
    public static boolean hasRole(String role) {
        List<String> roles = getCurrentUserRoles();
        return roles.contains(role);
    }
    
    /**
     * Verifica si el usuario actual tiene al menos uno de los roles especificados.
     * 
     * @param roleNames Lista de nombres de roles a verificar
     * @return true si el usuario tiene al menos uno de los roles, false en caso contrario
     */
    public static boolean hasAnyRole(List<String> roleNames) {
        List<String> userRoles = getCurrentUserRoles();
        return userRoles.stream().anyMatch(roleNames::contains);
    }
    
    /**
     * Obtiene el ID del usuario actual desde el token JWT.
     * 
     * @return ID del usuario o null si no está disponible
     */
    public static String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication instanceof JwtAuthenticationToken) {
            JwtAuthenticationToken jwtAuth = (JwtAuthenticationToken) authentication;
            Jwt jwt = jwtAuth.getToken();
            
            return jwt.getSubject();
        }
        
        return null;
    }
    
    /**
     * Obtiene los grupos del usuario actual desde el token JWT.
     * 
     * @return Lista de nombres de grupos o lista vacía si no hay grupos
     */
    public static List<String> getCurrentUserGroups() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication instanceof JwtAuthenticationToken) {
            JwtAuthenticationToken jwtAuth = (JwtAuthenticationToken) authentication;
            Jwt jwt = jwtAuth.getToken();
            
            Object groupsObj = jwt.getClaim("groups");
            if (groupsObj != null) {
                @SuppressWarnings("unchecked")
                List<String> groupsList = (List<String>) groupsObj;
                return groupsList;
            }
        }
        
        return new ArrayList<>();
    }
}
