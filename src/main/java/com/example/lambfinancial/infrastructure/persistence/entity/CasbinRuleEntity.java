package com.example.lambfinancial.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Entidad JPA que representa una regla de Casbin en la base de datos.
 * Esta clase pertenece a la capa de infraestructura y está vinculada
 * directamente con la tecnología de persistencia.
 */
@Entity
@Data
@Table(name = "casbin_rule")
public class CasbinRuleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "ptype")
    private String ptype;
    
    @Column(name = "v0")
    private String v0;
    
    @Column(name = "v1")
    private String v1;
    
    @Column(name = "v2")
    private String v2;
    
    @Column(name = "v3")
    private String v3;
    
    @Column(name = "v4")
    private String v4;
    
    @Column(name = "v5")
    private String v5;
}
