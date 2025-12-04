package com.fiderity.backend.controllers;

import com.fiderity.backend.models.User;
import com.fiderity.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Helper para obtener usuario conectado
    private User getUsuarioConectado() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).get();
    }

    // 1. Obtener empleados de una tienda (Público)
    @GetMapping("/empleados/tienda/{tiendaId}")
    public List<User> getEmpleadosPorTienda(@PathVariable Long tiendaId) {
        return userRepository.findByRoleAndTiendaId("EMPLEADO", tiendaId);
    }

    // 2. Obtener MIS empleados (Para el Admin)
    @GetMapping("/mis-empleados")
    public List<User> getMisEmpleados() {
        User admin = getUsuarioConectado();
        if (admin.getTienda() == null) return List.of();
        return userRepository.findByRoleAndTiendaId("EMPLEADO", admin.getTienda().getId());
    }

    // 3. Crear Empleado (Para el Admin)
    @PostMapping("/crear-empleado")
    public ResponseEntity<?> crearEmpleado(@RequestBody User empleadoNuevo) {
        User admin = getUsuarioConectado();

        if (admin.getTienda() == null) {
            return ResponseEntity.badRequest().body("Error: Debes tener una tienda registrada.");
        }
        if (userRepository.findByEmail(empleadoNuevo.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("El email ya está registrado.");
        }

        empleadoNuevo.setPassword(passwordEncoder.encode(empleadoNuevo.getPassword()));
        empleadoNuevo.setRole("EMPLEADO");
        empleadoNuevo.setTienda(admin.getTienda());

        userRepository.save(empleadoNuevo);
        return ResponseEntity.ok("Empleado creado con éxito.");
    }

    // --- NUEVO: PERFIL DE USUARIO ---

    // 4. Ver Mi Perfil (Datos actuales)
    @GetMapping("/mi-perfil")
    public ResponseEntity<?> getMiPerfil() {
        User yo = getUsuarioConectado();
        // Ocultamos la password antes de enviarla
        yo.setPassword(null); 
        return ResponseEntity.ok(yo);
    }

    // 5. Actualizar Mi Perfil (Nombre y Password)
    @PutMapping("/mi-perfil")
    public ResponseEntity<?> updateMiPerfil(@RequestBody Map<String, String> datos) {
        User yo = getUsuarioConectado();
        
        String nuevoNombre = datos.get("name");
        String nuevaPass = datos.get("password");

        if (nuevoNombre != null && !nuevoNombre.isEmpty()) {
            yo.setName(nuevoNombre);
        }

        if (nuevaPass != null && !nuevaPass.isEmpty()) {
            yo.setPassword(passwordEncoder.encode(nuevaPass));
        }

        userRepository.save(yo);
        return ResponseEntity.ok("Perfil actualizado correctamente.");
    }
}