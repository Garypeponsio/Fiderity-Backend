package com.fiderity.backend.controllers;

import com.fiderity.backend.config.JwtUtil;
import com.fiderity.backend.models.User;
import com.fiderity.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    // REGISTRO (Actualizado para aceptar Roles)
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("El email ya existe");
        }
        
        // Encriptamos la contraseña
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Si el frontend no manda rol, asignamos CLIENTE por defecto.
        // Pero si manda ADMIN (desde la landing page), lo respetamos.
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("CLIENTE"); 
        }
        
        userRepository.save(user);
        return ResponseEntity.ok("Usuario registrado con éxito");
    }

    // LOGIN (Sin cambios, pero te lo paso completo)
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
        String email = loginData.get("email");
        String password = loginData.get("password");

        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(password, user.getPassword())) {
                String token = jwtUtil.generateToken(email);
                
                Map<String, Object> response = new HashMap<>();
                response.put("token", token);
                response.put("name", user.getName());
                response.put("role", user.getRole());
                
                return ResponseEntity.ok(response);
            }
        }
        return ResponseEntity.status(401).body("Credenciales inválidas");
    }
}