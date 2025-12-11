package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.MenuUseCase;
import com.example.lambfinancial.domain.model.Menu;
import com.example.lambfinancial.interfaces.dto.MenuDTO;
import com.example.lambfinancial.interfaces.mapper.MenuDTOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Controlador REST para operaciones relacionadas con menús.
 */
@RestController
@RequestMapping("/api/menus")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Menu", description = "API para gestionar menús")
public class MenuController {

    private final MenuUseCase menuUseCase;
    private final MenuDTOMapper menuDTOMapper;

    @GetMapping
    @Operation(summary = "Obtener todos los menús", description = "Retorna una lista de todos los menús")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menús encontrados",
                    content = @Content(schema = @Schema(implementation = MenuDTO.class)))
    })
    public ResponseEntity<List<MenuDTO>> getAllMenus() {
        log.info("REST request para obtener todos los menús");
        List<Menu> menus = menuUseCase.getAllMenus();
        return ResponseEntity.ok(menuDTOMapper.toDtoList(menus));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un menú por ID", description = "Retorna un menú según el ID proporcionado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menú encontrado",
                    content = @Content(schema = @Schema(implementation = MenuDTO.class))),
            @ApiResponse(responseCode = "404", description = "Menú no encontrado")
    })
    public ResponseEntity<MenuDTO> getMenuById(
            @Parameter(description = "ID del menú", required = true)
            @PathVariable Long id) {
        log.info("REST request para obtener el menú con ID: {}", id);
        return menuUseCase.getMenuById(id)
                .map(menu -> ResponseEntity.ok(menuDTOMapper.toDto(menu)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo menú", description = "Crea un nuevo menú con los datos proporcionados")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Menú creado",
                    content = @Content(schema = @Schema(implementation = MenuDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de menú inválidos")
    })
    public ResponseEntity<MenuDTO> createMenu(
            @Parameter(description = "Datos del menú a crear", required = true)
            @Valid @RequestBody MenuDTO menuDTO) {
        log.info("REST request para crear un nuevo menú: {}", menuDTO.getName());
        Menu menu = menuDTOMapper.toDomain(menuDTO);
        Menu createdMenu = menuUseCase.createMenu(menu);
        return ResponseEntity.status(HttpStatus.CREATED).body(menuDTOMapper.toDto(createdMenu));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un menú existente", description = "Actualiza un menú existente con los datos proporcionados")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menú actualizado",
                    content = @Content(schema = @Schema(implementation = MenuDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de menú inválidos"),
            @ApiResponse(responseCode = "404", description = "Menú no encontrado")
    })
    public ResponseEntity<MenuDTO> updateMenu(
            @Parameter(description = "ID del menú a actualizar", required = true)
            @PathVariable Long id,
            @Parameter(description = "Datos actualizados del menú", required = true)
            @Valid @RequestBody MenuDTO menuDTO) {
        log.info("REST request para actualizar el menú con ID: {}", id);
        Menu menu = menuDTOMapper.toDomain(menuDTO);
        try {
            Menu updatedMenu = menuUseCase.updateMenu(id, menu);
            return ResponseEntity.ok(menuDTOMapper.toDto(updatedMenu));
        } catch (IllegalArgumentException e) {
            log.error("Error al actualizar el menú: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un menú", description = "Elimina un menú según el ID proporcionado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Menú eliminado"),
            @ApiResponse(responseCode = "404", description = "Menú no encontrado")
    })
    public ResponseEntity<Void> deleteMenu(
            @Parameter(description = "ID del menú a eliminar", required = true)
            @PathVariable Long id) {
        log.info("REST request para eliminar el menú con ID: {}", id);
        if (menuUseCase.getMenuById(id).isPresent()) {
            menuUseCase.deleteMenu(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/parent/{parentId}")
    @Operation(summary = "Obtener menús por ID de padre", description = "Retorna una lista de menús hijos del padre especificado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menús encontrados",
                    content = @Content(schema = @Schema(implementation = MenuDTO.class)))
    })
    public ResponseEntity<List<MenuDTO>> getMenusByParentId(
            @Parameter(description = "ID del menú padre", required = true)
            @PathVariable Long parentId) {
        log.info("REST request para obtener menús hijos del menú con ID: {}", parentId);
        List<Menu> menus = menuUseCase.getMenusByParentId(parentId);
        return ResponseEntity.ok(menuDTOMapper.toDtoList(menus));
    }

    @GetMapping("/root")
    @Operation(summary = "Obtener menús raíz", description = "Retorna una lista de menús raíz (sin padre)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menús raíz encontrados",
                    content = @Content(schema = @Schema(implementation = MenuDTO.class)))
    })
    public ResponseEntity<List<MenuDTO>> getRootMenus() {
        log.info("REST request para obtener menús raíz");
        List<Menu> rootMenus = menuUseCase.getRootMenus();
        return ResponseEntity.ok(menuDTOMapper.toDtoList(rootMenus));
    }

    @GetMapping("/hierarchy")
    @Operation(summary = "Obtener jerarquía de menús", description = "Retorna la jerarquía completa de menús")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Jerarquía de menús encontrada",
                    content = @Content(schema = @Schema(implementation = MenuDTO.class)))
    })
    public ResponseEntity<List<MenuDTO>> getMenuHierarchy() {
        log.info("REST request para obtener jerarquía de menús");
        List<Menu> menuHierarchy = menuUseCase.getMenuHierarchy();
        return ResponseEntity.ok(menuDTOMapper.toDtoList(menuHierarchy));
    }
}
