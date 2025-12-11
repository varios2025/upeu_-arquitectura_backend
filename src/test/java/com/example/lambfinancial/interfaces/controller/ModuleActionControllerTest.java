package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.ModuleUseCase;
import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.interfaces.dto.ModuleWithActionsDTO;
import com.example.lambfinancial.interfaces.mapper.ModuleExtendedDTOMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the ModuleActionController
 */
public class ModuleActionControllerTest {

    @Mock
    private ModuleUseCase moduleUseCase;

    @Mock
    private ModuleExtendedDTOMapper moduleExtendedDTOMapper;

    @InjectMocks
    private ModuleActionController moduleActionController;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Should return all modules with their actions")
    public void testGetAllModulesWithActions() {
        // Given
        Module module1 = new Module();
        Module module2 = new Module();
        List<Module> modules = List.of(module1, module2);

        Action action1 = new Action();
        Action action2 = new Action();
        List<Action> actions1 = List.of(action1);
        List<Action> actions2 = List.of(action2);

        Map<Long, List<Action>> moduleActionsMap = new HashMap<>();
        moduleActionsMap.put(1L, actions1);
        moduleActionsMap.put(2L, actions2);

        Map<String, Object> result = new HashMap<>();
        result.put("modules", modules);
        result.put("moduleActionsMap", moduleActionsMap);

        ModuleWithActionsDTO dto1 = new ModuleWithActionsDTO();
        ModuleWithActionsDTO dto2 = new ModuleWithActionsDTO();
        List<ModuleWithActionsDTO> dtoList = List.of(dto1, dto2);

        // When
        when(moduleUseCase.getAllModulesWithActions()).thenReturn(result);
        when(moduleExtendedDTOMapper.toModuleWithActionsDTOList(modules, moduleActionsMap)).thenReturn(dtoList);

        ResponseEntity<List<ModuleWithActionsDTO>> response = moduleActionController.getAllModulesWithActions();

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(dtoList, response.getBody());
    }

    @Test
    @DisplayName("Should return a module with its actions by ID")
    public void testGetModuleWithActions() {
        // Given
        Long moduleId = 1L;
        Module module = new Module();
        Action action = new Action();
        List<Action> actions = List.of(action);

        Map<String, Object> result = new HashMap<>();
        result.put("module", module);
        result.put("actions", actions);

        ModuleWithActionsDTO dto = new ModuleWithActionsDTO();

        // When
        when(moduleUseCase.getModuleWithActions(moduleId)).thenReturn(result);
        when(moduleExtendedDTOMapper.toModuleWithActionsDTO(module, actions)).thenReturn(dto);

        ResponseEntity<ModuleWithActionsDTO> response = moduleActionController.getModuleWithActions(moduleId);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(dto, response.getBody());
    }

    @Test
    @DisplayName("Should return 404 when module not found")
    public void testGetModuleWithActionsNotFound() {
        // Given
        Long moduleId = 999L;

        // When
        when(moduleUseCase.getModuleWithActions(moduleId)).thenReturn(null);

        ResponseEntity<ModuleWithActionsDTO> response = moduleActionController.getModuleWithActions(moduleId);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("Should return paginated modules with actions")
    public void testGetAllModulesWithActionsPaginated() {
        // Given
        int page = 0;
        int size = 10;
        
        Module module1 = new Module();
        Module module2 = new Module();
        List<Module> modules = List.of(module1, module2);

        Action action1 = new Action();
        Action action2 = new Action();
        List<Action> actions1 = List.of(action1);
        List<Action> actions2 = List.of(action2);

        Map<Long, List<Action>> moduleActionsMap = new HashMap<>();
        moduleActionsMap.put(1L, actions1);
        moduleActionsMap.put(2L, actions2);

        Map<String, Object> result = new HashMap<>();
        result.put("modules", modules);
        result.put("moduleActionsMap", moduleActionsMap);

        ModuleWithActionsDTO dto1 = new ModuleWithActionsDTO();
        ModuleWithActionsDTO dto2 = new ModuleWithActionsDTO();
        List<ModuleWithActionsDTO> dtoList = List.of(dto1, dto2);

        // When
        when(moduleUseCase.getAllModulesWithActions()).thenReturn(result);
        when(moduleExtendedDTOMapper.toModuleWithActionsDTOList(modules, moduleActionsMap)).thenReturn(dtoList);

        ResponseEntity<Map<String, Object>> response = moduleActionController.getAllModulesWithActionsPaginated(page, size);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(dtoList, response.getBody().get("content"));
        assertEquals(page, response.getBody().get("currentPage"));
    }

    @Test
    @DisplayName("Should search modules with actions by name or code")
    public void testSearchModulesWithActions() {
        // Given
        String query = "admin";
        
        Module module = new Module();
        List<Module> modules = List.of(module);

        Action action = new Action();
        List<Action> actions = List.of(action);

        Map<Long, List<Action>> moduleActionsMap = new HashMap<>();
        moduleActionsMap.put(1L, actions);

        Map<String, Object> result = new HashMap<>();
        result.put("modules", modules);
        result.put("moduleActionsMap", moduleActionsMap);

        ModuleWithActionsDTO dto = new ModuleWithActionsDTO();
        List<ModuleWithActionsDTO> dtoList = List.of(dto);

        // When
        when(moduleUseCase.getFilteredModulesWithActions(query)).thenReturn(result);
        when(moduleExtendedDTOMapper.toModuleWithActionsDTOList(modules, moduleActionsMap)).thenReturn(dtoList);

        ResponseEntity<List<ModuleWithActionsDTO>> response = moduleActionController.searchModulesWithActions(query);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(dtoList, response.getBody());
    }
}
