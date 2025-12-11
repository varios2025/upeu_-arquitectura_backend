package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.Document;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz de servicio para la gestión de documentos en el dominio.
 * Define las operaciones de negocio relacionadas con los documentos,
 * independientemente de la implementación.
 */
public interface DocumentService {
    /**
     * Encuentra un documento por su ID
     * 
     * @param id ID del documento
     * @return Optional que contiene el documento si se encuentra
     */
    Optional<Document> findById(Long id);
    
    /**
     * Encuentra un documento por su nombre
     * 
     * @param name Nombre del documento
     * @return Optional que contiene el documento si se encuentra
     */
    Optional<Document> findByName(String name);
    
    /**
     * Encuentra todos los documentos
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
    void delete(Long id);
    
    /**
     * Crea un nuevo documento a partir de un archivo
     * 
     * @param file Archivo a guardar
     * @param name Nombre del documento
     * @param description Descripción del documento
     * @param createdBy Usuario que crea el documento
     * @return Documento creado
     * @throws IOException Si ocurre un error al leer el archivo
     */
    Document createDocument(MultipartFile file, String name, String description, String createdBy) throws IOException;
    
    /**
     * Actualiza un documento existente
     * 
     * @param id ID del documento a actualizar
     * @param file Archivo actualizado (opcional)
     * @param name Nombre actualizado del documento
     * @param description Descripción actualizada del documento
     * @param updatedBy Usuario que actualiza el documento
     * @return Documento actualizado
     * @throws IOException Si ocurre un error al leer el archivo
     */
    Document updateDocument(Long id, MultipartFile file, String name, String description, String updatedBy) throws IOException;
    
    /**
     * Obtiene el contenido de un documento
     * 
     * @param id ID del documento
     * @return Documento con su contenido
     */
    Document getDocumentContent(Long id);
}
