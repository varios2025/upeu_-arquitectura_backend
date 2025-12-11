package com.example.lambfinancial.domain.repository;

import com.example.lambfinancial.domain.model.Action;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de repositorio para el modelo de dominio Action.
 * Define las operaciones disponibles para acceder y manipular acciones
 * sin exponer detalles de implementación.
 */
public interface ActionRepository {
    /**
     * Busca una acción por su nombre
     * 
     * @param name Nombre de la acción
     * @return Optional que contiene la acción si se encuentra
     */
    Optional<Action> findByName(String name);
    
    /**
     * Obtiene todas las acciones
     * 
     * @return Lista de todas las acciones
     */
    List<Action> findAll();
    
    /**
     * Guarda una acción
     * 
     * @param action Acción a guardar
     * @return Acción guardada
     */
    Action save(Action action);
    
    /**
     * Elimina una acción por su ID
     * 
     * @param id ID de la acción a eliminar
     */
    void deleteById(Long id);
    
    /**
     * Busca una acción por su ID
     * 
     * @param id ID de la acción
     * @return Optional que contiene la acción si se encuentra
     */
    Optional<Action> findById(Long id);
}
