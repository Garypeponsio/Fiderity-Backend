package com.fiderity.backend.repositories;

import com.fiderity.backend.models.User;
import com.fiderity.backend.models.Tienda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);

    // Método necesario para buscar el empleado por nombre en CitaController
    Optional<User> findByName(String name);

    // Buscar empleados de una tienda
    List<User> findByRoleAndTiendaId(String role, Long tiendaId);

    @Query("SELECT u.tienda FROM User u WHERE u.email = :email")
    Tienda findTiendaByEmail(String email);
}