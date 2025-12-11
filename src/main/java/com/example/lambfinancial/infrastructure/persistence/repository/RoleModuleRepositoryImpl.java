package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.model.RoleModule;
import com.example.lambfinancial.domain.repository.RoleModuleRepository;
import com.example.lambfinancial.infrastructure.persistence.mapper.ModuleMapper;
import com.example.lambfinancial.infrastructure.persistence.mapper.RoleModuleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio de dominio RoleModuleRepository.
 * Conecta el dominio con la capa de persistencia utilizando JPA.
 */
@Repository
@RequiredArgsConstructor
public class RoleModuleRepositoryImpl implements RoleModuleRepository {

    private final RoleModuleJpaRepository roleModuleJpaRepository;
    private final RoleModuleMapper roleModuleMapper;
    private final ModuleMapper moduleMapper;

    @Override
    public List<RoleModule> findAll() {
        return roleModuleMapper.toDomainList(roleModuleJpaRepository.findAll());
    }

    @Override
    public Optional<RoleModule> findById(Long id) {
        return roleModuleJpaRepository.findById(id)
                .map(roleModuleMapper::toDomain);
    }

    @Override
    public RoleModule save(RoleModule roleModule) {
        return roleModuleMapper.toDomain(
                roleModuleJpaRepository.save(
                        roleModuleMapper.toEntity(roleModule)
                )
        );
    }

    @Override
    public void deleteById(Long id) {
        roleModuleJpaRepository.deleteById(id);
    }

    @Override
    public List<RoleModule> findByRoleId(Long roleId) {
        return roleModuleMapper.toDomainList(
                roleModuleJpaRepository.findByRoleId(roleId)
        );
    }

    @Override
    public List<RoleModule> findByModuleId(Long moduleId) {
        return roleModuleMapper.toDomainList(
                roleModuleJpaRepository.findByModuleId(moduleId)
        );
    }

    @Override
    public List<Module> findActiveModulesByRoleId(Long roleId) {
        return moduleMapper.entitiesToModels(
                roleModuleJpaRepository.findActiveModulesByRoleId(roleId)
        );
    }

    @Override
    public List<Module> findActiveModulesByRoleName(String roleName) {
        return moduleMapper.entitiesToModels(
                roleModuleJpaRepository.findActiveModulesByRoleName(roleName)
        );
    }

    @Override
    public List<Module> findActiveModulesByRoleNames(List<String> roleNames) {
        return moduleMapper.entitiesToModels(
                roleModuleJpaRepository.findActiveModulesByRoleNames(roleNames)
        );
    }

    @Override
    public void deleteByRoleId(Long roleId) {
        roleModuleJpaRepository.deleteByRoleId(roleId);
    }
    
    @Override
    public Optional<RoleModule> findByRoleIdAndModuleId(Long roleId, Long moduleId) {
        return roleModuleJpaRepository.findByRoleIdAndModuleId(roleId, moduleId)
                .map(roleModuleMapper::toDomain);
    }
    
    @Override
    public Optional<RoleModule> findByRoleNameAndModuleName(String roleName, String moduleName) {
        return roleModuleJpaRepository.findByRoleNameAndModuleName(roleName, moduleName)
                .map(roleModuleMapper::toDomain);
    }
}
