package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.service.ActionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Caso de uso para la gestión de acciones.
 * Implementa la lógica de negocio relacionada con las acciones,
 * orquestando las operaciones entre el dominio y la infraestructura.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ActionUseCase {
    
    private final ActionService actionService;
    
    /**
     * Busca una acción por su nombre
     * 
     * @param name Nombre de la acción
     * @return Optional que contiene la acción si se encuentra
     */
    public Optional<Action> findByName(String name) {
        return actionService.findByName(name);
    }
    
    /**
     * Obtiene todas las acciones
     * 
     * @return Lista de todas las acciones
     */
    public List<Action> findAll() {
        return actionService.findAll();
    }
    
    /**
     * Crea una nueva acción
     * 
     * @param action Acción a crear
     * @return Acción creada
     */
    @Transactional
    public Action createAction(Action action) {
        log.info("Creando nueva acción: {}", action.getName());
        return actionService.createAction(action);
    }
    
    /**
     * Actualiza una acción existente
     * 
     * @param id ID de la acción a actualizar
     * @param action Datos actualizados de la acción
     * @return Acción actualizada
     */
    @Transactional
    public Action updateAction(Long id, Action action) {
        log.info("Actualizando acción con ID: {}", id);
        return actionService.updateAction(id, action);
    }
    
    /**
     * Elimina una acción por su ID
     * 
     * @param id ID de la acción a eliminar
     */
    @Transactional
    public void deleteAction(Long id) {
        log.info("Eliminando acción con ID: {}", id);
        actionService.delete(id);
    }
    
    /**
     * Busca una acción por su ID
     * 
     * @param id ID de la acción
     * @return Optional que contiene la acción si se encuentra
     */
    public Optional<Action> findById(Long id) {
        return actionService.findById(id);
    }
}
