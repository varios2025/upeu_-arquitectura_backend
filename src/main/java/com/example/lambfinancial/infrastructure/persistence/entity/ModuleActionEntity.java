package com.example.lambfinancial.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Entidad JPA que representa la relación entre un módulo y una acción en la base de datos.
 * Esta clase pertenece a la capa de infraestructura y está vinculada
 * directamente con la tecnología de persistencia.
 */
@Entity
@Data
@Table(name = "module_action", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"module_id", "action_id"})
})
public class ModuleActionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private ModuleEntity module;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "action_id", nullable = false)
    private ActionEntity action;
}
