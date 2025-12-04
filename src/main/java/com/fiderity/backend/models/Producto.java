package com.fiderity.backend.models;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String descripcion;
    private Integer precio;

    // --- CAMBIO AQUÍ: AUMENTAMOS EL LÍMITE DE CARACTERES ---
    // Usamos length = 1000000 para permitir imágenes Base64 largas
    @Column(length = 1000000)
    private String imagenUrl;

    // private String categoria; // (Campo eliminado o comentado según tu versión anterior)

    // RELACIÓN: Muchos productos pertenecen a UNA tienda
    @ManyToOne
    @JoinColumn(name = "tienda_id", nullable = false)
    @JsonIgnore 
    private Tienda tienda;
}