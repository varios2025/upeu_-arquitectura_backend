package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.CasbinRuleUseCase;
import com.example.lambfinancial.domain.model.CasbinRule;
import com.example.lambfinancial.interfaces.dto.CasbinRuleDTO;
import com.example.lambfinancial.interfaces.dto.PolicyDTO;
import com.example.lambfinancial.interfaces.mapper.CasbinRuleDTOMapper;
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
 * Controlador REST para la gestión de reglas de autorización Casbin.
 * Proporciona endpoints para crear, leer, actualizar y eliminar reglas de autorización,
 * así como para gestionar políticas de permisos.
 */
@RestController
@RequestMapping("/api/casbin")
@RequiredArgsConstructor
@Tag(name = "Autorización", description = "API para la gestión de reglas de autorización en el sistema")
@SecurityRequirement(name = "bearerAuth")
public class CasbinRuleController {

    private final CasbinRuleUseCase casbinRuleUseCase;
    private final CasbinRuleDTOMapper casbinRuleDTOMapper;

    @Operation(summary = "Obtener todas las reglas", description = "Retorna una lista de todas las reglas de autorización")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de reglas obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/rules")
    public ResponseEntity<List<CasbinRuleDTO>> getAllRules() {
        List<CasbinRule> rules = casbinRuleUseCase.findAll();
        return ResponseEntity.ok(casbinRuleDTOMapper.toDtoList(rules));
    }

    @Operation(summary = "Obtener regla por ID", description = "Retorna una regla de autorización según su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Regla encontrada"),
            @ApiResponse(responseCode = "404", description = "Regla no encontrada", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/rules/{id}")
    public ResponseEntity<CasbinRuleDTO> getRuleById(
            @Parameter(description = "ID de la regla", required = true) @PathVariable Long id) {
        return casbinRuleUseCase.findById(id)
                .map(rule -> ResponseEntity.ok(casbinRuleDTOMapper.toDto(rule)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Regla no encontrada con ID: " + id));
    }

    @Operation(summary = "Crear una nueva regla", description = "Crea una nueva regla de autorización en el sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Regla creada correctamente",
                    content = @Content(schema = @Schema(implementation = CasbinRuleDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PostMapping("/rules")
    public ResponseEntity<CasbinRuleDTO> createRule(
            @Parameter(description = "Datos de la regla a crear", required = true)
            @Valid @RequestBody CasbinRuleDTO ruleDTO) {
        CasbinRule rule = casbinRuleDTOMapper.toModel(ruleDTO);
        CasbinRule createdRule = casbinRuleUseCase.save(rule);
        return ResponseEntity.status(HttpStatus.CREATED).body(casbinRuleDTOMapper.toDto(createdRule));
    }

    @Operation(summary = "Eliminar una regla", description = "Elimina una regla de autorización existente por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Regla eliminada correctamente"),
            @ApiResponse(responseCode = "404", description = "Regla no encontrada", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @DeleteMapping("/rules/{id}")
    public ResponseEntity<Void> deleteRule(
            @Parameter(description = "ID de la regla a eliminar", required = true) @PathVariable Long id) {
        casbinRuleUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Obtener reglas por tipo", description = "Retorna una lista de reglas de autorización según su tipo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de reglas obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/rules/type/{ptype}")
    public ResponseEntity<List<CasbinRuleDTO>> getRulesByType(
            @Parameter(description = "Tipo de regla", required = true) @PathVariable String ptype) {
        List<CasbinRule> rules = casbinRuleUseCase.findByPtype(ptype);
        return ResponseEntity.ok(casbinRuleDTOMapper.toDtoList(rules));
    }

    @Operation(summary = "Obtener todas las políticas", description = "Retorna una lista de todas las políticas de permisos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de políticas obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/policies")
    public ResponseEntity<List<PolicyDTO>> getAllPolicies() {
        List<CasbinRule> rules = casbinRuleUseCase.findByPtype("p");
        return ResponseEntity.ok(casbinRuleDTOMapper.modelToPolicyList(rules));
    }

    @Operation(summary = "Añadir una política", description = "Añade una nueva política de permisos al sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Política añadida correctamente",
                    content = @Content(schema = @Schema(implementation = PolicyDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @PostMapping("/policies")
    public ResponseEntity<PolicyDTO> addPolicy(
            @Parameter(description = "Datos de la política a añadir", required = true)
            @Valid @RequestBody PolicyDTO policyDTO) {
        CasbinRule rule = casbinRuleUseCase.addPolicy(
                policyDTO.getSubject(),
                policyDTO.getResource(),
                policyDTO.getAction()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(casbinRuleDTOMapper.modelToPolicy(rule));
    }

    @Operation(summary = "Eliminar una política", description = "Elimina una política de permisos existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Política eliminada correctamente"),
            @ApiResponse(responseCode = "404", description = "Política no encontrada", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @DeleteMapping("/policies")
    public ResponseEntity<Void> removePolicy(
            @Parameter(description = "Datos de la política a eliminar", required = true)
            @Valid @RequestBody PolicyDTO policyDTO) {
        casbinRuleUseCase.removePolicy(
                policyDTO.getSubject(),
                policyDTO.getResource(),
                policyDTO.getAction()
        );
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Verificar existencia de política", description = "Verifica si existe una política para un sujeto, recurso y acción específicos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Verificación realizada correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Prohibido", content = @Content)
    })
    @GetMapping("/policies/check")
    public ResponseEntity<Boolean> checkPolicy(
            @Parameter(description = "Sujeto (rol o usuario)", required = true) @RequestParam String subject,
            @Parameter(description = "Recurso", required = true) @RequestParam String resource,
            @Parameter(description = "Acción", required = true) @RequestParam String action) {
        List<CasbinRule> rules = casbinRuleUseCase.findByPtypeAndV0AndV1("p", subject, resource);
        boolean exists = rules.stream().anyMatch(rule -> action.equals(rule.getV2()));
        return ResponseEntity.ok(exists);
    }
}
