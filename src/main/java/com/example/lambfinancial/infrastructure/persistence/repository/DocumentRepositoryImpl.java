package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.domain.model.Document;
import com.example.lambfinancial.domain.repository.DocumentRepository;
import com.example.lambfinancial.infrastructure.persistence.entity.DocumentEntity;
import com.example.lambfinancial.infrastructure.persistence.mapper.DocumentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio para el modelo de dominio Document.
 * Actúa como un adaptador entre el dominio y la infraestructura de persistencia.
 */
@Repository
@RequiredArgsConstructor
public class DocumentRepositoryImpl implements DocumentRepository {

    private final DocumentJpaRepository documentJpaRepository;
    private final DocumentMapper documentMapper;

    @Override
    public Optional<Document> findById(Long id) {
        return documentJpaRepository.findById(id)
                .map(documentMapper::entityToModel);
    }

    @Override
    public Optional<Document> findByName(String name) {
        return documentJpaRepository.findByName(name)
                .map(documentMapper::entityToModel);
    }

    @Override
    public List<Document> findAll() {
        return documentMapper.entitiesToModels(documentJpaRepository.findAll());
    }

    @Override
    public Document save(Document document) {
        DocumentEntity entity = documentMapper.modelToEntity(document);
        DocumentEntity savedEntity = documentJpaRepository.save(entity);
        return documentMapper.entityToModel(savedEntity);
    }

    @Override
    public void deleteById(Long id) {
        documentJpaRepository.deleteById(id);
    }
}
