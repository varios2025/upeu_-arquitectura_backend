package com.example.lambfinancial.infrastructure.service.impl;

import com.example.lambfinancial.domain.model.UserModule;
import com.example.lambfinancial.domain.repository.UserModuleRepository;
import com.example.lambfinancial.domain.service.UserModuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio UserModuleService.
 * Proporciona la lógica de negocio para las operaciones con relaciones usuario-módulo.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserModuleServiceImpl implements UserModuleService {

    private final UserModuleRepository userModuleRepository;

    @Override
    @Transactional
    public UserModule saveUserModule(UserModule userModule) {
        log.info("Guardando relación usuario-módulo para el usuario: {}", userModule.getUserId());
        return userModuleRepository.save(userModule);
    }

    @Override
    @Transactional
    public List<UserModule> saveAllUserModules(List<UserModule> userModules) {
        log.info("Guardando {} relaciones usuario-módulo", userModules.size());
        return userModuleRepository.saveAll(userModules);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserModule> getUserModuleById(Long id) {
        log.info("Buscando relación usuario-módulo por ID: {}", id);
        return userModuleRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserModule> getUserModulesByUserId(String userId) {
        log.info("Buscando relaciones usuario-módulo para el usuario: {}", userId);
        return userModuleRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserModule> getUserModuleByUserIdAndModuleId(String userId, Long moduleId) {
        log.info("Buscando relación usuario-módulo para el usuario: {} y módulo: {}", userId, moduleId);
        return userModuleRepository.findByUserIdAndModuleId(userId, moduleId);
    }

    @Override
    @Transactional
    public void deleteUserModule(UserModule userModule) {
        log.info("Eliminando relación usuario-módulo: {}", userModule.getId());
        userModuleRepository.delete(userModule);
    }

    @Override
    @Transactional
    public void deleteUserModuleById(Long id) {
        log.info("Eliminando relación usuario-módulo por ID: {}", id);
        userModuleRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteUserModulesByUserId(String userId) {
        log.info("Eliminando todas las relaciones usuario-módulo para el usuario: {}", userId);
        userModuleRepository.deleteByUserId(userId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UserModule> getUserModulesByModuleId(Long moduleId) {
        log.info("Buscando relaciones usuario-módulo para el módulo: {}", moduleId);
        return userModuleRepository.findByModuleId(moduleId);
    }
}
