package com.fiderity.backend.models;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "citas")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String servicio; // Ej: "Corte de Pelo"
    
    private String barbero;  // Ej: "Carlos El Barbero" (Nombre del empleado)
    
    private LocalDateTime fecha; // Día y Hora de la reserva

    private String estado; // "PENDIENTE", "CONFIRMADA", "COMPLETADA"

    // Relación: Una cita pertenece a un Cliente (Usuario)
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User usuario;
}