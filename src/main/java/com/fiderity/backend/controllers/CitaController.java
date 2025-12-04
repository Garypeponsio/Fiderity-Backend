package com.fiderity.backend.controllers;

import com.fiderity.backend.models.*;
import com.fiderity.backend.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

    @Autowired private CitaRepository citaRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private BilleteraRepository billeteraRepository;
    @Autowired private ServicioRepository servicioRepository;

    // 1. GETTERS

    // Obtener citas del cliente logueado
    @GetMapping
    public List<Cita> getMisCitas() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User usuario = userRepository.findByEmail(email).orElseThrow();
        return citaRepository.findByUsuarioId(usuario.getId());
    }

    // Admin: Ver todas las citas del sistema (o filtrar por su tienda si lo implementas)
    @GetMapping("/admin/todas")
    public List<Cita> getTodasLasCitas() {
        return citaRepository.findAll();
    }

    // Empleado: Ver su propia agenda
    @GetMapping("/empleado")
    public List<Cita> getCitasDeEmpleado() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User empleado = userRepository.findByEmail(email).orElseThrow();
        // Nota: Asumimos que el nombre del empleado es único o usamos el nombre guardado en la cita
        return citaRepository.findByBarbero(empleado.getName());
    }

    // 2. CREAR CITA (Cliente)
    @PostMapping
    public ResponseEntity<?> crearCita(@RequestBody Cita cita) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User usuario = userRepository.findByEmail(email).orElseThrow();
        
        cita.setUsuario(usuario);
        cita.setEstado("PENDIENTE");

        LocalDateTime fecha = cita.getFecha();
        if (fecha == null || fecha.isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body("La fecha es inválida o está en el pasado.");
        }

        // Validación simple de disponibilidad
        boolean ocupado = citaRepository.existsByBarberoAndFecha(cita.getBarbero(), fecha);
        if (ocupado) return ResponseEntity.badRequest().body("Este horario ya está ocupado.");

        return ResponseEntity.ok(citaRepository.save(cita));
    }

    // 3. COMPLETAR CITA (Empleado) - AQUÍ ESTÁ LA LÓGICA DE PUNTOS ARREGLADA
    @PutMapping("/{id}/completar")
    @Transactional // Importante para asegurar consistencia en la BD
    public ResponseEntity<?> completarCita(@PathVariable Long id) {
        Cita cita = citaRepository.findById(id).orElse(null);
        
        if (cita == null) return ResponseEntity.notFound().build();
        
        // Evitar sumar puntos doble si ya estaba completada
        if ("COMPLETADA".equals(cita.getEstado())) {
            return ResponseEntity.ok("La cita ya estaba registrada como completada.");
        }

        // 1. Cambiar estado
        cita.setEstado("COMPLETADA");
        citaRepository.save(cita);

        try {
            System.out.println("Intentando asignar puntos para la cita ID: " + id);

            // 2. Identificar al Empleado (Barbero) para saber a qué Tienda pertenece
            // Buscamos al usuario barbero por su nombre exacto guardado en la cita
            Optional<User> empleadoOpt = userRepository.findByName(cita.getBarbero());

            if (empleadoOpt.isPresent()) {
                User empleado = empleadoOpt.get();
                Tienda tienda = empleado.getTienda();
                
                if (tienda != null) {
                    // 3. Buscar cuántos puntos da el servicio realizado
                    // Buscamos en los servicios de este empleado el que tenga el mismo nombre
                    List<Servicio> serviciosDelEmpleado = servicioRepository.findByEmpleadoId(empleado.getId());
                    
                    Optional<Servicio> servicioReal = serviciosDelEmpleado.stream()
                        .filter(s -> s.getNombre().trim().equalsIgnoreCase(cita.getServicio().trim()))
                        .findFirst();

                    // Si encontramos el servicio, obtenemos sus puntos, si no, es 0
                    int puntosAGanar = servicioReal.map(Servicio::getPuntosRecompensa).orElse(0);

                    System.out.println("Servicio encontrado: " + (servicioReal.isPresent() ? "SÍ" : "NO"));
                    System.out.println("Puntos a ganar: " + puntosAGanar);

                    if (puntosAGanar > 0) {
                        User cliente = cita.getUsuario();

                        // 4. Buscar o Crear Billetera (Wallet)
                        Billetera billetera = billeteraRepository.findByClienteIdAndTiendaId(cliente.getId(), tienda.getId())
                                .orElse(new Billetera());
                        
                        // Si es nueva, configuramos los datos iniciales
                        if (billetera.getId() == null) {
                            System.out.println("Creando nueva billetera para el cliente...");
                            billetera.setCliente(cliente);
                            billetera.setTienda(tienda);
                            billetera.setPuntosActuales(0);
                        }

                        // 5. Sumar y Guardar
                        billetera.setPuntosActuales(billetera.getPuntosActuales() + puntosAGanar);
                        billeteraRepository.save(billetera);
                        
                        return ResponseEntity.ok("Cita completada. ¡Se sumaron " + puntosAGanar + " puntos al cliente!");
                    }
                } else {
                    System.out.println("Advertencia: El empleado no tiene tienda asignada.");
                }
            } else {
                System.out.println("Advertencia: No se encontró al usuario empleado con nombre: " + cita.getBarbero());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error en la lógica de puntos: " + e.getMessage());
            // No retornamos error 500 para no bloquear al empleado, la cita ya se marcó como completada.
        }

        return ResponseEntity.ok("Cita marcada como completada (Sin asignación de puntos).");
    }

    // 4. CANCELAR CITA
    @PutMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelarCita(@PathVariable Long id) {
        Cita cita = citaRepository.findById(id).orElse(null);
        if (cita == null) return ResponseEntity.notFound().build();
        
        // Solo permitimos cancelar si está pendiente
        if ("PENDIENTE".equals(cita.getEstado())) {
            cita.setEstado("CANCELADA");
            citaRepository.save(cita);
            return ResponseEntity.ok("Cita cancelada correctamente.");
        }
        
        return ResponseEntity.badRequest().body("No se puede cancelar una cita que ya fue completada o cancelada.");
    }
}