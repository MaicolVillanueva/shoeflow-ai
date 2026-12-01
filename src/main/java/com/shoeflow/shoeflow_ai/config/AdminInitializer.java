package com.shoeflow.shoeflow_ai.config;

import com.shoeflow.shoeflow_ai.entity.Rol;
import com.shoeflow.shoeflow_ai.entity.Usuario;
import com.shoeflow.shoeflow_ai.repository.RolRepository;
import com.shoeflow.shoeflow_ai.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    CommandLineRunner crearAdminInicial(RolRepository rolRepo,
                                        UsuarioRepository usuarioRepo,
                                        PasswordEncoder encoder) {
        return args -> {
            if (!usuarioRepo.existsByNombreUsuario("admin")) {
                Rol rolAdmin = rolRepo.findByNombre("ADMINISTRADOR")
                        .orElseThrow(() -> new IllegalStateException("Falta el rol ADMINISTRADOR en la BD"));

                Usuario admin = new Usuario();
                admin.setRol(rolAdmin);
                admin.setNombres("Administrador");
                admin.setApellidos("Taller");
                admin.setCorreo("admin@shoeflow.local");
                admin.setNombreUsuario("admin");
                admin.setPasswordHash(encoder.encode("admin123"));
                admin.setEstado(true);
                usuarioRepo.save(admin);
            }
        };
    }
}