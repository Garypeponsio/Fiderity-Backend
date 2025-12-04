package com.fiderity.backend.repositories;

import com.fiderity.backend.models.Bloque;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface BloqueRepository extends JpaRepository<Bloque, Long> {
    // Buscar bloques de un empleado para un día específico
    List<Bloque> findByEmpleadoIdAndFechaOrderByHoraInicioAsc(Long empleadoId, LocalDate fecha);
    
    // Buscar todos los bloques de un empleado (para gestión)
    List<Bloque> findByEmpleadoId(Long empleadoId);
}