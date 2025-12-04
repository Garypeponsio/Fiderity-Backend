package com.fiderity.backend.controllers;

import com.fiderity.backend.models.Bloque;
import com.fiderity.backend.models.User;
import com.fiderity.backend.repositories.BloqueRepository;
import com.fiderity.backend.repositories.CitaRepository;
import com.fiderity.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bloques")
public class BloqueController {

    @Autowired private BloqueRepository bloqueRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private CitaRepository citaRepository;

    // 1. PRIVADO (EMPLEADO): Crear un Bloque (Abrir agenda)
    @PostMapping("/crear")
    public ResponseEntity<?> crearBloque(@RequestBody Bloque bloque) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User empleado = userRepository.findByEmail(email).get();
        
        bloque.setEmpleado(empleado);
        
        // Evitar duplicados (mismo día y hora)
        List<Bloque> existentes = bloqueRepository.findByEmpleadoIdAndFechaOrderByHoraInicioAsc(empleado.getId(), bloque.getFecha());
        boolean existe = existentes.stream().anyMatch(b -> b.getHoraInicio().equals(bloque.getHoraInicio()));
        
        if (existe) {
            return ResponseEntity.badRequest().body("Ya tienes un bloque a esa hora.");
        }

        bloqueRepository.save(bloque);
        return ResponseEntity.ok(bloque);
    }

    // 2. PRIVADO (EMPLEADO): Ver mis bloques de un día (o todos si no mando fecha)
    @GetMapping("/mis-bloques")
    public List<Bloque> getMisBloques(@RequestParam(required = false) String fecha) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User empleado = userRepository.findByEmail(email).get();

        if (fecha != null) {
            return bloqueRepository.findByEmpleadoIdAndFechaOrderByHoraInicioAsc(empleado.getId(), LocalDate.parse(fecha));
        }
        return bloqueRepository.findByEmpleadoId(empleado.getId());
    }

    // 3. PRIVADO (EMPLEADO): Eliminar un bloque (Cerrar agenda)
    @DeleteMapping("/{id}")
    public void eliminarBloque(@PathVariable Long id) {
        bloqueRepository.deleteById(id);
    }

    // 4. PÚBLICO (CLIENTE): Ver horas DISPONIBLES reales
    // Lógica: Trae los bloques creados por el empleado MENOS los que ya tienen cita reservada
    @GetMapping("/disponibles")
    public List<String> getHorasDisponiblesCliente(@RequestParam Long empleadoId, @RequestParam String fecha) {
        LocalDate dia = LocalDate.parse(fecha);
        
        // A. Obtenemos los bloques que el empleado abrió
        List<Bloque> bloques = bloqueRepository.findByEmpleadoIdAndFechaOrderByHoraInicioAsc(empleadoId, dia);
        
        // B. Obtenemos el nombre del empleado para buscar sus citas
        User empleado = userRepository.findById(empleadoId).get();
        
        // C. Filtramos: Si ya hay una cita a esa hora, NO devolvemos el bloque
        List<String> horasLibres = new ArrayList<>();
        
        for (Bloque b : bloques) {
            LocalDateTime momentoExacto = LocalDateTime.of(dia, b.getHoraInicio());
            boolean ocupado = citaRepository.existsByBarberoAndFecha(empleado.getName(), momentoExacto);
            
            if (!ocupado) {
                horasLibres.add(b.getHoraInicio().toString()); // "10:00", "11:30"
            }
        }
        
        return horasLibres;
    }
}