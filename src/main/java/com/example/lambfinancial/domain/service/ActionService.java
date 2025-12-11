package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.Action;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de servicio para la gestión de acciones en el dominio.
 * Define las operaciones de negocio relacionadas con las acciones,
 * independientemente de la implementación.
 */
public interface ActionService {
    /**
     * Encuentra una acción por su nombre
     * 
     * @param name Nombre de la acción
     * @return Optional que contiene la acción si se encuentra
     */
    Optional<Action> findByName(String name);
    
    /**
     * Encuentra todas las acciones en la base de datos
     * 
     * @return Lista de todas las acciones
     */
    List<Action> findAll();
    
    /**
     * Guarda una acción en la base de datos
     * 
     * @param action La acción a guardar
     * @return La acción guardada
     */
    Action save(Action action);
    
    /**
     * Elimina una acción de la base de datos
     *
     * @param id El ID de la acción a eliminar
     */
    void delete(Long id);
    
    /**
     * Crea una nueva acción
     * 
     * @param action La acción a crear
     * @return La acción creada
     */
    Action createAction(Action action);
    
    /**
     * Actualiza una acción existente
     * 
     * @param id El ID de la acción a actualizar
     * @param action Los detalles actualizados de la acción
     * @return La acción actualizada
     */
    Action updateAction(Long id, Action action);
    
    /**
     * Encuentra una acción por su ID
     * 
     * @param id ID de la acción
     * @return Optional que contiene la acción si se encuentra
     */
    Optional<Action> findById(Long id);
}
