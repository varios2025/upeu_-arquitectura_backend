package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.repository.ModuleRepository;
import com.example.lambfinancial.infrastructure.persistence.entity.ModuleEntity;
import com.example.lambfinancial.infrastructure.persistence.mapper.ModuleMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementación del repositorio de dominio para Module.
 * Actúa como un adaptador entre el dominio y la infraestructura de persistencia.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class ModuleRepositoryImpl implements ModuleRepository {

    private final ModuleJpaRepository moduleJpaRepository;
    private final ModuleMapper moduleMapper;
    
    @PersistenceContext
    private EntityManager entityManager;



    @Override
    public Optional<Module> findByName(String name) {
        return moduleJpaRepository.findByName(name)
                .map(moduleMapper::entityToModel);
    }

    @Override
    public List<Module> findAll() {
        return moduleMapper.entitiesToModels(moduleJpaRepository.findAll());
    }

    @Override
    public Module save(Module module) {
        ModuleEntity moduleEntity = moduleMapper.modelToEntity(module);
        ModuleEntity savedEntity = moduleJpaRepository.save(moduleEntity);
        return moduleMapper.entityToModel(savedEntity);
    }

    @Override
    public void deleteById(Long id) {
        moduleJpaRepository.deleteById(id);
    }

    @Override
    public Optional<Module> findById(Long id) {
        return moduleJpaRepository.findById(id)
                .map(moduleMapper::entityToModel);
    }

    @Override
    public List<Module> findByParentIsNull() {
        return moduleMapper.entitiesToModels(moduleJpaRepository.findByParentIsNull());
    }

    @Override
    public List<Module> findByParentId(Long parentId) {
        return moduleMapper.entitiesToModels(moduleJpaRepository.findByParentId(parentId));
    }

    @Override
    public Optional<Module> findByCode(String code) {
        return moduleJpaRepository.findByCode(code)
                .map(moduleMapper::entityToModel);
    }
    
    @Override
    public List<Module> findVisibleModulesByRoleName(String roleName) {
        String jpql = "SELECT DISTINCT m FROM ModuleEntity m " +
                     "JOIN RoleModuleEntity rm ON m.id = rm.module.id " +
                     "WHERE rm.role.name = :roleName " +
                     "AND m.visible = true " +
                     "ORDER BY m.order ASC";
        
        List<ModuleEntity> moduleEntities = entityManager.createQuery(jpql, ModuleEntity.class)
                .setParameter("roleName", roleName)
                .getResultList();
        
        return moduleMapper.entitiesToModels(moduleEntities);
    }
    
    @Override
    public List<Module> findVisibleModulesByRoleNames(List<String> roleNames) {
        // 1. Primero obtenemos los IDs de los roles por su nombre
        String roleQuery = "SELECT r.id FROM RoleEntity r WHERE r.name IN :roleNames";
        List<Long> roleIds = entityManager.createQuery(roleQuery, Long.class)
                .setParameter("roleNames", roleNames)
                .getResultList();
        
        if (roleIds.isEmpty()) {
            log.warn("No se encontraron IDs de roles para los nombres: {}", roleNames);
            return Collections.emptyList();
        }
        
        log.info("IDs de roles encontrados: {} para los nombres: {}", roleIds, roleNames);
        
        // 2. Primero obtenemos los módulos directamente asociados a esos roles
        String directModuleQuery = "SELECT DISTINCT m FROM ModuleEntity m " +
                            "JOIN RoleModuleEntity rm ON m.id = rm.module.id " +
                            "WHERE rm.role.id IN :roleIds " +
                            "AND m.visible = true";
        
        List<ModuleEntity> directModuleEntities = entityManager.createQuery(directModuleQuery, ModuleEntity.class)
                .setParameter("roleIds", roleIds)
                .getResultList();
        
        log.info("Módulos directamente asociados: {} para los roles: {}", directModuleEntities.size(), roleNames);
        
        // 3. Extraer los IDs de los módulos directamente asociados
        List<Long> directModuleIds = directModuleEntities.stream()
                .map(ModuleEntity::getId)
                .collect(Collectors.toList());
        
        if (directModuleIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 4. Obtener todos los módulos visibles para construir el árbol completo
        String allVisibleModulesQuery = "SELECT DISTINCT m FROM ModuleEntity m WHERE m.visible = true ORDER BY m.order ASC";
        List<ModuleEntity> allVisibleModules = entityManager.createQuery(allVisibleModulesQuery, ModuleEntity.class)
                .getResultList();
        
        log.info("Total de módulos visibles en el sistema: {}", allVisibleModules.size());
        
        // 5. Filtrar los módulos que deben mostrarse al usuario basado en los permisos
        // Esto incluye los módulos directamente asociados y toda su jerarquía descendente
        List<ModuleEntity> accessibleModules = new ArrayList<>();
        
        // Primero añadimos los módulos directamente asociados
        accessibleModules.addAll(directModuleEntities);
        
        // Luego añadimos recursivamente todos los descendientes de los módulos con permisos
        addDescendantModules(accessibleModules, allVisibleModules, directModuleIds);
        
        // Eliminar duplicados
        List<ModuleEntity> uniqueAccessibleModules = accessibleModules.stream()
                .distinct()
                .sorted(Comparator.comparing(ModuleEntity::getOrder))
                .collect(Collectors.toList());
        
        log.info("Total de módulos accesibles (directos + descendientes): {} para los roles: {}", 
                uniqueAccessibleModules.size(), roleNames);
        
        return moduleMapper.entitiesToModels(uniqueAccessibleModules);
    }
    
    /**
     * Método auxiliar para añadir recursivamente todos los módulos descendientes
     * de los módulos con permisos directos.
     * 
     * @param result Lista donde se añadirán los módulos encontrados
     * @param allModules Todos los módulos visibles del sistema
     * @param parentIds IDs de los módulos padre para los que buscar hijos
     */
    private void addDescendantModules(List<ModuleEntity> result, List<ModuleEntity> allModules, List<Long> parentIds) {
        // Encontrar los módulos hijos directos de los módulos con los IDs dados
        List<ModuleEntity> children = allModules.stream()
                .filter(m -> m.getParent() != null && parentIds.contains(m.getParent().getId()))
                .collect(Collectors.toList());
        
        if (children.isEmpty()) {
            return; // No hay más hijos, terminamos la recursión
        }
        
        // Añadir los hijos encontrados al resultado
        result.addAll(children);
        
        // Obtener los IDs de los hijos para buscar sus propios hijos (nietos)
        List<Long> childIds = children.stream()
                .map(ModuleEntity::getId)
                .collect(Collectors.toList());
        
        // Llamada recursiva para añadir los hijos de los hijos (nietos)
        addDescendantModules(result, allModules, childIds);
    }
}
