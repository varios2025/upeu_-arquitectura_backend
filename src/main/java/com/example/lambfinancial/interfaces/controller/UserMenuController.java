package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.UserMenuUseCase;
import com.example.lambfinancial.infrastructure.security.CasbinAuthorize;
import com.example.lambfinancial.interfaces.dto.MenuItemDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-menu")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Menú de Usuario", description = "API para obtener menús basados en roles y permisos")
public class UserMenuController {

    private final UserMenuUseCase userMenuUseCase;

    @GetMapping("/current")
    @Operation(summary = "Obtener menú del usuario actual", description = "Retorna los ítems de menú para el usuario autenticado basado en sus roles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menú obtenido correctamente",
                    content = @Content(schema = @Schema(implementation = MenuItemDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido")
    })
    //@CasbinAuthorize(resource = "menu", action = "read")
    public ResponseEntity<List<MenuItemDTO>> getCurrentUserMenu() {
        log.info("REST request para obtener el menú del usuario actual");
        List<MenuItemDTO> menuItems = userMenuUseCase.getCurrentUserMenu();
        return ResponseEntity.ok(menuItems);
    }

    @GetMapping("/role/{roleName}")
    @Operation(summary = "Obtener menú por rol", description = "Retorna los ítems de menú para un rol específico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menú obtenido correctamente",
                    content = @Content(schema = @Schema(implementation = MenuItemDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido")
    })
    public ResponseEntity<List<MenuItemDTO>> getMenuByRole(
            @Parameter(description = "Nombre del rol", required = true)
            @PathVariable String roleName) {
        log.info("REST request para obtener el menú para el rol: {}", roleName);
        List<MenuItemDTO> menuItems = userMenuUseCase.getMenuByRole(roleName);
        return ResponseEntity.ok(menuItems);
    }

    @PostMapping("/roles")
    @Operation(summary = "Obtener menú por roles", description = "Retorna los ítems de menú para una lista de roles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menú obtenido correctamente",
                    content = @Content(schema = @Schema(implementation = MenuItemDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Prohibido")
    })
    public ResponseEntity<List<MenuItemDTO>> getMenuByRoles(
            @Parameter(description = "Lista de nombres de roles", required = true)
            @RequestBody List<String> roleNames) {
        log.info("REST request para obtener el menú para los roles: {}", roleNames);
        List<MenuItemDTO> menuItems = userMenuUseCase.getMenuByRoles(roleNames);
        return ResponseEntity.ok(menuItems);
    }
}
