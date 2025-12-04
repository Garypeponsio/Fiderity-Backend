package com.fiderity.backend.models;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "recompensas")
public class Recompensa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre; // Ej: "Corte Gratis"
    private String descripcion;
    private int costoPuntos; // Ej: 500
    private String tipo; // "PRODUCTO" o "SERVICIO"

    @ManyToOne
    @JoinColumn(name = "tienda_id")
    private Tienda tienda;
}