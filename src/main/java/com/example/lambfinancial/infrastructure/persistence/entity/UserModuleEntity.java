package com.example.lambfinancial.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Entidad JPA que representa la relación entre un usuario y un módulo.
 * Esta entidad se mapea a la tabla 'user_modules' en la base de datos.
 */
@Entity
@Table(name = "user_modules")
@Data
public class UserModuleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private ModuleEntity module;
    
    @Column(name = "active", nullable = false)
    private boolean active = true;
}
