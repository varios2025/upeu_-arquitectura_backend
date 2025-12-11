package com.example.lambfinancial.infrastructure.seeder;

import com.example.lambfinancial.domain.model.Menu;
import com.example.lambfinancial.domain.repository.MenuRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;



import java.util.HashMap;
import java.util.Map;

/**
 * Seeder para inicializar menús predefinidos en la base de datos.
 * Se ejecuta automáticamente al iniciar la aplicación.
 */
@Component
@Order(4)
public class MenuSeeder implements CommandLineRunner {

    private final MenuRepository menuRepository;
    
    public MenuSeeder(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Info("Inicializando seeder de menús...");
        
        // Crear menús principales
        Map<String, Menu> mainMenus = new HashMap<>();
        
        // Menú de Dashboard
        if (menuRepository.findByName("Dashboard").isEmpty()) {
            Menu dashboardMenu = new Menu();
            dashboardMenu.setName("Dashboard");
            dashboardMenu.setDescription("Panel principal");
            dashboardMenu.setPath("/dashboard");
            dashboardMenu.setIcon("fa-home");
            dashboardMenu.setOrder(1);

            
            dashboardMenu = menuRepository.save(dashboardMenu);
            mainMenus.put("dashboard", dashboardMenu);
            // Info("Menú principal creado: {}", dashboardMenu.getName());
        }
        
        // Menú de Administración
        if (menuRepository.findByName("Administración").isEmpty()) {
            Menu adminMenu = new Menu();
            adminMenu.setName("Administración");
            adminMenu.setDescription("Administración del sistema");
            adminMenu.setPath("/admin");
            adminMenu.setIcon("fa-cogs");
            adminMenu.setOrder(2);
            
            adminMenu = menuRepository.save(adminMenu);
            mainMenus.put("admin", adminMenu);
            // Info("Menú principal creado: {}", adminMenu.getName());
            
            // Submenús de Administración
            createSubmenu("Usuarios", "Gestión de usuarios", "/admin/users", "fa-users", 1, adminMenu);
            createSubmenu("Roles", "Gestión de roles", "/admin/roles", "fa-user-tag", 2, adminMenu);
            createSubmenu("Permisos", "Gestión de permisos", "/admin/permissions", "fa-key", 3, adminMenu);
        }
        
        // Menú de Finanzas
        if (menuRepository.findByName("Finanzas").isEmpty()) {
            Menu financeMenu = new Menu();
            financeMenu.setName("Finanzas");
            financeMenu.setDescription("Gestión financiera");
            financeMenu.setPath("/finance");
            financeMenu.setIcon("fa-money-bill");
            financeMenu.setOrder(3);

            
            financeMenu = menuRepository.save(financeMenu);
            mainMenus.put("finance", financeMenu);
            // Info("Menú principal creado: {}", financeMenu.getName());
            
            // Submenús de Finanzas
            createSubmenu("Ingresos", "Gestión de ingresos", "/finance/income", "fa-plus", 1, financeMenu);
            createSubmenu("Gastos", "Gestión de gastos", "/finance/expenses", "fa-minus", 2, financeMenu);
            createSubmenu("Reportes", "Reportes financieros", "/finance/reports", "fa-chart-bar", 3, financeMenu);
        }
        
        // Menú de Documentos
        if (menuRepository.findByName("Documentos").isEmpty()) {
            Menu docsMenu = new Menu();
            docsMenu.setName("Documentos");
            docsMenu.setDescription("Gestión de documentos");
            docsMenu.setPath("/documents");
            docsMenu.setIcon("fa-file");
            docsMenu.setOrder(4);

            
            docsMenu = menuRepository.save(docsMenu);
            mainMenus.put("documents", docsMenu);
            // Info("Menú principal creado: {}", docsMenu.getName());
        }
        
        // Info("Seeder de menús completado.");
    }
    
    /**
     * Método auxiliar para crear submenús.
     */
    private void createSubmenu(String name, String description, String path, String icon, int order, Menu parent) {
        if (menuRepository.findByNameAndParentId(name, parent.getId()).isEmpty()) {
            Menu submenu = new Menu();
            submenu.setName(name);
            submenu.setDescription(description);
            submenu.setPath(path);
            submenu.setIcon(icon);
            submenu.setOrder(order);

            submenu.setParent(parent);
            
            menuRepository.save(submenu);
            // Info("Submenú creado: {} (padre: {})", name, parent.getName());
        }
    }
}
