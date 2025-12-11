package com.example.lambfinancial.interfaces.dto;

import lombok.Data;

/**
 * DTO para la comunicación de asignaciones de acciones a módulos de roles.
 * Esta clase pertenece a la capa de interfaces y se utiliza para transferir datos
 * entre la API REST y la capa de aplicación.
 */
@Data
public class RoleModuleActionDTO {
    private Long id;
    private Long roleModuleId;
    private String roleModuleName;
    private Long actionId;
    private String actionName;
}
