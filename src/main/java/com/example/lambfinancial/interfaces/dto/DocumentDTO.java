package com.example.lambfinancial.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO (Data Transfer Object) para la transferencia de datos de documentos entre la API y los clientes.
 * Incluye anotaciones de documentación para Swagger/OpenAPI.
 */
@Data
@Schema(description = "Datos de un documento en el sistema")
public class DocumentDTO {
    
    @Schema(description = "Identificador único del documento", example = "1")
    private Long id;
    
    @Schema(description = "Nombre del documento", example = "informe_financiero.pdf", required = true)
    private String name;
    
    @Schema(description = "Descripción del documento", example = "Informe financiero del primer trimestre")
    private String description;
    
    @Schema(description = "Tipo de contenido del documento", example = "application/pdf")
    private String contentType;
    
    @Schema(description = "Ruta virtual del documento", example = "/documents/informe_financiero.pdf")
    private String path;
    
    @Schema(description = "Tamaño del documento en bytes", example = "1048576")
    private Long size;
    
    @Schema(description = "Fecha y hora de creación", example = "2025-01-01T12:00:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Fecha y hora de última actualización", example = "2025-01-02T14:30:00")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Usuario que creó el documento", example = "admin")
    private String createdBy;
    
    @Schema(description = "Usuario que actualizó por última vez el documento", example = "admin")
    private String updatedBy;
    
    // No incluimos el contenido del documento en el DTO para evitar transferencias innecesarias de datos
}
