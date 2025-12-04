package com.fiderity.backend.controllers;

import com.fiderity.backend.models.*;
import com.fiderity.backend.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recompensas")
public class RecompensaController {

    @Autowired private RecompensaRepository recompensaRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private BilleteraRepository billeteraRepository;

    // 1. OBTENER RECOMPENSAS DE UNA TIENDA (Público)
    @GetMapping("/tienda/{tiendaId}")
    public List<Recompensa> getRecompensasPorTienda(@PathVariable Long tiendaId) {
        return recompensaRepository.findByTiendaId(tiendaId);
    }

    // 2. CREAR RECOMPENSA (Admin Tienda)
    @PostMapping
    public ResponseEntity<?> crearRecompensa(@RequestBody Recompensa recompensa) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User admin = userRepository.findByEmail(email).get();

        if (admin.getTienda() == null) {
            return ResponseEntity.badRequest().body("No tienes una tienda configurada.");
        }

        recompensa.setTienda(admin.getTienda());
        return ResponseEntity.ok(recompensaRepository.save(recompensa));
    }

    // 3. CANJEAR RECOMPENSA (Cliente)
    @PostMapping("/{id}/canjear")
    public ResponseEntity<?> canjearRecompensa(@PathVariable Long id) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User cliente = userRepository.findByEmail(email).get();

        Recompensa recompensa = recompensaRepository.findById(id).orElse(null);
        if (recompensa == null) return ResponseEntity.notFound().build();

        Tienda tienda = recompensa.getTienda();

        // Buscar Billetera
        Billetera billetera = billeteraRepository.findByClienteIdAndTiendaId(cliente.getId(), tienda.getId()).orElse(null);

        if (billetera == null || billetera.getPuntosActuales() < recompensa.getCostoPuntos()) {
            return ResponseEntity.badRequest().body("Puntos insuficientes para este canje.");
        }

        // Restar Puntos
        billetera.setPuntosActuales(billetera.getPuntosActuales() - recompensa.getCostoPuntos());
        billeteraRepository.save(billetera);

        // AQUÍ PODRÍAS GUARDAR UN "HISTORIAL DE CANJES" O GENERAR UN CUPÓN
        return ResponseEntity.ok("Canje exitoso. Te quedan " + billetera.getPuntosActuales() + " puntos.");
    }
    
    // 4. ELIMINAR (Admin)
    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        recompensaRepository.deleteById(id);
    }
}