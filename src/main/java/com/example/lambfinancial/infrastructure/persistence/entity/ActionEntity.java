package com.example.lambfinancial.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Entidad JPA que representa una acción en la base de datos.
 * Esta clase pertenece a la capa de infraestructura y está vinculada
 * directamente con la tecnología de persistencia.
 */
@Entity
@Data
@Table(name = "action")
public class ActionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String name;
    
    private String description;
}
