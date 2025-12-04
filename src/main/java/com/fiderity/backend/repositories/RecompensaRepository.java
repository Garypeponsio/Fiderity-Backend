package com.fiderity.backend.repositories;

import com.fiderity.backend.models.Recompensa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecompensaRepository extends JpaRepository<Recompensa, Long> {
    List<Recompensa> findByTiendaId(Long tiendaId);
}