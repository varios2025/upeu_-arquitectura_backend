package com.example.lambfinancial.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Modelo de dominio para representar un documento en el sistema.
 * Este modelo es independiente de la capa de persistencia y representa
 * un concepto central en el dominio de la aplicación.
 */
@Data
public class Document {
    private Long id;
    private String name;
    private String description;
    private String contentType;
    private String path;
    private Long size;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    private byte[] content;
}
