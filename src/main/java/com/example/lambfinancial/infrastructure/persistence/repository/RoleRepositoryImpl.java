package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.domain.model.Role;
import com.example.lambfinancial.domain.repository.RoleRepository;
import com.example.lambfinancial.infrastructure.persistence.entity.RoleEntity;
import com.example.lambfinancial.infrastructure.persistence.mapper.RoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio de dominio para Role.
 * Actúa como un adaptador entre el dominio y la infraestructura de persistencia.
 */
@Repository
@RequiredArgsConstructor
public class RoleRepositoryImpl implements RoleRepository {

    private final RoleJpaRepository roleJpaRepository;
    private final RoleMapper roleMapper;

    @Override
    public Optional<Role> findByName(String name) {
        return roleJpaRepository.findByName(name)
                .map(roleMapper::entityToModel);
    }

    @Override
    public List<Role> findAll() {
        return roleMapper.entitiesToModels(roleJpaRepository.findAll());
    }

    @Override
    public Role save(Role role) {
        RoleEntity roleEntity = roleMapper.modelToEntity(role);
        RoleEntity savedEntity = roleJpaRepository.save(roleEntity);
        return roleMapper.entityToModel(savedEntity);
    }

    @Override
    public void deleteById(Long id) {
        roleJpaRepository.deleteById(id);
    }

    @Override
    public Optional<Role> findById(Long id) {
        return roleJpaRepository.findById(id)
                .map(roleMapper::entityToModel);
    }
}
