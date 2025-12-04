package com.fiderity.backend.models;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "billeteras", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"usuario_id", "tienda_id"})
})
public class Billetera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer puntosActuales;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private User cliente;

    @ManyToOne
    @JoinColumn(name = "tienda_id", nullable = false)
    private Tienda tienda;
}