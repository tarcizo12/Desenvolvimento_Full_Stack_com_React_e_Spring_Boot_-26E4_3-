package com.estoque;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("API REST - testes de integracao com H2")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ApiIntegrationTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiIntegrationTest.class);
    private static Long categoriaId;
    private static Long fornecedorId;
    private static Long produtoId;

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @BeforeEach
    void registrarInicio() {
        LOGGER.info("[TESTE] Iniciando cenário de integração da API com banco H2");
    }

    @Test
    @Order(1)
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
    @Order(2)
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
    @Order(3)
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
    @Order(4)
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
    @Order(5)
    @DisplayName("Endpoint protegido deve rejeitar acesso sem JWT")
    void endpointProtegidoDeveRejeitarSemJwt() throws Exception {
        mockMvc.perform(get("/com/api/produtos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(6)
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
    @Order(7)
    @DisplayName("ADMIN deve criar categoria e logout deve revogar JWT")
    void adminPodeCriarCategoria() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        MvcResult resultado = mockMvc.perform(post("/com/api/categorias")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Eletronicos","descricao":"Produtos eletrônicos"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Eletronicos"))
                .andReturn();

        categoriaId = objectMapper.readTree(
                resultado.getResponse().getContentAsByteArray()).get("id").asLong();
    }

    @Test
    @Order(8)
    @DisplayName("Deve rejeitar categoria duplicada")
    void deveRejeitarCategoriaDuplicada() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        mockMvc.perform(post("/com/api/categorias")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Eletronicos","descricao":"Duplicada"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem")
                        .value("Já existe uma categoria com esse nome."));
    }

    @Test
    @Order(9)
    @DisplayName("ADMIN deve criar fornecedor")
    void adminDeveCriarFornecedor() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        MvcResult resultado = mockMvc.perform(post("/com/api/fornecedores")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome":"Fornecedor Integracao",
                                  "cnpj":"11.111.111/0001-11",
                                  "telefone":"(11)99999-1111",
                                  "email":"integracao@example.com",
                                  "endereco":"Rua dos Testes, 100"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Fornecedor Integracao"))
                .andReturn();

        fornecedorId = objectMapper.readTree(
                resultado.getResponse().getContentAsByteArray()).get("id").asLong();
    }

    @Test
    @Order(10)
    @DisplayName("Deve rejeitar fornecedor com CNPJ duplicado")
    void deveRejeitarFornecedorDuplicado() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        mockMvc.perform(post("/com/api/fornecedores")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Duplicado","cnpj":"11.111.111/0001-11"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem")
                        .value("Já existe um fornecedor com esse CNPJ."));
    }

    @Test
    @Order(11)
    @DisplayName("ADMIN deve importar fornecedores por CSV")
    void adminDeveImportarCsv() throws Exception {
        String adminToken = obterToken("admin", "admin123");
        MockMultipartFile arquivo = new MockMultipartFile(
                "arquivo",
                "fornecedores.csv",
                "text/csv",
                """
                nome,cnpj,telefone,email,endereco
                Fornecedor CSV,22.222.222/0001-22,(11)98888-2222,csv@example.com,Rua CSV 200
                """.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart(HttpMethod.PUT, "/com/api/fornecedores/importacao")
                        .file(arquivo)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Importação concluída: 1 fornecedor(es) inserido(s), 0 duplicado(s) ignorado(s)."));
    }

    @Test
    @Order(12)
    @DisplayName("ADMIN deve criar produto perecivel")
    void adminDeveCriarProdutoPerecivel() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        MvcResult resultado = mockMvc.perform(post("/com/api/produtos")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome":"Leite Integral",
                                  "descricao":"Leite para testes",
                                  "preco":8.50,
                                  "quantidadeEstoque":25,
                                  "idCategoria":%d,
                                  "idFornecedor":%d,
                                  "perecivel":true,
                                  "dataValidade":"2099-12-31",
                                  "lote":"LOTE-INTEGRACAO"
                                }
                                """.formatted(categoriaId, fornecedorId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Leite Integral"))
                .andExpect(jsonPath("$.perecivel").value(true))
                .andReturn();

        produtoId = objectMapper.readTree(
                resultado.getResponse().getContentAsByteArray()).get("idProduto").asLong();
    }

    @Test
    @Order(13)
    @DisplayName("USER deve listar produtos mas nao alterar")
    void userDeveConsultarProdutos() throws Exception {
        String userToken = obterToken("user", "user123");

        mockMvc.perform(get("/com/api/produtos")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.nome == 'Leite Integral')]").exists());

        mockMvc.perform(delete("/com/api/produtos/" + produtoId)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(14)
    @DisplayName("ADMIN deve consultar produto por ID")
    void adminDeveConsultarProdutoPorId() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        mockMvc.perform(get("/com/api/produtos/" + produtoId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProduto").value(produtoId))
                .andExpect(jsonPath("$.nome").value("Leite Integral"));
    }

    @Test
    @Order(15)
    @DisplayName("ADMIN deve atualizar produto")
    void adminDeveAtualizarProduto() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        mockMvc.perform(put("/com/api/produtos/" + produtoId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome":"Leite Integral Atualizado",
                                  "descricao":"Atualizado pelo teste",
                                  "preco":9.25,
                                  "quantidadeEstoque":18,
                                  "idCategoria":%d,
                                  "idFornecedor":%d,
                                  "perecivel":true,
                                  "dataValidade":"2099-12-31",
                                  "lote":"LOTE-ATUALIZADO"
                                }
                                """.formatted(categoriaId, fornecedorId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Leite Integral Atualizado"))
                .andExpect(jsonPath("$.quantidadeEstoque").value(18));
    }

    @Test
    @Order(16)
    @DisplayName("Deve rejeitar produto perecivel sem validade")
    void deveRejeitarProdutoPerecivelSemValidade() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        mockMvc.perform(post("/com/api/produtos")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome":"Produto invalido",
                                  "preco":10.0,
                                  "quantidadeEstoque":1,
                                  "idCategoria":%d,
                                  "idFornecedor":%d,
                                  "perecivel":true,
                                  "lote":"LOTE"
                                }
                                """.formatted(categoriaId, fornecedorId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(17)
    @DisplayName("ADMIN deve excluir produto")
    void adminDeveExcluirProduto() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        mockMvc.perform(delete("/com/api/produtos/" + produtoId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/com/api/produtos/" + produtoId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(18)
    @DisplayName("USER nao pode exportar dados protegidos")
    void userNaoPodeExportarDados() throws Exception {
        String userToken = obterToken("user", "user123");

        mockMvc.perform(get("/com/api/produtos/exportacao")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(19)
    @DisplayName("ADMIN deve exportar produtos em CSV autenticado")
    void adminDeveExportarCsvProtegido() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        mockMvc.perform(get("/com/api/produtos/exportacao")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Content-Disposition",
                        "attachment; filename=\"produtos.csv\""))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "id,nome,descricao,tipo,preco")));
    }

    @Test
    @Order(20)
    @DisplayName("Exportacao sem JWT deve ser rejeitada")
    void exportacaoSemJwtDeveSerRejeitada() throws Exception {
        mockMvc.perform(get("/com/api/produtos/exportacao"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(21)
    @DisplayName("Logout deve revogar o JWT")
    void logoutDeveRevogarJwt() throws Exception {
        String adminToken = obterToken("admin", "admin123");

        mockMvc.perform(post("/auth/logout")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/com/api/produtos")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(22)
    @DisplayName("Health check deve estar disponivel sem autenticacao")
    void healthCheckDeveEstarDisponivel() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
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
