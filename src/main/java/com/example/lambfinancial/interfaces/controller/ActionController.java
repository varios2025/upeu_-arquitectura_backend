package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.ActionUseCase;
import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.interfaces.dto.ActionDTO;
import com.example.lambfinancial.interfaces.mapper.ActionDTOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Controlador REST para la gestión de acciones.
 * Proporciona endpoints para crear, leer, actualizar y eliminar acciones.
 */
@RestController
@RequestMapping("/api/actions")
@RequiredArgsConstructor
@Tag(name = "Acciones", description = "API para la gestión de acciones en el sistema")
@SecurityRequirement(name = "bearerAuth")
public class ActionController {

    private final ActionUseCase actionUseCase;
    private final ActionDTOMapper actionDTOMapper;

    @Operation(summary = "Obtener todas las acciones", description = "Retorna una lista de todas las acciones disponibles en el sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de acciones obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<ActionDTO>> getAllActions() {
        List<Action> actions = actionUseCase.findAll();
        return ResponseEntity.ok(actionDTOMapper.toDtoList(actions));
    }

    @Operation(summary = "Obtener acción por ID", description = "Retorna una acción según su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Acción encontrada"),
            @ApiResponse(responseCode = "404", description = "Acción no encontrada", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<ActionDTO> getActionById(
            @Parameter(description = "ID de la acción", required = true) @PathVariable Long id) {
        return actionUseCase.findById(id)
                .map(action -> ResponseEntity.ok(actionDTOMapper.toDto(action)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Acción no encontrada con ID: " + id));
    }

    @Operation(summary = "Crear una nueva acción", description = "Crea una nueva acción en el sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Acción creada correctamente",
                    content = @Content(schema = @Schema(implementation = ActionDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PostMapping
    public ResponseEntity<ActionDTO> createAction(
            @Parameter(description = "Datos de la acción a crear", required = true)
            @Valid @RequestBody ActionDTO actionDTO) {
        Action action = actionDTOMapper.toModel(actionDTO);
        Action createdAction = actionUseCase.createAction(action);
        return ResponseEntity.status(HttpStatus.CREATED).body(actionDTOMapper.toDto(createdAction));
    }

    @Operation(summary = "Actualizar una acción existente", description = "Actualiza los datos de una acción existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Acción actualizada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Acción no encontrada", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<ActionDTO> updateAction(
            @Parameter(description = "ID de la acción a actualizar", required = true) @PathVariable Long id,
            @Parameter(description = "Datos actualizados de la acción", required = true)
            @Valid @RequestBody ActionDTO actionDTO) {
        Action action = actionDTOMapper.toModel(actionDTO);
        Action updatedAction = actionUseCase.updateAction(id, action);
        return ResponseEntity.ok(actionDTOMapper.toDto(updatedAction));
    }

    @Operation(summary = "Eliminar una acción", description = "Elimina una acción existente por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Acción eliminada correctamente"),
            @ApiResponse(responseCode = "404", description = "Acción no encontrada", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAction(
            @Parameter(description = "ID de la acción a eliminar", required = true) @PathVariable Long id) {
        actionUseCase.deleteAction(id);
        return ResponseEntity.noContent().build();
    }
}
