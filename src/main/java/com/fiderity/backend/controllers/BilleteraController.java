package com.fiderity.backend.controllers;

import com.fiderity.backend.models.Billetera;
import com.fiderity.backend.models.User;
import com.fiderity.backend.repositories.BilleteraRepository;
import com.fiderity.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/billeteras")
public class BilleteraController {

    @Autowired
    private BilleteraRepository billeteraRepository;

    @Autowired
    private UserRepository userRepository;

    // 1. OBTENER MIS PUNTOS (Cliente)
    // Este endpoint es llamado por 'puntosService.js' para mostrar las tarjetas en el frontend
    @GetMapping("/mis-puntos")
    public List<Billetera> getMisPuntos() {
        // Obtenemos el usuario que está logueado actualmente
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User usuario = userRepository.findByEmail(email).orElseThrow();
        
        // Buscamos todas las billeteras asociadas a este cliente
        return billeteraRepository.findByClienteId(usuario.getId());
    }
    
    // (Opcional) Ver puntos de un cliente específico en una tienda (Para validaciones extra)
    @GetMapping("/cliente/{clienteId}/tienda/{tiendaId}")
    public ResponseEntity<?> getPuntosClienteTienda(@PathVariable Long clienteId, @PathVariable Long tiendaId) {
        return billeteraRepository.findByClienteIdAndTiendaId(clienteId, tiendaId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}