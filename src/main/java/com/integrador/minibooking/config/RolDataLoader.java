package com.integrador.minibooking.config;

import com.integrador.minibooking.model.Rol;
import com.integrador.minibooking.repository.RolRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class RolDataLoader {

    @Bean
    @Order(0)
    CommandLineRunner cargarRoles(RolRepository rolRepository) {
        return args -> {
            crearRolSiNoExiste(rolRepository, "CLIENTE");
            crearRolSiNoExiste(rolRepository, "ADMIN");
            crearRolSiNoExiste(rolRepository, "SUPER_ADMIN");
        };
    }

    private void crearRolSiNoExiste(RolRepository rolRepository, String nombre) {
        if (!rolRepository.existsByNombre(nombre)) {
            rolRepository.save(new Rol(nombre));
        }
    }
}
