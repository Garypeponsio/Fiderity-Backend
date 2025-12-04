package com.fiderity.backend.repositories;
import com.fiderity.backend.models.Tienda;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TiendaRepository extends JpaRepository<Tienda, Long> {
}