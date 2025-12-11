package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.domain.model.Menu;
import com.example.lambfinancial.domain.repository.MenuRepository;
import com.example.lambfinancial.infrastructure.persistence.entity.MenuEntity;
import com.example.lambfinancial.infrastructure.persistence.mapper.MenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio de dominio MenuRepository.
 * Conecta el dominio con la capa de persistencia utilizando JPA.
 */
@Repository
@RequiredArgsConstructor
public class MenuRepositoryImpl implements MenuRepository {

    private final MenuJpaRepository menuJpaRepository;
    private final MenuMapper menuMapper;

    @Override
    public List<Menu> findAll() {
        return menuMapper.toDomainList(menuJpaRepository.findAll());
    }

    @Override
    public Optional<Menu> findById(Long id) {
        return menuJpaRepository.findById(id)
                .map(menuMapper::toDomain);
    }

    @Override
    public Menu save(Menu menu) {
        MenuEntity menuEntity = menuMapper.toEntity(menu);
        MenuEntity savedEntity = menuJpaRepository.save(menuEntity);
        return menuMapper.toDomain(savedEntity);
    }

    @Override
    public void deleteById(Long id) {
        menuJpaRepository.deleteById(id);
    }

    @Override
    public List<Menu> findByParentId(Long parentId) {
        return menuMapper.toDomainList(menuJpaRepository.findByParentId(parentId));
    }

    @Override
    public List<Menu> findRootMenus() {
        return menuMapper.toDomainList(menuJpaRepository.findRootMenus());
    }

    @Override
    public Optional<Menu> findByName(String name) {
        return menuJpaRepository.findByName(name)
                .map(menuMapper::toDomain);
    }

    @Override
    public Optional<Menu> findByNameAndParentId(String name, Long parentId) {
        return menuJpaRepository.findByNameAndParentId(name, parentId)
                .map(menuMapper::toDomain);
    }
}
