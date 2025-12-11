package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.model.CasbinRule;
import com.example.lambfinancial.domain.service.CasbinRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Caso de uso para la gestión de reglas Casbin.
 * Implementa la lógica de negocio relacionada con las reglas de autorización,
 * orquestando las operaciones entre el dominio y la infraestructura.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CasbinRuleUseCase {
    
    private final CasbinRuleService casbinRuleService;
    
    /**
     * Verifica si existe una regla con el tipo y valor v1 especificados
     * 
     * @param ptype Tipo de regla
     * @param v1 Valor v1 de la regla
     * @return true si existe la regla, false en caso contrario
     */
    public boolean existsByPtypeAndV1(String ptype, String v1) {
        return casbinRuleService.existsByPtypeAndV1(ptype, v1);
    }
    
    /**
     * Busca reglas por tipo y valores
     * 
     * @param ptype Tipo de regla
     * @param v0 Valor v0 de la regla
     * @param v1 Valor v1 de la regla
     * @return Lista de reglas que coinciden con los criterios
     */
    public List<CasbinRule> findByPtypeAndV0AndV1(String ptype, String v0, String v1) {
        return casbinRuleService.findByPtypeAndV0AndV1(ptype, v0, v1);
    }
    
    /**
     * Obtiene todas las reglas
     * 
     * @return Lista de todas las reglas
     */
    public List<CasbinRule> findAll() {
        return casbinRuleService.findAll();
    }
    
    /**
     * Guarda una regla
     * 
     * @param rule Regla a guardar
     * @return Regla guardada
     */
    @Transactional
    public CasbinRule save(CasbinRule rule) {
        return casbinRuleService.save(rule);
    }
    
    /**
     * Elimina una regla por su ID
     * 
     * @param id ID de la regla a eliminar
     */
    @Transactional
    public void deleteById(Long id) {
        casbinRuleService.deleteById(id);
    }
    
    /**
     * Busca una regla por su ID
     * 
     * @param id ID de la regla
     * @return Optional que contiene la regla si se encuentra
     */
    public Optional<CasbinRule> findById(Long id) {
        return casbinRuleService.findById(id);
    }
    
    /**
     * Busca reglas por tipo
     * 
     * @param ptype Tipo de regla
     * @return Lista de reglas que coinciden con el tipo
     */
    public List<CasbinRule> findByPtype(String ptype) {
        return casbinRuleService.findByPtype(ptype);
    }
    
    /**
     * Elimina reglas por tipo y valores
     * 
     * @param ptype Tipo de regla
     * @param v0 Valor v0 de la regla
     * @param v1 Valor v1 de la regla
     */
    @Transactional
    public void deleteByPtypeAndV0AndV1(String ptype, String v0, String v1) {
        casbinRuleService.deleteByPtypeAndV0AndV1(ptype, v0, v1);
    }
    
    /**
     * Añade una política de permiso
     * 
     * @param subject Sujeto (rol o usuario)
     * @param resource Recurso
     * @param action Acción
     * @return Regla creada
     */
    @Transactional
    public CasbinRule addPolicy(String subject, String resource, String action) {
        log.info("Añadiendo política: {}, {}, {}", subject, resource, action);
        return casbinRuleService.addPolicy(subject, resource, action);
    }
    
    /**
     * Elimina una política de permiso
     * 
     * @param subject Sujeto (rol o usuario)
     * @param resource Recurso
     * @param action Acción
     */
    @Transactional
    public void removePolicy(String subject, String resource, String action) {
        log.info("Eliminando política: {}, {}, {}", subject, resource, action);
        casbinRuleService.removePolicy(subject, resource, action);
    }
    
    /**
     * Actualiza el recurso (objeto) en todas las políticas existentes
     * 
     * @param oldResource El recurso antiguo a reemplazar
     * @param newResource El nuevo recurso
     * @return Número de políticas actualizadas
     */
    @Transactional
    public int updateResourceInPolicies(String oldResource, String newResource) {
        log.info("Actualizando recurso en políticas: {} -> {}", oldResource, newResource);
        
        // Buscar todas las reglas que usan el recurso antiguo
        List<CasbinRule> rulesToUpdate = casbinRuleService.findByPtypeAndV1("p", oldResource);
        int updatedCount = 0;
        
        for (CasbinRule rule : rulesToUpdate) {
            // Crear una nueva regla con el nuevo recurso
            CasbinRule newRule = new CasbinRule();
            newRule.setPtype(rule.getPtype());
            newRule.setV0(rule.getV0());     // Subject (rol)
            newRule.setV1(newResource);      // Resource (objeto/módulo)
            newRule.setV2(rule.getV2());     // Action (acción)
            newRule.setV3(rule.getV3());
            newRule.setV4(rule.getV4());
            newRule.setV5(rule.getV5());
            
            // Guardar la nueva regla
            casbinRuleService.save(newRule);
            
            // Eliminar la regla antigua
            casbinRuleService.deleteById(rule.getId());
            
            updatedCount++;
        }
        
        log.info("Se actualizaron {} políticas de Casbin", updatedCount);
        return updatedCount;
    }
    
    /**
     * Elimina políticas duplicadas en Casbin
     * Este método busca y elimina políticas que tienen exactamente los mismos valores
     * para ptype, v0 (subject), v1 (resource) y v2 (action)
     * 
     * @return Número de políticas duplicadas eliminadas
     */
    @Transactional
    public int removeDuplicatePolicies() {
        log.info("Iniciando limpieza de políticas duplicadas en Casbin");
        int removedCount = 0;
        
        // Obtener todas las políticas
        List<CasbinRule> allRules = casbinRuleService.findAll();
        
        // Mapa para detectar duplicados: clave = "ptype:v0:v1:v2", valor = lista de reglas
        Map<String, List<CasbinRule>> policyMap = new HashMap<>();
        
        // Agrupar las políticas por su clave compuesta
        for (CasbinRule rule : allRules) {
            String key = String.format("%s:%s:%s:%s", 
                    rule.getPtype(), rule.getV0(), rule.getV1(), rule.getV2());
            
            if (!policyMap.containsKey(key)) {
                policyMap.put(key, new ArrayList<>());
            }
            
            policyMap.get(key).add(rule);
        }
        
        // Eliminar duplicados (mantener solo la primera ocurrencia)
        for (Map.Entry<String, List<CasbinRule>> entry : policyMap.entrySet()) {
            List<CasbinRule> rules = entry.getValue();
            
            if (rules.size() > 1) {
                log.info("Encontradas {} políticas duplicadas para {}", rules.size(), entry.getKey());
                
                // Mantener la primera regla, eliminar las demás
                for (int i = 1; i < rules.size(); i++) {
                    CasbinRule duplicateRule = rules.get(i);
                    casbinRuleService.deleteById(duplicateRule.getId());
                    removedCount++;
                }
            }
        }
        
        log.info("Se eliminaron {} políticas duplicadas de Casbin", removedCount);
        return removedCount;
    }
    
    /**
     * Sincroniza completamente las políticas de Casbin para un rol y módulo específicos
     * Este método elimina todas las políticas existentes para el rol y módulo y luego añade
     * las nuevas políticas especificadas
     * 
     * @param role El rol (subject)
     * @param module El módulo (resource)
     * @param actions Lista de acciones a asignar
     * @return Número de políticas creadas
     */
    @Transactional
    public int syncPolicies(String role, String module, List<String> actions) {
        log.info("Sincronizando políticas para rol={}, módulo={}", role, module);
        
        // 1. Eliminar todas las políticas existentes para este rol y módulo
        List<CasbinRule> existingRules = casbinRuleService.findByPtypeAndV0AndV1("p", role, module);
        log.info("Eliminando {} políticas existentes para rol={}, módulo={}", 
                existingRules.size(), role, module);
        
        for (CasbinRule rule : existingRules) {
            casbinRuleService.deleteById(rule.getId());
        }
        
        // 2. Añadir las nuevas políticas
        int createdCount = 0;
        for (String action : actions) {
            CasbinRule newRule = new CasbinRule();
            newRule.setPtype("p");
            newRule.setV0(role);      // Subject (rol)
            newRule.setV1(module);    // Resource (módulo)
            newRule.setV2(action);    // Action (acción)
            
            casbinRuleService.save(newRule);
            createdCount++;
        }
        
        log.info("Se crearon {} nuevas políticas para rol={}, módulo={}", 
                createdCount, role, module);
        return createdCount;
    }
    
    /**
     * Elimina todas las políticas asociadas a un módulo específico
     * 
     * @param moduleCode Código del módulo
     * @return Número de políticas eliminadas
     */
    @Transactional
    public int deleteAllModulePolicies(String moduleCode) {
        log.info("Eliminando todas las políticas para el módulo: {}", moduleCode);
        
        // Buscar todas las reglas que usan el módulo como recurso
        List<CasbinRule> rulesToDelete = casbinRuleService.findByPtypeAndV1("p", moduleCode);
        int deletedCount = 0;
        
        // Registrar las políticas que se van a eliminar para depuración
        for (CasbinRule rule : rulesToDelete) {
            log.info("Eliminando política: {} {} {} {}", 
                    rule.getPtype(), rule.getV0(), rule.getV1(), rule.getV2());
            casbinRuleService.deleteById(rule.getId());
            deletedCount++;
        }
        
        log.info("Se eliminaron {} políticas para el módulo {}", deletedCount, moduleCode);
        return deletedCount;
    }
}
