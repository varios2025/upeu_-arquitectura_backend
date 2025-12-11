package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.UserModule;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz de servicio para la entidad UserModule en la capa de dominio.
 * Define las operaciones de negocio para las relaciones usuario-módulo.
 */
public interface UserModuleService {
    
    /**
     * Guarda una relación usuario-módulo.
     * 
     * @param userModule La relación usuario-módulo a guardar
     * @return La relación usuario-módulo guardada
     */
    UserModule saveUserModule(UserModule userModule);
    
    /**
     * Guarda una lista de relaciones usuario-módulo.
     * 
     * @param userModules Lista de relaciones usuario-módulo a guardar
     * @return Lista de relaciones usuario-módulo guardadas
     */
    List<UserModule> saveAllUserModules(List<UserModule> userModules);
    
    /**
     * Busca una relación usuario-módulo por su ID.
     * 
     * @param id ID de la relación usuario-módulo
     * @return La relación usuario-módulo encontrada, o un Optional vacío si no existe
     */
    Optional<UserModule> getUserModuleById(Long id);
    
    /**
     * Busca todas las relaciones usuario-módulo para un usuario específico.
     * 
     * @param userId ID del usuario
     * @return Lista de relaciones usuario-módulo para el usuario
     */
    List<UserModule> getUserModulesByUserId(String userId);
    
    /**
     * Busca una relación usuario-módulo específica por usuario y módulo.
     * 
     * @param userId ID del usuario
     * @param moduleId ID del módulo
     * @return La relación usuario-módulo encontrada, o un Optional vacío si no existe
     */
    Optional<UserModule> getUserModuleByUserIdAndModuleId(String userId, Long moduleId);
    
    /**
     * Elimina una relación usuario-módulo.
     * 
     * @param userModule La relación usuario-módulo a eliminar
     */
    void deleteUserModule(UserModule userModule);
    
    /**
     * Elimina una relación usuario-módulo por su ID.
     * 
     * @param id ID de la relación usuario-módulo a eliminar
     */
    void deleteUserModuleById(Long id);
    
    /**
     * Elimina todas las relaciones usuario-módulo para un usuario específico.
     * 
     * @param userId ID del usuario
     */
    void deleteUserModulesByUserId(String userId);
    
    /**
     * Busca todas las relaciones usuario-módulo para un módulo específico.
     * 
     * @param moduleId ID del módulo
     * @return Lista de relaciones usuario-módulo para el módulo
     */
    List<UserModule> getUserModulesByModuleId(Long moduleId);
}
