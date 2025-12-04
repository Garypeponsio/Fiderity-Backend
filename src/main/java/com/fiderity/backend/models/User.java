package com.fiderity.backend.models;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import com.fasterxml.jackson.annotation.JsonIgnore; // Importante para evitar errores de bucle

import java.util.Collection;
import java.util.List;

@Data
@Entity
@Table(name = "users")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String role; // "ADMIN", "CLIENTE", "EMPLEADO"

    // --- NUEVO: RELACIÓN CON TIENDA ---
    // Esto permite asignar un empleado a una tienda específica.
    @ManyToOne
    @JoinColumn(name = "tienda_id")
    @JsonIgnore // Evita que al pedir el usuario, Java intente traer toda la tienda infinitamente
    private Tienda tienda;
    // ----------------------------------

    // Métodos obligatorios de Spring Security (UserDetails)
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}