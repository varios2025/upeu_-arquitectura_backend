package com.example.lambfinancial.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Entidad JPA que representa la asignación de una acción específica a un usuario en un módulo.
 * Esta entidad permite asignar permisos específicos a nivel de usuario, independientemente de los roles.
 */
@Entity
@Table(name = "user_module_actions")
@Data
public class UserModuleActionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // La relación con el módulo y el usuario ahora se obtiene a través de UserModule
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "action_id", nullable = false)
    private ActionEntity action;
    
    @Column(name = "user_module_id")
    private Long userModuleId;
}
