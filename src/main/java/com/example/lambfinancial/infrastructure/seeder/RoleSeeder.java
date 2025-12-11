package com.example.lambfinancial.infrastructure.seeder;

import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.domain.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * Seeder para inicializar roles predefinidos en la base de datos.
 * Se ejecuta automáticamente al iniciar la aplicación.
 */
@Component
@Order(1)
public class RoleSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    
    public RoleSeeder(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {
        // Info("Inicializando seeder de roles...");
        
        // Definir roles predeterminados si no existen
        List<String> defaultRoleNames = Arrays.asList("admin", "user", "manager", "auditor");
        
        for (String roleName : defaultRoleNames) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                Role role = new Role();
                role.setName(roleName);
                role.setDescription("Rol de " + roleName.toLowerCase());
                                
                roleRepository.save(role);
                // Info("Rol creado: {}", roleName);
            } else {
                // Info("Rol ya existe: {}", roleName);
            }
        }
        
        // Info("Seeder de roles completado.");
    }
}
