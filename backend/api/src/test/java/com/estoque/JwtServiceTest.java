package com.estoque;

import com.auth.service.JwtService;
import com.auth.service.TokenRevocationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JwtService - unidade")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class JwtServiceTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(JwtServiceTest.class);

    @Test
    @Order(1)
    @DisplayName("Deve gerar, validar e extrair identidade do token")
    void deveGerarValidarERetirarIdentidadeDoToken() {
        LOGGER.info("[TESTE] Preparando geração de JWT");
        JwtService jwtService = new JwtService(
                "chave-de-teste-com-mais-de-32-caracteres-seguros",
                30
        );

        String token = jwtService.gerarToken("admin", "ADMIN");

        assertTrue(jwtService.tokenValido(token));
        assertEquals("admin", jwtService.extrairUsername(token));
        assertEquals("ADMIN", jwtService.extrairClaims(token).get("role"));
    }

    @Test
    @Order(2)
    @DisplayName("Deve marcar e identificar um token revogado")
    void deveMarcarTokenComoRevogado() {
        LOGGER.info("[TESTE] Preparando revogação de JWT");
        TokenRevocationService service = new TokenRevocationService();
        service.revoke("token-id");

        assertTrue(service.isRevoked("token-id"));
    }
}
