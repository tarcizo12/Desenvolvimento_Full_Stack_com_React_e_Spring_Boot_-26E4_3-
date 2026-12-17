package com.estoque;

import com.auth.dto.LoginRequest;
import com.auth.dto.LoginResponse;
import com.auth.entity.UsuarioEntity;
import com.auth.repository.UsuarioRepository;
import com.auth.service.AuthService;
import com.auth.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("AuthService - unidade")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthServiceTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthServiceTest.class);

    private UsuarioRepository usuarioRepository;
    private AuthService authService;

    @BeforeEach
    void preparar() {
        LOGGER.info("[TESTE] Preparando mocks de autenticação");
        usuarioRepository = mock(UsuarioRepository.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        JwtService jwtService = new JwtService(
                "chave-unitaria-com-pelo-menos-32-caracteres",
                30
        );
        authService = new AuthService(usuarioRepository, encoder, jwtService);
    }

    @Test
    @Order(1)
    @DisplayName("Credenciais validas devem gerar LoginResponse")
    void loginValidoGeraResposta() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        UsuarioEntity usuario = new UsuarioEntity(
                "admin",
                encoder.encode("admin123"),
                "ADMIN"
        );
        when(usuarioRepository.findByUsernameAndAtivoTrue("admin"))
                .thenReturn(Optional.of(usuario));

        LoginResponse response = authService.login(
                new LoginRequest("admin", "admin123")
        );

        assertNotNull(response.accessToken());
        assertEquals("ADMIN", response.role());
    }

    @Test
    @Order(2)
    @DisplayName("Senha incorreta deve ser rejeitada")
    void senhaIncorretaDeveSerRejeitada() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        when(usuarioRepository.findByUsernameAndAtivoTrue("admin"))
                .thenReturn(Optional.of(new UsuarioEntity(
                        "admin",
                        encoder.encode("outra-senha"),
                        "ADMIN"
                )));

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("admin", "admin123")));
    }
}
