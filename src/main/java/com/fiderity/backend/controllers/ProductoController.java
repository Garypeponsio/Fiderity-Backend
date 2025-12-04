package com.fiderity.backend.controllers;

import com.fiderity.backend.models.Producto;
import com.fiderity.backend.models.Tienda;
import com.fiderity.backend.repositories.ProductoRepository;
import com.fiderity.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired private ProductoRepository productoRepository;
    @Autowired private UserRepository userRepository;

    // Helper para sacar el email del token
    private String getEmailConectado() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // 1. PÚBLICO: Ver productos de una tienda específica
    @GetMapping("/tienda/{tiendaId}")
    public List<Producto> getProductosPorTienda(@PathVariable Long tiendaId) {
        return productoRepository.findByTiendaId(tiendaId);
    }

    // 2. PRIVADO (ADMIN): Ver Mis Productos
    @GetMapping("/mis-productos")
    public List<Producto> getMisProductos() {
        // Usamos la consulta directa para asegurar datos frescos
        Tienda miTienda = userRepository.findTiendaByEmail(getEmailConectado());
        
        if (miTienda == null) return List.of();
        return productoRepository.findByTiendaId(miTienda.getId());
    }

    // 3. PRIVADO (ADMIN): Crear Producto
    @PostMapping("/crear")
    public ResponseEntity<?> crearProducto(@RequestBody Producto producto) {
        // Consultamos la tienda directamente a la BD (Saltando caché)
        Tienda miTienda = userRepository.findTiendaByEmail(getEmailConectado());
        
        System.out.println("--- INTENTO DE CREAR PRODUCTO ---");
        
        if (miTienda == null) {
            System.out.println("❌ ERROR: La BD dice que este usuario no tiene tienda.");
            return ResponseEntity.badRequest().body("ERROR: No tienes tienda asignada. Ve a 'Datos Tienda' y guarda de nuevo.");
        }

        System.out.println("✅ Tienda encontrada: " + miTienda.getNombre() + " (ID: " + miTienda.getId() + ")");

        producto.setTienda(miTienda);
        productoRepository.save(producto);
        return ResponseEntity.ok(producto);
    }

    // 4. PRIVADO (ADMIN): Eliminar
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarProducto(@PathVariable Long id) {
        Tienda miTienda = userRepository.findTiendaByEmail(getEmailConectado());
        
        if (miTienda == null) return ResponseEntity.status(403).body("No tienes tienda.");

        return productoRepository.findById(id).map(prod -> {
            // Verificar que el producto sea mío
            if (prod.getTienda().getId().equals(miTienda.getId())) {
                productoRepository.delete(prod);
                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.status(403).body("No autorizado.");
            }
        }).orElse(ResponseEntity.notFound().build());
    }
}