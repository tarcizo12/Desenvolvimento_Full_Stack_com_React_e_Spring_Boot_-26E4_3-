package com.auth.config;

import com.auth.entity.UsuarioEntity;
import com.auth.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UsuarioInicialConfig {

    @Bean
    CommandLineRunner criarUsuariosIniciais(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.auth.admin.username:admin}") String adminUsername,
            @Value("${app.auth.admin.password:admin123}") String adminPassword,
            @Value("${app.auth.user.username:user}") String userUsername,
            @Value("${app.auth.user.password:user123}") String userPassword) {
        return args -> {
            if (usuarioRepository.findByUsernameAndAtivoTrue(adminUsername).isEmpty()) {
                usuarioRepository.save(new UsuarioEntity(
                        adminUsername,
                        passwordEncoder.encode(adminPassword),
                        "ADMIN"
                ));
            }
            if (usuarioRepository.findByUsernameAndAtivoTrue(userUsername).isEmpty()) {
                usuarioRepository.save(new UsuarioEntity(
                        userUsername,
                        passwordEncoder.encode(userPassword),
                        "USER"
                ));
            }
        };
    }
}
