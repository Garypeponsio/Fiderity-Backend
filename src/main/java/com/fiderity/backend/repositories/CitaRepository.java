package com.fiderity.backend.repositories;

import com.fiderity.backend.models.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime; // <--- Importante para las fechas
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    
    // 1. Buscar citas de un CLIENTE específico (Por ID de usuario)
    List<Cita> findByUsuarioId(Long userId);

    // 2. Buscar citas de un EMPLEADO específico (Por Nombre del Barbero)
    // ESTA ERA LA QUE TE FALTABA PARA EL PANEL DE EMPLEADO
    List<Cita> findByBarbero(String barbero);

    // 3. Validar Disponibilidad
    // ESTA ERA LA QUE TE FALTABA PARA VALIDAR LA HORA
    // Retorna true si ya existe una cita con ese barbero a esa hora exacta
    boolean existsByBarberoAndFecha(String barbero, LocalDateTime fecha);
}