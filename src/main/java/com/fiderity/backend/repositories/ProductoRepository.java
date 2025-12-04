package com.fiderity.backend.repositories;

import com.fiderity.backend.models.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    // Buscar todos los productos donde la tienda tenga el ID X
    List<Producto> findByTiendaId(Long tiendaId);
}