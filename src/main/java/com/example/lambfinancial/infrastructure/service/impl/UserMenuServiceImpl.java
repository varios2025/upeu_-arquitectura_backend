package com.example.lambfinancial.infrastructure.service.impl;

import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.repository.ModuleRepository;
import com.example.lambfinancial.domain.service.UserMenuService;
import com.example.lambfinancial.infrastructure.security.util.SecurityUtils;
import com.example.lambfinancial.interfaces.dto.MenuItemDTO;
import com.example.lambfinancial.interfaces.dto.ModuleDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.casbin.jcasbin.main.Enforcer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.lambfinancial.application.usecase.UserModuleActionUseCase;
import com.example.lambfinancial.infrastructure.config.CasbinConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Implementación del servicio para obtener menús basados en los roles y permisos de los usuarios.
 */
@Service
@Slf4j
public class UserMenuServiceImpl implements UserMenuService {

    private final ModuleRepository moduleRepository;
    private final Enforcer enforcer;
    private final UserModuleActionUseCase userModuleActionUseCase;
    private final CasbinConfig casbinConfig;
    
    public UserMenuServiceImpl(ModuleRepository moduleRepository,
                             Enforcer enforcer,
                             UserModuleActionUseCase userModuleActionUseCase,
                             CasbinConfig casbinConfig) {
        this.moduleRepository = moduleRepository;
        this.enforcer = enforcer;
        this.userModuleActionUseCase = userModuleActionUseCase;
        this.casbinConfig = casbinConfig;
    }

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemDTO> getCurrentUserMenu() {
        log.info("Obteniendo menú para el usuario actual");
        
        List<Module> modulesByRoles = Collections.emptyList();
        List<Module> modulesByUserId = Collections.emptyList();
        
        // 1. Obtener módulos por roles
        List<String> roles = SecurityUtils.getCurrentUserRoles();
        if (roles != null && !roles.isEmpty()) {
            log.info("Obteniendo menú para los roles: {}", roles);
            modulesByRoles = moduleRepository.findVisibleModulesByRoleNames(roles);
            log.info("Módulos a los que los roles tienen acceso: {}", 
                    modulesByRoles.stream().map(Module::getName).collect(Collectors.toList()));
        }
        
        // 2. Obtener módulos por permisos específicos de usuario
        String userId = SecurityUtils.getCurrentUserId();
        if (userId != null) {
            log.info("Obteniendo menú para el usuario específico: {}", userId);
            
            // Obtener todos los módulos visibles
            List<Module> allVisibleModules = moduleRepository.findAll().stream()
                    .filter(Module::getVisible)
                    .collect(Collectors.toList());
            
            // Imprimir todas las políticas en Casbin para depuración
            List<List<String>> userPolicies = enforcer.getFilteredPolicy(0, userId);
            log.info("Políticas para el usuario {}: {}", userId, userPolicies);
            
            // Verificar si hay políticas para este usuario
            if (userPolicies.isEmpty()) {
                log.warn("No se encontraron políticas para el usuario {}", userId);
                
                // Forzar una sincronización de políticas
                log.info("Intentando sincronizar políticas de usuario desde la base de datos...");
                try {
                    userModuleActionUseCase.syncAllUserCasbinPoliciesFromDatabase();
                    casbinConfig.reloadPolicy(enforcer);
                    
                    // Verificar nuevamente las políticas después de la sincronización
                    userPolicies = enforcer.getFilteredPolicy(0, userId);
                    log.info("Políticas para el usuario {} después de sincronizar: {}", userId, userPolicies);
                } catch (Exception e) {
                    log.error("Error al sincronizar políticas de usuario: {}", e.getMessage(), e);
                }
            }
            
            // Filtrar los módulos a los que el usuario tiene acceso específico
            modulesByUserId = new ArrayList<>();
            
            // Extraer los códigos de módulo de las políticas del usuario
            Set<String> userModuleCodes = userPolicies.stream()
                .filter(policy -> policy.size() >= 3 && "read".equals(policy.get(2)))
                .map(policy -> policy.get(1))
                .collect(Collectors.toSet());
            
            log.info("Códigos de módulo a los que el usuario tiene acceso: {}", userModuleCodes);
            
            // Filtrar módulos basados en los códigos encontrados en las políticas
            for (Module module : allVisibleModules) {
                String moduleCode = module.getCode();
                if (userModuleCodes.contains(moduleCode)) {
                    log.info("Usuario {} tiene acceso directo al módulo {}", userId, moduleCode);
                    modulesByUserId.add(module);
                }
            }
            
            log.info("Módulos a los que el usuario {} tiene acceso específico: {}", 
                    userId, modulesByUserId.stream().map(Module::getName).collect(Collectors.toList()));
        }
        
        // 3. Combinar ambas listas y eliminar duplicados
        Set<Long> moduleIds = new HashSet<>();
        List<Module> allModules = new ArrayList<>();
        
        // Primero agregar los módulos basados en roles
        for (Module module : modulesByRoles) {
            if (moduleIds.add(module.getId())) {
                allModules.add(module);
            }
        }
        
        // Luego agregar los módulos basados en permisos específicos de usuario
        for (Module module : modulesByUserId) {
            if (moduleIds.add(module.getId())) {
                allModules.add(module);
            }
        }
        
        if (allModules.isEmpty()) {
            log.warn("No se encontraron módulos para el usuario actual");
            return Collections.emptyList();
        }
        
        // Convertir los módulos a DTOs
        return convertModulesToMenuItems(allModules, roles);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemDTO> getMenuByRole(String roleName) {
        if (roleName == null || roleName.isBlank()) {
            log.warn("El nombre del rol no puede ser nulo o vacío");
            return Collections.emptyList();
        }
        
        log.info("Obteniendo menú para el rol: {}", roleName);
        List<Module> modules = moduleRepository.findVisibleModulesByRoleName(roleName);
        return convertModulesToMenuItems(modules, Collections.singletonList(roleName));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemDTO> getMenuByRoles(List<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            log.warn("La lista de nombres de roles no puede ser nula o vacía");
            return Collections.emptyList();
        }
        
        log.info("Obteniendo menú para los roles: {}", roleNames);
        List<Module> modules = moduleRepository.findVisibleModulesByRoleNames(roleNames);
        return convertModulesToMenuItems(modules, roleNames);
    }
    
    /**
     * Verifica si el usuario tiene permiso para el módulo, ya sea por permisos específicos o por roles
     * Considera tanto el permiso 'read' como 'view' para el acceso al menú
     */
    private boolean hasPermissionForModule(String moduleCode, List<String> roleNames) {
        if (moduleCode == null) {
            return false;
        }
        
        // 1. Verificar permisos específicos de usuario
        String userId = SecurityUtils.getCurrentUserId();
        if (userId != null) {
            log.info("Verificando permisos específicos para el usuario: {} en el módulo: {}", userId, moduleCode);
            
            // Imprimir todas las políticas en Casbin para depuración
            List<List<String>> userPolicies = enforcer.getFilteredPolicy(0, userId);
            log.info("Políticas para el usuario {} en hasPermissionForModule: {}", userId, userPolicies);
            
            // Verificar permiso 'read'
            boolean hasReadPermission = enforcer.enforce(userId, moduleCode, "read");
            log.info("Resultado de enforcer.enforce({}, {}, read): {}", 
                    userId, moduleCode, hasReadPermission);
            
            // Verificar permiso 'view'
            boolean hasViewPermission = enforcer.enforce(userId, moduleCode, "view");
            log.info("Resultado de enforcer.enforce({}, {}, view): {}", 
                    userId, moduleCode, hasViewPermission);
            
            if (hasReadPermission || hasViewPermission) {
                log.info("Usuario {} tiene permiso específico para el módulo {}", userId, moduleCode);
                return true;
            }
        }
        
        // 2. Verificar permisos basados en roles
        if (roleNames == null || roleNames.isEmpty()) {
            return false;
        }
        
        for (String role : roleNames) {
            // Verificar permiso 'read'
            boolean hasReadPermission = enforcer.enforce(role, moduleCode, "read");
            log.info("Verificando permiso 'read' para rol {} en módulo {}: {}", 
                    role, moduleCode, hasReadPermission ? "PERMITIDO" : "DENEGADO");
            
            // Verificar permiso 'view'
            boolean hasViewPermission = enforcer.enforce(role, moduleCode, "view");
            log.info("Verificando permiso 'view' para rol {} en módulo {}: {}", 
                    role, moduleCode, hasViewPermission ? "PERMITIDO" : "DENEGADO");
            
            if (hasReadPermission || hasViewPermission) {
                log.info("Rol {} tiene permiso para el módulo {}", role, moduleCode);
                return true;
            }
        }
        
        log.info("Ni el usuario ni sus roles tienen permiso para el módulo {}", moduleCode);
        return false;
    }
    
    /**
     * Convierte entidades Module a objetos MenuItemDTO con estructura jerárquica
     * Maneja correctamente usuarios con múltiples roles, eliminando duplicados y uniendo acciones
     */
    private List<MenuItemDTO> convertModulesToMenuItems(List<Module> modules, List<String> roleNames) {
        // Primero, eliminamos módulos duplicados agrupándolos por ID
        Map<Long, Module> uniqueModulesMap = new HashMap<>();
        for (Module module : modules) {
            uniqueModulesMap.put(module.getId(), module);
        }
        List<Module> uniqueModules = new ArrayList<>(uniqueModulesMap.values());
        
        log.info("Módulos únicos encontrados: {} de {} totales", uniqueModules.size(), modules.size());
        
        // Agrupamos los módulos por su ID para acceso rápido
        Map<Long, Module> moduleMap = uniqueModules.stream()
                .collect(Collectors.toMap(Module::getId, Function.identity()));
        
        // Identificamos los módulos raíz (sin padre o con padre no visible)
        List<Module> rootModules = uniqueModules.stream()
                .filter(module -> module.getParent() == null || !moduleMap.containsKey(module.getParent().getId()))
                .collect(Collectors.toList());
        
        log.info("Módulos raíz encontrados: {}", rootModules.size());
        
        // Construimos el árbol jerárquico de menú a partir de los módulos raíz
        List<MenuItemDTO> menuItems = new ArrayList<>();
        for (Module rootModule : rootModules) {
            MenuItemDTO rootMenuItem = buildMenuItemTree(rootModule, uniqueModules, roleNames, moduleMap);
            if (rootMenuItem != null) {
                menuItems.add(rootMenuItem);
            }
        }
        
        // Ordenamos los items de menú por su orden
        menuItems.sort(Comparator.comparing(MenuItemDTO::getOrder));
        
        return menuItems;
    }
    
    /**
     * Construye recursivamente un árbol de menú a partir de un módulo raíz
     */
    private MenuItemDTO buildMenuItemTree(Module module, List<Module> allModules, List<String> roleNames, Map<Long, Module> moduleMap) {
        // Verificar si el usuario tiene permiso para este módulo

        // Obtener acciones de la base de datos para este módulo y roles
        List<String> roleActions = getActionsForModuleAndRoles(module.getId(), roleNames);
        
        // Obtener acciones específicas del usuario para este módulo
        List<String> userActions = getActionsForModuleAndUser(module.getId(), SecurityUtils.getCurrentUserId());
        
        // Combinar ambas listas de acciones
        Set<String> allActions = new HashSet<>();
        allActions.addAll(roleActions);
        allActions.addAll(userActions);
        
        // Si no hay acciones, el usuario no tiene permisos para este módulo
        if (allActions.isEmpty()) {
            log.debug("No se encontraron acciones para el módulo: {} ni por roles ni por usuario específico", module.getCode());
            return null;
        }
        
        // Registrar las acciones encontradas
        log.info("Acciones para el módulo {}: {} (por roles) + {} (por usuario) = {}", 
                module.getCode(), roleActions.size(), userActions.size(), allActions.size());
        
        // Encontrar los módulos hijos
        List<Module> children = allModules.stream()
                .filter(m -> m.getParent() != null && module.getId().equals(m.getParent().getId()))
                .collect(Collectors.toList());
        
        // Construir los items de menú hijos recursivamente
        List<MenuItemDTO> childMenuItems = new ArrayList<>();
        if (!children.isEmpty()) {
            for (Module child : children) {
                MenuItemDTO childMenuItem = buildMenuItemTree(child, allModules, roleNames, moduleMap);
                if (childMenuItem != null) {
                    childMenuItems.add(childMenuItem);
                }
            }
            // Ordenar los hijos por su orden
            childMenuItems.sort(Comparator.comparing(MenuItemDTO::getOrder));
        }
        
        // Construir y devolver el item de menú actual con sus hijos
        return MenuItemDTO.builder()
                .id(module.getId())
                .name(module.getName())
                .path(module.getPath())
                .icon(module.getIcon())
                .code(module.getCode())
                .visible(module.getVisible())
                .order(module.getOrder())
                .actions(new ArrayList<>(allActions)) // Usar la lista combinada de acciones
                .children(childMenuItems)
                .build();
    }
    
    /**
     * Obtiene permisos de Casbin para los roles y recursos dados
     */
    private List<String> getPermissionsForResource(List<String> roles, String resource) {
        if (resource == null || resource.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<String> permissions = new ArrayList<>();
        
        for (String role : roles) {
            // Obtener todas las políticas para este rol y recurso
            List<List<String>> policies = enforcer.getFilteredPolicy(0, role, resource);
            
            // Extraer acciones de las políticas
            for (List<String> policy : policies) {
                if (policy.size() >= 3) {
                    String action = policy.get(2);
                    // Eliminar comillas si están presentes
                    action = action.replaceAll("^\"|\"$", "");
                    if (!permissions.contains(action)) {
                        permissions.add(action);
                    }
                }
            }
        }
        
        return permissions;
    }
    
    /**
     * Obtiene las acciones disponibles para un módulo y roles de la base de datos
     * Siguiendo el flujo: rol -> role_module -> role_module_action
     */
    private List<String> getActionsForModuleAndRoles(Long moduleId, List<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 1. Primero obtenemos los IDs de los roles por su nombre
        String roleQuery = "SELECT r.id FROM RoleEntity r WHERE r.name IN :roleNames";
        List<Long> roleIds = entityManager.createQuery(roleQuery, Long.class)
                .setParameter("roleNames", roleNames)
                .getResultList();
        
        if (roleIds.isEmpty()) {
            log.warn("No se encontraron IDs de roles para los nombres: {}", roleNames);
            return Collections.emptyList();
        }
        
        // 2. Luego obtenemos los IDs de RoleModule para esos roles y el módulo específico
        String rmQuery = "SELECT rm.id FROM RoleModuleEntity rm " +
                "WHERE rm.role.id IN :roleIds AND rm.module.id = :moduleId";
        List<Long> roleModuleIds = entityManager.createQuery(rmQuery, Long.class)
                .setParameter("roleIds", roleIds)
                .setParameter("moduleId", moduleId)
                .getResultList();
        
        if (roleModuleIds.isEmpty()) {
            log.debug("No se encontraron relaciones role-module para el módulo: {} y roles: {}", moduleId, roleNames);
            return Collections.emptyList();
        }
        
        // 3. Finalmente obtenemos las acciones para esos RoleModule
        String actionQuery = "SELECT DISTINCT a.name FROM ActionEntity a " +
                "JOIN RoleModuleActionEntity rma ON a.id = rma.action.id " +
                "WHERE rma.roleModule.id IN :roleModuleIds";
        
        List<String> actions = entityManager.createQuery(actionQuery, String.class)
                .setParameter("roleModuleIds", roleModuleIds)
                .getResultList();
        
        log.info("Acciones encontradas para el módulo: {} y roles: {}: {}", moduleId, roleNames, actions);
        return actions;
    }
    
    /**
     * Obtiene las acciones disponibles para un módulo y un usuario específico de la base de datos
     * Siguiendo el flujo: userId -> user_module_action
     */
    private List<String> getActionsForModuleAndUser(Long moduleId, String userId) {
        if (userId == null || userId.isEmpty()) {
            return Collections.emptyList();
        }
        
        // Obtener las acciones específicas del usuario para este módulo
        String userActionQuery = "SELECT DISTINCT a.name FROM ActionEntity a " +
                "JOIN UserModuleActionEntity uma ON a.id = uma.action.id " +
                "WHERE uma.module.id = :moduleId AND uma.userId = :userId";
        
        List<String> actions = entityManager.createQuery(userActionQuery, String.class)
                .setParameter("moduleId", moduleId)
                .setParameter("userId", userId)
                .getResultList();
        
        log.info("Acciones específicas encontradas para el usuario {} en el módulo {}: {}", userId, moduleId, actions);
        return actions;
    }
}
