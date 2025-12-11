package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.model.Document;
import com.example.lambfinancial.domain.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Caso de uso para la gestión de documentos.
 * Implementa la lógica de negocio relacionada con los documentos,
 * orquestando las operaciones entre el dominio y la infraestructura.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentUseCase {
    
    private final DocumentService documentService;
    
    /**
     * Busca un documento por su ID
     * 
     * @param id ID del documento
     * @return Optional que contiene el documento si se encuentra
     */
    public Optional<Document> findById(Long id) {
        return documentService.findById(id);
    }
    
    /**
     * Busca un documento por su nombre
     * 
     * @param name Nombre del documento
     * @return Optional que contiene el documento si se encuentra
     */
    public Optional<Document> findByName(String name) {
        return documentService.findByName(name);
    }
    
    /**
     * Obtiene todos los documentos
     * 
     * @return Lista de todos los documentos
     */
    public List<Document> findAll() {
        return documentService.findAll();
    }
    
    /**
     * Crea un nuevo documento
     * 
     * @param file Archivo a guardar
     * @param name Nombre del documento
     * @param description Descripción del documento
     * @param createdBy Usuario que crea el documento
     * @return Documento creado
     * @throws IOException Si ocurre un error al leer el archivo
     */
    @Transactional
    public Document createDocument(MultipartFile file, String name, String description, String createdBy) throws IOException {
        log.info("Creando nuevo documento: {}", name);
        return documentService.createDocument(file, name, description, createdBy);
    }
    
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
    @Transactional
    public Document updateDocument(Long id, MultipartFile file, String name, String description, String updatedBy) throws IOException {
        log.info("Actualizando documento con ID: {}", id);
        return documentService.updateDocument(id, file, name, description, updatedBy);
    }
    
    /**
     * Elimina un documento por su ID
     * 
     * @param id ID del documento a eliminar
     */
    @Transactional
    public void deleteDocument(Long id) {
        log.info("Eliminando documento con ID: {}", id);
        documentService.delete(id);
    }
    
    /**
     * Obtiene el contenido de un documento
     * 
     * @param id ID del documento
     * @return Documento con su contenido
     */
    public Document getDocumentContent(Long id) {
        return documentService.getDocumentContent(id);
    }
}
