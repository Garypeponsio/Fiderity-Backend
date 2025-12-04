package com.fiderity.backend.models;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "tiendas")
public class Tienda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String direccion;
    
    private String descripcion;
    private Double calificacion; // Ej: 4.5

    // --- AQUÍ ESTÁ EL CAMBIO ---
    // Usamos @Column(length = ...) para permitir textos muy largos (Base64)
    // Ponemos 1.000.000 de caracteres para que quepa cualquier imagen codificada.
    @Column(length = 1000000) 
    private String imagenUrl; 
}