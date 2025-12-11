package com.example.lambfinancial.infrastructure.persistence.entity;

import lombok.Data;

import jakarta.persistence.*;

/**
 * Entidad JPA para representar la relación entre un rol y un módulo en la base de datos.
 */
@Entity
@Table(name = "role_modules")
@Data
public class RoleModuleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private RoleEntity role;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private ModuleEntity module;
}
