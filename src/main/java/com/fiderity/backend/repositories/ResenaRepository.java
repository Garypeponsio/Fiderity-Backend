package com.fiderity.backend.repositories;

import com.fiderity.backend.models.Resena;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResenaRepository extends JpaRepository<Resena, Long> {
    List<Resena> findByTiendaId(Long tiendaId);
}