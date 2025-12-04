package com.fiderity.backend.config;

import com.fiderity.backend.models.User;
import com.fiderity.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // SOLO SI NO HAY USUARIOS, CREAMOS AL ADMIN INICIAL
        // Todo lo demás (Tiendas, Empleados, Servicios) se creará desde la Web.
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setName("Admin Supremo");
            admin.setEmail("admin@test.com");
            admin.setPassword(passwordEncoder.encode("123"));
            admin.setRole("ADMIN");
            // Nace sin tienda. Debe crearla en /mi-tienda
            
            userRepository.save(admin);
            System.out.println("✅ SISTEMA LIMPIO INICIADO (Solo Admin creado)");
        }
    }
}