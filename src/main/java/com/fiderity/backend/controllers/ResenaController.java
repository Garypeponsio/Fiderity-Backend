package com.fiderity.backend.controllers;

import com.fiderity.backend.models.*;
import com.fiderity.backend.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/resenas")
public class ResenaController {

    @Autowired private ResenaRepository resenaRepository;
    @Autowired private TiendaRepository tiendaRepository;
    @Autowired private UserRepository userRepository;

    // 1. Ver reseñas
    @GetMapping("/tienda/{tiendaId}")
    public List<Resena> getResenas(@PathVariable Long tiendaId) {
        return resenaRepository.findByTiendaId(tiendaId);
    }

    // 2. Crear reseña y actualizar promedio
    @PostMapping("/crear")
    public ResponseEntity<?> crearResena(@RequestBody Resena resena, @RequestParam Long tiendaId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User cliente = userRepository.findByEmail(email).get();
        Tienda tienda = tiendaRepository.findById(tiendaId).orElse(null);

        if (tienda == null) return ResponseEntity.badRequest().body("Tienda no existe");

        // Guardar la reseña nueva
        resena.setUsuario(cliente);
        resena.setTienda(tienda);
        resena.setFecha(LocalDate.now());
        resenaRepository.save(resena);

        // CÁLCULO DEL PROMEDIO REAL
        List<Resena> todas = resenaRepository.findByTiendaId(tiendaId);
        
        if (!todas.isEmpty()) {
            double suma = todas.stream().mapToInt(Resena::getCalificacion).sum();
            double promedio = suma / todas.size();
            
            // Redondear a 1 decimal (Ej: 4.3)
            promedio = Math.round(promedio * 10.0) / 10.0;
            
            tienda.setCalificacion(promedio);
            tiendaRepository.save(tienda);
        }

        return ResponseEntity.ok(resena);
    }
}