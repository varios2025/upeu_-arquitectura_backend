package com.example.lambfinancial.infrastructure.service.impl;

import com.example.lambfinancial.domain.model.Document;
import com.example.lambfinancial.domain.repository.DocumentRepository;
import com.example.lambfinancial.domain.service.DocumentService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio de dominio para Document.
 * Proporciona la lógica de negocio relacionada con los documentos.
 */
@Service
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository repository;

    public DocumentServiceImpl(DocumentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Document> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<Document> findByName(String name) {
        return repository.findByName(name);
    }

    @Override
    public List<Document> findAll() {
        return repository.findAll();
    }

    @Override
    public Document save(Document document) {
        return repository.save(document);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public Document createDocument(MultipartFile file, String name, String description, String createdBy) throws IOException {
        // Validar que el archivo no sea nulo
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo no puede estar vacío");
        }
        
        // Validar que el nombre no esté vacío
        if (!StringUtils.hasText(name)) {
            name = StringUtils.cleanPath(file.getOriginalFilename());
        }
        
        // Crear el documento
        Document document = new Document();
        document.setName(name);
        document.setDescription(description);
        document.setContentType(file.getContentType());
        document.setPath("/documents/" + name);
        document.setSize(file.getSize());
        document.setCreatedAt(LocalDateTime.now());
        document.setCreatedBy(createdBy);
        document.setContent(file.getBytes());
        
        return repository.save(document);
    }

    @Override
    public Document updateDocument(Long id, MultipartFile file, String name, String description, String updatedBy) throws IOException {
        // Buscar el documento existente
        Document existingDocument = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Documento no encontrado con id: " + id));
        
        // Actualizar los campos básicos
        if (StringUtils.hasText(name)) {
            existingDocument.setName(name);
        }
        
        if (description != null) {
            existingDocument.setDescription(description);
        }
        
        // Actualizar el contenido si se proporciona un nuevo archivo
        if (file != null && !file.isEmpty()) {
            existingDocument.setContentType(file.getContentType());
            existingDocument.setSize(file.getSize());
            existingDocument.setContent(file.getBytes());
        }
        
        // Actualizar metadatos
        existingDocument.setUpdatedAt(LocalDateTime.now());
        existingDocument.setUpdatedBy(updatedBy);
        
        return repository.save(existingDocument);
    }

    @Override
    public Document getDocumentContent(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Documento no encontrado con id: " + id));
    }
}
