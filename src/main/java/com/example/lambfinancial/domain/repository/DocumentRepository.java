package com.example.lambfinancial.domain.repository;

import com.example.lambfinancial.domain.model.Document;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz de repositorio para el modelo de dominio Document.
 * Define las operaciones disponibles para acceder y manipular documentos
 * sin exponer detalles de implementación.
 */
public interface DocumentRepository {
    /**
     * Busca un documento por su ID
     * 
     * @param id ID del documento
     * @return Optional que contiene el documento si se encuentra
     */
    Optional<Document> findById(Long id);
    
    /**
     * Busca un documento por su nombre
     * 
     * @param name Nombre del documento
     * @return Optional que contiene el documento si se encuentra
     */
    Optional<Document> findByName(String name);
    
    /**
     * Obtiene todos los documentos
     * 
     * @return Lista de todos los documentos
     */
    List<Document> findAll();
    
    /**
     * Guarda un documento
     * 
     * @param document Documento a guardar
     * @return Documento guardado
     */
    Document save(Document document);
    
    /**
     * Elimina un documento por su ID
     * 
     * @param id ID del documento a eliminar
     */
    void deleteById(Long id);
}
