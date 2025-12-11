package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.domain.model.CasbinRule;
import com.example.lambfinancial.domain.repository.CasbinRuleRepository;
import com.example.lambfinancial.infrastructure.persistence.entity.CasbinRuleEntity;
import com.example.lambfinancial.infrastructure.persistence.mapper.CasbinRuleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio de dominio para CasbinRule.
 * Actúa como un adaptador entre el dominio y la infraestructura de persistencia.
 */
@Repository
@RequiredArgsConstructor
public class CasbinRuleRepositoryImpl implements CasbinRuleRepository {

    private final CasbinRuleJpaRepository casbinRuleJpaRepository;
    private final CasbinRuleMapper casbinRuleMapper;

    @Override
    public boolean existsByPtypeAndV1(String ptype, String v1) {
        return casbinRuleJpaRepository.existsByPtypeAndV1(ptype, v1);
    }

    @Override
    public List<CasbinRule> findByPtypeAndV0AndV1(String ptype, String v0, String v1) {
        return casbinRuleMapper.entitiesToModels(
                casbinRuleJpaRepository.findByPtypeAndV0AndV1(ptype, v0, v1));
    }

    @Override
    public List<CasbinRule> findAll() {
        return casbinRuleMapper.entitiesToModels(casbinRuleJpaRepository.findAll());
    }

    @Override
    public CasbinRule save(CasbinRule rule) {
        CasbinRuleEntity entity = casbinRuleMapper.modelToEntity(rule);
        CasbinRuleEntity savedEntity = casbinRuleJpaRepository.save(entity);
        return casbinRuleMapper.entityToModel(savedEntity);
    }

    @Override
    public void deleteById(Long id) {
        casbinRuleJpaRepository.deleteById(id);
    }

    @Override
    public Optional<CasbinRule> findById(Long id) {
        return casbinRuleJpaRepository.findById(id)
                .map(casbinRuleMapper::entityToModel);
    }

    @Override
    public List<CasbinRule> findByPtype(String ptype) {
        return casbinRuleMapper.entitiesToModels(
                casbinRuleJpaRepository.findByPtype(ptype));
    }
    
    @Override
    public List<CasbinRule> findByPtypeAndV1(String ptype, String v1) {
        return casbinRuleMapper.entitiesToModels(
                casbinRuleJpaRepository.findByPtypeAndV1(ptype, v1));
    }

    @Override
    @Transactional
    public void deleteByPtypeAndV0AndV1(String ptype, String v0, String v1) {
        casbinRuleJpaRepository.deleteByPtypeAndV0AndV1(ptype, v0, v1);
    }
    
    @Override
    public Optional<CasbinRule> findByPtypeAndV0AndV1AndV2(String ptype, String v0, String v1, String v2) {
        return casbinRuleJpaRepository.findByPtypeAndV0AndV1AndV2(ptype, v0, v1, v2)
                .map(casbinRuleMapper::entityToModel);
    }
}
