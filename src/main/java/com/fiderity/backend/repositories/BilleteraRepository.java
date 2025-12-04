package com.fiderity.backend.repositories;

import com.fiderity.backend.models.Billetera;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface BilleteraRepository extends JpaRepository<Billetera, Long> {
    
    // Buscar la billetera exacta de un cliente en una tienda específica
    Optional<Billetera> findByClienteIdAndTiendaId(Long clienteId, Long tiendaId);
    
    // Ver todos los puntos de un cliente (para su perfil futuro)
    List<Billetera> findByClienteId(Long clienteId);
}