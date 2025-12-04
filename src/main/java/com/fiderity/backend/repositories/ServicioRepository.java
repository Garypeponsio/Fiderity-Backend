package com.fiderity.backend.repositories;

import com.fiderity.backend.models.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {
    // Buscar los servicios que ofrece un empleado específico
    List<Servicio> findByEmpleadoId(Long empleadoId);
}