package com.example.lambfinancial.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad JPA para representar la relación entre un rol-módulo y una acción en la base de datos.
 * Esta entidad permite asignar acciones específicas a combinaciones de rol y módulo,
 * proporcionando un control de acceso granular en el sistema.
 */
@Entity
@Table(name = "role_module_actions")
@Data
public class RoleModuleActionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_module_id", nullable = false)
    private RoleModuleEntity roleModule;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "action_id", nullable = false)
    private ActionEntity action;
}
