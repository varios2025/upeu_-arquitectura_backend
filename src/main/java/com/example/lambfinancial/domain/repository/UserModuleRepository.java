package com.example.lambfinancial.domain.repository;

import com.example.lambfinancial.domain.model.UserModule;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz de repositorio para la entidad UserModule en la capa de dominio.
 * Define las operaciones de acceso a datos para las relaciones usuario-módulo.
 */
public interface UserModuleRepository {
    
    /**
     * Guarda una relación usuario-módulo.
     * 
     * @param userModule La relación usuario-módulo a guardar
     * @return La relación usuario-módulo guardada
     */
    UserModule save(UserModule userModule);
    
    /**
     * Guarda una lista de relaciones usuario-módulo.
     * 
     * @param userModules Lista de relaciones usuario-módulo a guardar
     * @return Lista de relaciones usuario-módulo guardadas
     */
    List<UserModule> saveAll(List<UserModule> userModules);
    
    /**
     * Busca una relación usuario-módulo por su ID.
     * 
     * @param id ID de la relación usuario-módulo
     * @return La relación usuario-módulo encontrada, o un Optional vacío si no existe
     */
    Optional<UserModule> findById(Long id);
    
    /**
     * Busca todas las relaciones usuario-módulo para un usuario específico.
     * 
     * @param userId ID del usuario
     * @return Lista de relaciones usuario-módulo para el usuario
     */
    List<UserModule> findByUserId(String userId);
    
    /**
     * Busca una relación usuario-módulo específica por usuario y módulo.
     * 
     * @param userId ID del usuario
     * @param moduleId ID del módulo
     * @return La relación usuario-módulo encontrada, o un Optional vacío si no existe
     */
    Optional<UserModule> findByUserIdAndModuleId(String userId, Long moduleId);
    
    /**
     * Elimina una relación usuario-módulo.
     * 
     * @param userModule La relación usuario-módulo a eliminar
     */
    void delete(UserModule userModule);
    
    /**
     * Elimina una relación usuario-módulo por su ID.
     * 
     * @param id ID de la relación usuario-módulo a eliminar
     */
    void deleteById(Long id);
    
    /**
     * Elimina todas las relaciones usuario-módulo para un usuario específico.
     * 
     * @param userId ID del usuario
     */
    void deleteByUserId(String userId);
    
    /**
     * Busca todas las relaciones usuario-módulo para un módulo específico.
     * 
     * @param moduleId ID del módulo
     * @return Lista de relaciones usuario-módulo para el módulo
     */
    List<UserModule> findByModuleId(Long moduleId);
}
