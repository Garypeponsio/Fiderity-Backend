package com.fiderity.backend.controllers;

import com.fiderity.backend.models.Tienda;
import com.fiderity.backend.models.User;
import com.fiderity.backend.repositories.TiendaRepository;
import com.fiderity.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tiendas")
public class TiendaController {

    @Autowired private TiendaRepository tiendaRepository;
    @Autowired private UserRepository userRepository;

    // 1. PÚBLICO: Ver todas
    @GetMapping
    public List<Tienda> getAllTiendas() {
        return tiendaRepository.findAll();
    }

    // 2. PÚBLICO: Ver detalle
    @GetMapping("/{id}")
    public ResponseEntity<Tienda> getTiendaById(@PathVariable Long id) {
        return tiendaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 3. PRIVADO (ADMIN): Ver mi tienda
    @GetMapping("/mi-tienda")
    public ResponseEntity<?> getMiTienda() {
        User admin = getAdminConectado();
        if (admin.getTienda() == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(admin.getTienda());
    }

    // 4. PRIVADO (ADMIN): Guardar mi tienda
    @PostMapping("/mi-tienda")
    public ResponseEntity<?> guardarMiTienda(@RequestBody Tienda datosTienda) {
        User admin = getAdminConectado();
        Tienda tienda = admin.getTienda();

        if (tienda == null) {
            tienda = new Tienda();
            // CORRECCIÓN: Las tiendas nuevas empiezan con 0.0 estrellas
            tienda.setCalificacion(0.0); 
        }

        // Actualizamos datos
        tienda.setNombre(datosTienda.getNombre());
        tienda.setDireccion(datosTienda.getDireccion());
        tienda.setDescripcion(datosTienda.getDescripcion());
        tienda.setImagenUrl(datosTienda.getImagenUrl());

        // Guardamos
        tienda = tiendaRepository.save(tienda);

        // Auto-reparación de vínculo
        admin.setTienda(tienda);
        userRepository.save(admin); 

        return ResponseEntity.ok(tienda);
    }

    private User getAdminConectado() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).get();
    }
}