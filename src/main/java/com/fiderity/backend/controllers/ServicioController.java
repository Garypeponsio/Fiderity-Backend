package com.fiderity.backend.controllers;

import com.fiderity.backend.models.Servicio;
import com.fiderity.backend.models.User;
import com.fiderity.backend.repositories.ServicioRepository;
import com.fiderity.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    @Autowired private ServicioRepository servicioRepository;
    @Autowired private UserRepository userRepository;

    // 1. PÚBLICO: Obtener servicios de un empleado X (Para el Cliente al agendar)
    @GetMapping("/empleado/{empleadoId}")
    public List<Servicio> getServiciosPorEmpleado(@PathVariable Long empleadoId) {
        return servicioRepository.findByEmpleadoId(empleadoId);
    }

    // 2. PRIVADO (EMPLEADO): Ver MIS servicios
    @GetMapping("/mis-servicios")
    public List<Servicio> getMisServicios() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User yo = userRepository.findByEmail(email).get();
        return servicioRepository.findByEmpleadoId(yo.getId());
    }

    // 3. PRIVADO (EMPLEADO): Crear Nuevo Servicio
    @PostMapping("/crear")
    public Servicio crearServicio(@RequestBody Servicio servicio) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User yo = userRepository.findByEmail(email).get();
        
        // Asignamos el servicio a quien está conectado
        servicio.setEmpleado(yo);
        
        return servicioRepository.save(servicio);
    }

    // 4. PRIVADO (EMPLEADO): Eliminar Servicio
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarServicio(@PathVariable Long id) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User yo = userRepository.findByEmail(email).get();
        
        // Verificamos que el servicio exista y sea mío antes de borrarlo
        return servicioRepository.findById(id).map(servicio -> {
            if (servicio.getEmpleado().getId().equals(yo.getId())) {
                servicioRepository.delete(servicio);
                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.status(403).body("No puedes borrar servicios de otro.");
            }
        }).orElse(ResponseEntity.notFound().build());
    }
}