package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.DocumentUseCase;
import com.example.lambfinancial.domain.model.Document;
import com.example.lambfinancial.interfaces.dto.DocumentDTO;
import com.example.lambfinancial.interfaces.mapper.DocumentDTOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.util.List;

/**
 * Controlador REST para la gestión de documentos.
 * Proporciona endpoints para subir, descargar, listar, actualizar y eliminar documentos.
 */
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Tag(name = "Documentos", description = "API para la gestión de documentos en el sistema")
@SecurityRequirement(name = "bearerAuth")
public class DocumentController {

    private final DocumentUseCase documentUseCase;
    private final DocumentDTOMapper documentDTOMapper;

    @Operation(summary = "Obtener todos los documentos", description = "Retorna una lista de todos los documentos disponibles en el sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de documentos obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<DocumentDTO>> getAllDocuments() {
        List<Document> documents = documentUseCase.findAll();
        return ResponseEntity.ok(documentDTOMapper.toDtoList(documents));
    }

    @Operation(summary = "Obtener documento por ID", description = "Retorna un documento según su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Documento encontrado"),
            @ApiResponse(responseCode = "404", description = "Documento no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<DocumentDTO> getDocumentById(
            @Parameter(description = "ID del documento", required = true) @PathVariable Long id) {
        return documentUseCase.findById(id)
                .map(document -> ResponseEntity.ok(documentDTOMapper.toDto(document)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento no encontrado con ID: " + id));
    }

    @Operation(summary = "Descargar documento", description = "Descarga un documento según su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Documento descargado correctamente"),
            @ApiResponse(responseCode = "404", description = "Documento no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadDocument(
            @Parameter(description = "ID del documento", required = true) @PathVariable Long id) {
        Document document = documentUseCase.getDocumentContent(id);
        
        ByteArrayResource resource = new ByteArrayResource(document.getContent());
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.getName() + "\"")
                .body(resource);
    }

    @Operation(summary = "Subir documento", description = "Sube un nuevo documento al sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Documento subido correctamente",
                    content = @Content(schema = @Schema(implementation = DocumentDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PostMapping
    public ResponseEntity<DocumentDTO> uploadDocument(
            @Parameter(description = "Archivo a subir", required = true)
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "Nombre del documento (opcional)")
            @RequestParam(value = "name", required = false) String name,
            @Parameter(description = "Descripción del documento (opcional)")
            @RequestParam(value = "description", required = false) String description,
            HttpServletRequest request) {
        try {
            // Obtener el usuario actual (en un sistema real, esto vendría del contexto de seguridad)
            String createdBy = request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "anonymous";
            
            Document document = documentUseCase.createDocument(file, name, description, createdBy);
            DocumentDTO documentDTO = documentDTOMapper.toDto(document);
            
            return ResponseEntity.created(
                    ServletUriComponentsBuilder.fromCurrentRequest()
                            .path("/{id}")
                            .buildAndExpand(document.getId())
                            .toUri())
                    .body(documentDTO);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al procesar el archivo: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "Actualizar documento", description = "Actualiza un documento existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Documento actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Documento no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<DocumentDTO> updateDocument(
            @Parameter(description = "ID del documento a actualizar", required = true) @PathVariable Long id,
            @Parameter(description = "Archivo actualizado (opcional)")
            @RequestParam(value = "file", required = false) MultipartFile file,
            @Parameter(description = "Nombre actualizado (opcional)")
            @RequestParam(value = "name", required = false) String name,
            @Parameter(description = "Descripción actualizada (opcional)")
            @RequestParam(value = "description", required = false) String description,
            HttpServletRequest request) {
        try {
            // Obtener el usuario actual (en un sistema real, esto vendría del contexto de seguridad)
            String updatedBy = request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "anonymous";
            
            Document document = documentUseCase.updateDocument(id, file, name, description, updatedBy);
            return ResponseEntity.ok(documentDTOMapper.toDto(document));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al procesar el archivo: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "Eliminar documento", description = "Elimina un documento existente por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Documento eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Documento no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(
            @Parameter(description = "ID del documento a eliminar", required = true) @PathVariable Long id) {
        documentUseCase.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }
}
