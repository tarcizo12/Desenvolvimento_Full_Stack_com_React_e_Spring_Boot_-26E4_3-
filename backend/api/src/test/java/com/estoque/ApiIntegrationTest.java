package com.estoque;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("API REST - testes de integracao com H2")
class ApiIntegrationTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiIntegrationTest.class);

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @BeforeEach
    void registrarInicio() {
        LOGGER.info("[TESTE] Iniciando cenário de integração da API com banco H2");
    }

    @Test
    @DisplayName("Login valido deve emitir JWT")
    void loginValidoDeveEmitirJwt() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"admin123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    @DisplayName("Usuario autenticado deve consultar seus dados pelo endpoint me")
    void usuarioAutenticadoDeveConsultarDadosAtuais() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    @DisplayName("Dados invalidos devem retornar erro de validacao")
    void dadosInvalidosDevemRetornarErroDeValidacao() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        mockMvc.perform(post("/com/api/categorias")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"","descricao":"Teste"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Login invalido deve retornar nao autorizado")
    void loginInvalidoDeveRetornarNaoAutorizado() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"senha-incorreta"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Endpoint protegido deve rejeitar acesso sem JWT")
    void endpointProtegidoDeveRejeitarSemJwt() throws Exception {
        mockMvc.perform(get("/com/api/produtos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("USER deve consultar mas nao alterar categorias")
    void usuarioComumNaoPodeAlterarDados() throws Exception {
        String userToken = obterToken("user", "user123");

        mockMvc.perform(get("/com/api/categorias")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/com/api/categorias")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Categoria bloqueada","descricao":"Teste"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("ADMIN deve criar categoria e logout deve revogar JWT")
    void adminPodeCriarCategoriaELogoutRevogaToken() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        mockMvc.perform(post("/com/api/categorias")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Eletronicos","descricao":"Produtos eletrônicos"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Eletronicos"));

        mockMvc.perform(post("/auth/logout")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/com/api/categorias")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isUnauthorized());
    }

    private String obterToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginPayload(username, password))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsByteArray());
        return body.get("accessToken").asText();
    }

    private record LoginPayload(String username, String password) {}
}
