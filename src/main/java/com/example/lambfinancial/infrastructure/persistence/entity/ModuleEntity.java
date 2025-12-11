package com.example.lambfinancial.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad JPA que representa un módulo en la base de datos.
 * Esta clase pertenece a la capa de infraestructura y está vinculada
 * directamente con la tecnología de persistencia.
 */
@Entity
@Data
@Table(name = "module")
public class ModuleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String name;
    
    @Column(unique = true)
    private String code;
    
    private String description;
    
    private String path;
    
    private String icon;
    
    @Column(name = "display_order")
    private Integer order;
    
    @Column(nullable = false, columnDefinition = "boolean default true")
    private Boolean visible;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private ModuleEntity parent;
}
