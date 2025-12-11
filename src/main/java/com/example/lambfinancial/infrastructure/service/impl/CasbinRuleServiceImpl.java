package com.example.lambfinancial.infrastructure.service.impl;

import com.example.lambfinancial.domain.model.CasbinRule;
import com.example.lambfinancial.domain.repository.CasbinRuleRepository;
import com.example.lambfinancial.domain.service.CasbinRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio de dominio para CasbinRule.
 * Proporciona la lógica de negocio relacionada con las reglas de autorización.
 */
@Service
@Slf4j
public class CasbinRuleServiceImpl implements CasbinRuleService {

    private final CasbinRuleRepository repository;

    public CasbinRuleServiceImpl(CasbinRuleRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<CasbinRule> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<CasbinRule> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public CasbinRule save(CasbinRule rule) {
        return repository.save(rule);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
    
    @Override
    public boolean existsByPtypeAndV1(String ptype, String v1) {
        return repository.existsByPtypeAndV1(ptype, v1);
    }

    @Override
    public List<CasbinRule> findByPtypeAndV0AndV1(String ptype, String v0, String v1) {
        return repository.findByPtypeAndV0AndV1(ptype, v0, v1);
    }

    @Override
    public List<CasbinRule> findByPtype(String ptype) {
        return repository.findByPtype(ptype);
    }
    
    @Override
    public List<CasbinRule> findByPtypeAndV1(String ptype, String v1) {
        return repository.findByPtypeAndV1(ptype, v1);
    }

    @Override
    public void deleteByPtypeAndV0AndV1(String ptype, String v0, String v1) {
        // Primero contamos cuántas políticas coinciden con los criterios
        List<CasbinRule> rules = repository.findByPtypeAndV0AndV1(ptype, v0, v1);
        int count = rules.size();
        
        // Luego eliminamos las políticas
        repository.deleteByPtypeAndV0AndV1(ptype, v0, v1);
        
        // Registramos la operación
        log.info("Se eliminaron {} políticas con ptype={}, v0={}, v1={}", count, ptype, v0, v1);
    }
    
    @Override
    public Optional<CasbinRule> findByPtypeAndV0AndV1AndV2(String ptype, String v0, String v1, String v2) {
        return repository.findByPtypeAndV0AndV1AndV2(ptype, v0, v1, v2);
    }

    @Override
    public CasbinRule addPolicy(String subject, String resource, String action) {
        // Verificar si la política ya existe
        List<CasbinRule> existingRules = findByPtypeAndV0AndV1("p", subject, resource);
        for (CasbinRule rule : existingRules) {
            if (action.equals(rule.getV2())) {
                return rule;
            }
        }
        
        // Crear nueva regla
        CasbinRule rule = new CasbinRule();
        rule.setPtype("p");
        rule.setV0(subject);
        rule.setV1(resource);
        rule.setV2(action);
        
        return repository.save(rule);
    }

    @Override
    public void removePolicy(String subject, String resource, String action) {
        // Buscar reglas que coincidan con los criterios
        List<CasbinRule> rules = findByPtypeAndV0AndV1("p", subject, resource);
        int removedCount = 0;
        
        // Filtrar por acción y eliminar todas las coincidencias
        for (CasbinRule rule : rules) {
            if (action.equals(rule.getV2())) {
                repository.deleteById(rule.getId());
                removedCount++;
            }
        }
        
        if (removedCount > 0) {
            log.info("Se eliminaron {} políticas para: {}, {}, {}", removedCount, subject, resource, action);
        } else {
            log.warn("No se encontraron políticas para eliminar: {}, {}, {}", subject, resource, action);
        }
    }
}
