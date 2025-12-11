package com.example.lambfinancial.infrastructure.service.impl;

import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.domain.repository.RoleRepository;
import com.example.lambfinancial.domain.service.RoleService;
import com.example.lambfinancial.infrastructure.config.KeycloakAdminProvider;
import jakarta.persistence.EntityNotFoundException;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de dominio para Role.
 * Proporciona la lógica de negocio relacionada con los roles,
 * incluyendo la sincronización con Keycloak.
 */
@Service
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    public RoleServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public Optional<Role> findByName(String name) {
        return roleRepository.findByName(name);
    }
    
    @Override
    public Optional<Role> findById(Long id) {
        return roleRepository.findById(id);
    }

    @Override
    public List<Role> findAll() {
        return roleRepository.findAll();
    }

    @Override
    @Transactional
    public Role save(Role role) {
        try {
            // Primero guardar en la base de datos
            Role savedRole = roleRepository.save(role);
            
            // Luego crear o actualizar en Keycloak
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            RolesResource rolesResource = realmResource.roles();
            
            try {
                RoleRepresentation roleRep = rolesResource.get(role.getName()).toRepresentation();
                // El rol existe en Keycloak, actualizarlo
                roleRep.setDescription(role.getDescription());
                rolesResource.get(role.getName()).update(roleRep);
                // Info("Rol actualizado en Keycloak: {}", role.getName());
            } catch (Exception e) {
                // El rol no existe en Keycloak, crearlo
                RoleRepresentation newRole = new RoleRepresentation();
                newRole.setName(role.getName());
                newRole.setDescription(role.getDescription());
                rolesResource.create(newRole);
                // Info("Nuevo rol creado en Keycloak: {}", role.getName());
            }
            
            return savedRole;
        } catch (Exception e) {
            // Error("Error al guardar rol: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    @Transactional
    public void delete(Long id) {
        Role role = roleRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Rol no encontrado con id: " + id));
        
        try {
            // Primero eliminar de Keycloak
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            RolesResource rolesResource = realmResource.roles();
            
            try {
                rolesResource.get(role.getName()).remove();
                // Info("Rol eliminado de Keycloak: {}", role.getName());
            } catch (Exception e) {
                // Warning("Rol no encontrado en Keycloak o error al eliminar: {}", e.getMessage());
            }
            
            // Luego eliminar de la base de datos
            roleRepository.deleteById(id);
        } catch (Exception e) {
            // Error("Error al eliminar rol: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Transactional
    public List<Role> syncKeycloakRoles(List<String> keycloakRoles) {
        List<Role> savedRoles = new ArrayList<>();
        
        if (keycloakRoles == null || keycloakRoles.isEmpty()) {
            // Warning("No se proporcionaron roles de Keycloak para sincronización");
            return savedRoles;
        }
        
        for (String roleName : keycloakRoles) {
            // Ignorar roles especiales de Keycloak
            if (roleName.startsWith("default-roles") || 
                roleName.equals("offline_access") || 
                roleName.equals("uma_authorization")) {
                continue;
            }
            
            Optional<Role> existingRole = roleRepository.findByName(roleName);
            
            if (existingRole.isPresent()) {
                // El rol ya existe, no hacer nada
                savedRoles.add(existingRole.get());
            } else {
                // Crear nuevo rol en la base de datos
                Role newRole = new Role();
                newRole.setName(roleName);
                newRole.setDescription("Rol importado desde Keycloak");
                
                Role savedRole = roleRepository.save(newRole);
                savedRoles.add(savedRole);
            }
        }
        
        return savedRoles;
    }

    @Override
    @Transactional
    public List<Role> syncDatabaseRolesToKeycloak() {
        List<Role> allRoles = roleRepository.findAll();
        RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
        RolesResource rolesResource = realmResource.roles();
        
        // Obtener todos los roles de Keycloak
        List<RoleRepresentation> keycloakRoles = rolesResource.list();
        List<String> keycloakRoleNames = keycloakRoles.stream()
            .map(RoleRepresentation::getName)
            .collect(Collectors.toList());
        
        for (Role role : allRoles) {
            if (!keycloakRoleNames.contains(role.getName())) {
                // El rol no existe en Keycloak, crearlo
                RoleRepresentation newRole = new RoleRepresentation();
                newRole.setName(role.getName());
                newRole.setDescription(role.getDescription());
                
                try {
                    rolesResource.create(newRole);
                    // Info("Rol creado en Keycloak desde la base de datos: {}", role.getName());
                } catch (Exception e) {
                    // Error("Error al crear rol en Keycloak: {}", e.getMessage(), e);
                }
            } else {
                // El rol existe en Keycloak, actualizar su descripción
                try {
                    RoleRepresentation roleRep = rolesResource.get(role.getName()).toRepresentation();
                    roleRep.setDescription(role.getDescription());
                    rolesResource.get(role.getName()).update(roleRep);
                    // Debug("Descripción de rol actualizada en Keycloak: {}", role.getName());
                } catch (Exception e) {
                    // Error("Error al actualizar rol en Keycloak: {}", e.getMessage(), e);
                }
            }
        }
        
        return allRoles;
    }

    @Override
    @Transactional
    public List<Role> syncBidirectional() {
        // Primero sincronizar roles de Keycloak a la base de datos
        RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
        RolesResource rolesResource = realmResource.roles();
        
        List<RoleRepresentation> allKeycloakRoles = rolesResource.list();
        List<String> keycloakRoleNames = allKeycloakRoles.stream()
                .map(RoleRepresentation::getName)
                .filter(name -> !name.startsWith("default-roles") && 
                       !name.equals("offline_access") && 
                       !name.equals("uma_authorization"))
                .collect(Collectors.toList());
        
        syncKeycloakRoles(keycloakRoleNames);
        
        // Luego sincronizar roles de la base de datos a Keycloak
        return syncDatabaseRolesToKeycloak();
    }
    
    @Override
    @Transactional
    public Role createRole(Role role) {
        // Verificar si el rol ya existe
        if (roleRepository.findByName(role.getName()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un rol con el nombre " + role.getName());
        }
        
        // Primero crear en la base de datos
        Role savedRole = roleRepository.save(role);
        
        // Luego crear en Keycloak
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            RolesResource rolesResource = realmResource.roles();
            
            RoleRepresentation newRole = new RoleRepresentation();
            newRole.setName(role.getName());
            newRole.setDescription(role.getDescription());
            rolesResource.create(newRole);
            // Info("Nuevo rol creado en Keycloak: {}", role.getName());
        } catch (Exception e) {
            // Error("Error al crear rol en Keycloak: {}", e.getMessage(), e);
            // Si falla la creación en Keycloak, aún devolver el rol de la base de datos
        }
        
        return savedRole;
    }
    
    @Override
    @Transactional
    public Role updateRole(Long id, Role role) {
        // Verificar si el rol existe
        Role existingRole = roleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Rol no encontrado con id: " + id));
        
        String oldRoleName = existingRole.getName();
        
        // Actualizar campos
        existingRole.setName(role.getName());
        existingRole.setDescription(role.getDescription());
        
        // Actualizar en la base de datos
        Role updatedRole = roleRepository.save(existingRole);
        
        // Actualizar en Keycloak
        try {
            RealmResource realmResource = KeycloakAdminProvider.getRealmResource();
            RolesResource rolesResource = realmResource.roles();
            
            // Si el nombre ha cambiado, necesitamos eliminar el rol antiguo y crear uno nuevo
            // (Keycloak no permite renombrar roles)
            if (!oldRoleName.equals(role.getName())) {
                try {
                    // Eliminar rol antiguo
                    rolesResource.get(oldRoleName).remove();
                    
                    // Crear nuevo rol con nombre actualizado
                    RoleRepresentation newRole = new RoleRepresentation();
                    newRole.setName(role.getName());
                    newRole.setDescription(role.getDescription());
                    rolesResource.create(newRole);
                    // Info("Rol renombrado en Keycloak de {} a {}", oldRoleName, role.getName());
                } catch (Exception e) {
                    // Error("Error al renombrar rol en Keycloak: {}", e.getMessage(), e);
                }
            } else {
                // Solo actualizar descripción
                try {
                    RoleRepresentation roleRep = rolesResource.get(role.getName()).toRepresentation();
                    roleRep.setDescription(role.getDescription());
                    rolesResource.get(role.getName()).update(roleRep);
                    // Info("Descripción de rol actualizada en Keycloak: {}", role.getName());
                } catch (Exception e) {
                    // Error("Error al actualizar rol en Keycloak: {}", e.getMessage(), e);
                }
            }
        } catch (Exception e) {
            // Error("Error al actualizar rol: {}", e.getMessage(), e);
            }
        
        return updatedRole;
    }
}
