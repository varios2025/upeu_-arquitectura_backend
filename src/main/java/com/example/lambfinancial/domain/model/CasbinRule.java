package com.example.lambfinancial.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Modelo de dominio que representa una regla de Casbin.
 * Casbin es un framework de autorización que permite definir reglas
 * de control de acceso basadas en roles (RBAC) y otros modelos.
 */
@Data
public class CasbinRule {
    private Long id;
    private String ptype;
    private String v0;
    private String v1;
    private String v2;
    private String v3;
    private String v4;
    private String v5;
}
