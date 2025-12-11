package com.example.lambfinancial.infrastructure.config;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.model.RoleModuleAction;
import com.example.lambfinancial.domain.model.UserModuleAction;
import com.example.lambfinancial.domain.service.CasbinRuleService;
import com.example.lambfinancial.domain.service.RoleModuleActionService;
import com.example.lambfinancial.domain.service.UserModuleActionService;
import com.example.lambfinancial.infrastructure.persistence.repository.CasbinRuleJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.casbin.adapter.JDBCAdapter;
import org.casbin.jcasbin.main.Enforcer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class CasbinConfig {

    private final CasbinRuleJpaRepository casbinRuleJpaRepository;
    private final CasbinRuleService casbinRuleService;
    private final RoleModuleActionService roleModuleActionService;
    private final UserModuleActionService userModuleActionService;

    @Bean
    public Enforcer casbinEnforcer(DataSource dataSource) throws Exception {
        JDBCAdapter adapter = new JDBCAdapter(dataSource);
        log.info("🔌 JDBCAdapter creado: {}", adapter);

        // Cargar modelo y políticas desde BD
        Enforcer enforcer = new Enforcer("src/main/resources/model.conf", adapter);
        enforcer.loadPolicy();

        log.info("📋 Políticas originales (cargadas desde la BD): {}", enforcer.getPolicy().size());
        if (log.isDebugEnabled()) {
            enforcer.getPolicy().forEach(p -> log.debug(" - {}", p));
        }

        // 🧼 Limpiar comillas dobles si están presentes en los valores
        // Este paso es importante porque guardamos los valores con comillas en la BD,
        // pero el enforcer necesita los valores sin comillas para evaluar correctamente
        cleanupPolicyQuotes(enforcer);
        
        log.info("✅ Políticas después de limpieza: {}", enforcer.getPolicy().size());
        if (log.isDebugEnabled()) {
            enforcer.getPolicy().forEach(p -> log.debug(" - {}", p));
        }
        
        if (enforcer.getPolicy().isEmpty()) {
            log.warn("⚠️ No se encontraron políticas para cargar en Casbin");
        }

        // Verificar el matcher activo
        String matcher = enforcer.getModel().model.get("m").get("m").value;
        log.info("🧠 Matcher activo: {}", matcher);

        return enforcer;
    }
    
    /**
     * Método para recargar las políticas de Casbin en tiempo de ejecución
     * Carga directamente desde las tablas role_module_action y user_module_action en lugar de usar casbin_rule
     * @param enforcer El enforcer de Casbin
     */
    public void reloadPolicy(Enforcer enforcer) {
        try {
            // Guardar las políticas actuales para comparar
            List<List<String>> oldPolicies = new ArrayList<>(enforcer.getPolicy());
            log.info("Políticas antes de recargar: {}", oldPolicies.size());
            
            // Limpiar todas las políticas actuales del enforcer
            enforcer.clearPolicy();
            
            // Conjunto para almacenar todas las políticas únicas
            Set<List<String>> uniquePolicies = new HashSet<>();
            
            // 1. Cargar políticas de roles
            List<RoleModuleAction> allRoleModuleActions = roleModuleActionService.getAllRoleModuleActions();
            log.info("🔍 Cargando {} relaciones desde role_module_action", allRoleModuleActions.size());
            
            for (RoleModuleAction rma : allRoleModuleActions) {
                RoleModule roleModule = rma.getRoleModule();
                Action action = rma.getAction();
                
                // Obtener el rol y el módulo
                String role = roleModule.getRole().getName();
                String module = roleModule.getModule().getCode();
                String actionName = action.getName();
                
                // Crear la política y añadirla al conjunto de políticas únicas
                List<String> policy = Arrays.asList(role, module, actionName);
                uniquePolicies.add(policy);
            }
            
            // 2. Cargar políticas de usuarios específicos
            List<UserModuleAction> allUserModuleActions = userModuleActionService.getAllUserModuleActions();
            log.info("🔍 Cargando {} relaciones desde user_module_action", allUserModuleActions.size());
            
            for (UserModuleAction uma : allUserModuleActions) {
                String userId = uma.getUserId();
                String module = uma.getModule().getCode();
                String actionName = uma.getAction().getName();
                
                // Crear la política y añadirla al conjunto de políticas únicas
                List<String> policy = Arrays.asList(userId, module, actionName);
                uniquePolicies.add(policy);
            }
            
            // Añadir todas las políticas únicas al enforcer
            for (List<String> policy : uniquePolicies) {
                enforcer.addPolicy(policy);
            }
            
            // Mostrar las políticas actuales
            List<List<String>> newPolicies = enforcer.getPolicy();
            log.info("Políticas después de recargar: {}", newPolicies.size());
            log.info("♻️ Políticas recargadas en Casbin: {} (roles + usuarios)", newPolicies.size());
            
            // Imprimir todas las políticas para depuración
            if (log.isDebugEnabled()) {
                log.debug("p: sub, obj, act: {}", newPolicies);
            }
        } catch (Exception e) {
            log.error("❌ Error al recargar políticas de Casbin: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Limpia las comillas innecesarias en los valores de las políticas
     * 
     * @param enforcer El enforcer de Casbin
     */
    private void cleanupPolicyQuotes(Enforcer enforcer) {
        if (enforcer.getModel().model.containsKey("p") && 
            enforcer.getModel().model.get("p").containsKey("p")) {
            enforcer.getModel().model.get("p").get("p").policy.forEach(policy -> {
                for (int i = 0; i < policy.size(); i++) {
                    String value = policy.get(i);
                    if (value.startsWith("\"") && value.endsWith("\"")) {
                        policy.set(i, value.substring(1, value.length() - 1));
                    }
                }
            });
        }
    }
}
