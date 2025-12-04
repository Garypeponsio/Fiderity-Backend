package com.fiderity.backend.models;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
@Entity
@Table(name = "servicios")
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;       
    // private String descripcion; // Descomenta si lo usas
    private Integer precio;      
    private Integer duracionMin; 
    
    // NUEVO CAMPO: Puntos que gana el cliente al completar este servicio
    private Integer puntosRecompensa; 

    @ManyToOne
    @JoinColumn(name = "empleado_id", nullable = false)
    @JsonIgnore
    private User empleado;
}