package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.model.Action;
import com.example.lambfinancial.domain.model.Module;
import com.example.lambfinancial.domain.service.ModuleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the ModuleUseCase
 */
public class ModuleUseCaseTest {

    @Mock
    private ModuleService moduleService;

    @Mock
    private ModuleActionUseCase moduleActionUseCase;

    @InjectMocks
    @Spy
    private ModuleUseCase moduleUseCase;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Should return a module with its actions")
    public void testGetModuleWithActions() throws Exception {
        // Given
        Long moduleId = 1L;
        Module module = new Module();
        java.lang.reflect.Field idField = Module.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(module, moduleId);
        
        java.lang.reflect.Field nameField = Module.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(module, "Test Module");

        List<Action> actions = Arrays.asList(new Action(), new Action());

        // When
        when(moduleService.findById(moduleId)).thenReturn(Optional.of(module));
        when(moduleActionUseCase.getActionsByModuleId(moduleId)).thenReturn(actions);

        Map<String, Object> result = moduleUseCase.getModuleWithActions(moduleId);

        // Then
        assertNotNull(result);
        assertEquals(module, result.get("module"));
        assertEquals(actions, result.get("actions"));
    }

    @Test
    @DisplayName("Should return null when module not found")
    public void testGetModuleWithActionsNotFound() {
        // Given
        Long moduleId = 999L;

        // When
        when(moduleService.findById(moduleId)).thenReturn(Optional.empty());

        Map<String, Object> result = moduleUseCase.getModuleWithActions(moduleId);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("Should return all modules with their actions")
    public void testGetAllModulesWithActions() throws Exception {
        // Given
        Module module1 = new Module();
        Module module2 = new Module();
        
        java.lang.reflect.Field idField = Module.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(module1, 1L);
        idField.set(module2, 2L);
        
        List<Module> modules = Arrays.asList(module1, module2);
        List<Action> actions1 = Arrays.asList(new Action());
        List<Action> actions2 = Arrays.asList(new Action(), new Action());

        // When
        when(moduleService.findAll()).thenReturn(modules);
        when(moduleActionUseCase.getActionsByModuleId(1L)).thenReturn(actions1);
        when(moduleActionUseCase.getActionsByModuleId(2L)).thenReturn(actions2);

        Map<String, Object> result = moduleUseCase.getAllModulesWithActions();

        // Then
        assertNotNull(result);
        assertEquals(modules, result.get("modules"));
        
        @SuppressWarnings("unchecked")
        Map<Long, List<Action>> moduleActionsMap = (Map<Long, List<Action>>) result.get("moduleActionsMap");
        assertNotNull(moduleActionsMap);
        assertEquals(2, moduleActionsMap.size());
        assertEquals(actions1, moduleActionsMap.get(1L));
        assertEquals(actions2, moduleActionsMap.get(2L));
    }

    @Test
    @DisplayName("Should filter modules by name")
    public void testSearchByNameOrCode() throws Exception {
        // Given
        Module module1 = new Module();
        Module module2 = new Module();
        Module module3 = new Module();
        
        java.lang.reflect.Field nameField = Module.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(module1, "Admin Module");
        nameField.set(module2, "User Module");
        
        java.lang.reflect.Field codeField = Module.class.getDeclaredField("code");
        codeField.setAccessible(true);
        codeField.set(module3, "admin-code");
        
        List<Module> allModules = Arrays.asList(module1, module2, module3);

        // When
        when(moduleService.findAll()).thenReturn(allModules);
        
        List<Module> result = moduleUseCase.searchByNameOrCode("admin");

        // Then
        assertEquals(2, result.size());
        assertTrue(result.contains(module1));
        assertTrue(result.contains(module3));
        assertFalse(result.contains(module2));
    }
}
