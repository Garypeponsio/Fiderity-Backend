package com.fiderity.backend.models;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
@Entity
@Table(name = "bloques")
public class Bloque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate fecha;      // Ej: 2023-12-05
    private LocalTime horaInicio; // Ej: 10:00

    // Relación: El bloque pertenece a un Empleado
    @ManyToOne
    @JoinColumn(name = "empleado_id", nullable = false)
    @JsonIgnore
    private User empleado;
}