package com.example.lambfinancial.infrastructure.seeder;

import com.example.lambfinancial.domain.repository.CasbinRuleRepository;
import com.example.lambfinancial.domain.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Seeder para sincronizar permisos con Casbin.
 * Se ejecuta automáticamente al iniciar la aplicación.
 */
@Component
@Order(7)
public class CasbinSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final CasbinRuleRepository casbinRuleRepository;
    
    public CasbinSeeder(RoleRepository roleRepository, CasbinRuleRepository casbinRuleRepository) {
        this.roleRepository = roleRepository;
        this.casbinRuleRepository = casbinRuleRepository;
    }
    
    /**
     * Crea un objeto Permission con los valores especificados.
     * 
     * @param resource El recurso al que se aplica el permiso
     * @param action La acción permitida sobre el recurso
     * @return Un objeto Permission
     * 
     * Método comentado ya que no se utiliza actualmente
     */
    /*
    private Permission createPermission(String resource, String action) {
        Permission permission = new Permission();
        permission.setName(resource + ":" + action);
        permission.setDescription("Permiso para " + action + " " + resource);
        permission.setResource(resource);
        permission.setAction(action);
        permission.setEnabled(true);
        return permission;
    }
    */

    @Override
    public void run(String... args) {
        // Info("CasbinSeeder deshabilitado temporalmente para evitar problemas durante el arranque");
        
        // Deshabilitamos temporalmente el seeder para evitar problemas con las consultas JPQL
        // TODO: Habilitar nuevamente cuando se resuelvan los problemas con las consultas JPQL
        
        /*
        // Obtener todos los roles
        List<Role> roles = roleRepository.findAll();
        
        for (Role role : roles) {
            // Como no podemos obtener los permisos asignados al rol directamente,
            // usamos una lista predefinida de permisos para cada rol
            // Esto es una solución temporal hasta que se implemente una forma adecuada de obtener los permisos
            List<Permission> permissions = new java.util.ArrayList<>();
            
            // Asignar permisos predefinidos según el rol
            if ("ADMIN".equals(role.getName())) {
                // Permisos para administradores
                permissions.add(createPermission("users", "read"));
                permissions.add(createPermission("users", "write"));
                permissions.add(createPermission("roles", "read"));
                permissions.add(createPermission("roles", "write"));
            } else if ("USER".equals(role.getName())) {
                // Permisos para usuarios normales
                permissions.add(createPermission("documents", "read"));
            }
            
            log.info("Asignando {} permisos predefinidos al rol {}", permissions.size(), role.getName());
            
            for (Permission permission : permissions) {
                String ptype = "p";
                String sub = role.getName();
                String obj = permission.getResource();
                String act = permission.getAction();
                
                try {
                    // Crear nueva regla de Casbin sin verificar si ya existe
                    CasbinRule casbinRule = CasbinRule.builder()
                            .ptype(ptype)
                            .v0(sub)
                            .v1(obj)
                            .v2(act)
                            .build();
                    
                    casbinRuleRepository.save(casbinRule);
                    log.info("Regla Casbin creada o actualizada: {} {} {} {}", ptype, sub, obj, act);
                } catch (Exception e) {
                    log.warn("Error al crear regla Casbin: {} {} {} {}, Error: {}", ptype, sub, obj, act, e.getMessage());
                }
            }
        }
        */
    }
}
