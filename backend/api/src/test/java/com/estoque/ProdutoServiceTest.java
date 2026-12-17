package com.estoque;

import com.api.exception.RegistroNaoLocalizadoException;
import com.categoria.domain.entity.CategoriaEntity;
import com.categoria.service.CategoriaService;
import com.fornecedor.domain.entity.FornecedorEntity;
import com.fornecedor.service.FornecedorService;
import com.produto.domain.dto.ProdutoRequest;
import com.produto.domain.dto.ProdutoResponse;
import com.produto.domain.entity.ProdutoNaoPerecivel;
import com.produto.repository.ProdutoRepository;
import com.produto.service.ProdutoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("ProdutoService - unidade")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProdutoServiceTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProdutoServiceTest.class);
    private ProdutoRepository repository;
    private CategoriaService categoriaService;
    private FornecedorService fornecedorService;
    private ProdutoService service;

    @BeforeEach
    void preparar() {
        LOGGER.info("[TESTE] Preparando mocks do ProdutoService");
        repository = mock(ProdutoRepository.class);
        categoriaService = mock(CategoriaService.class);
        fornecedorService = mock(FornecedorService.class);
        service = new ProdutoService(repository, categoriaService, fornecedorService);
    }

    @Test
    @Order(1)
    @DisplayName("Deve rejeitar produto nao perecivel sem garantia")
    void deveRejeitarSemGarantia() {
        ProdutoRequest request = new ProdutoRequest();
        request.setPerecivel(false);
        request.setGarantiaMeses(null);

        assertThrows(IllegalArgumentException.class, () -> service.incluir(request));
    }

    @Test
    @Order(2)
    @DisplayName("Deve informar produto inexistente")
    void deveInformarProdutoInexistente() {
        when(repository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(RegistroNaoLocalizadoException.class,
                () -> service.obterPorId(10L));
    }

    @Test
    @Order(3)
    @DisplayName("Deve incluir produto nao perecivel")
    void deveIncluirProdutoNaoPerecivel() {
        CategoriaEntity categoria = new CategoriaEntity("Eletronicos", null);
        FornecedorEntity fornecedor = new FornecedorEntity("Fornecedor", "11.111.111/0001-11");

        ProdutoRequest request = new ProdutoRequest();
        request.setNome("Notebook");
        request.setPreco(2500.0);
        request.setQuantidadeEstoque(5);
        request.setIdCategoria(1L);
        request.setIdFornecedor(2L);
        request.setPerecivel(false);
        request.setGarantiaMeses(12);

        when(categoriaService.getCategoriaById(1L)).thenReturn(categoria);
        when(fornecedorService.getFornecedorById(2L)).thenReturn(fornecedor);
        when(repository.save(any())).thenAnswer(invocation -> {
            ProdutoNaoPerecivel produto = invocation.getArgument(0);
            produto.setId(1L);
            return produto;
        });

        ProdutoResponse response = service.incluir(request);

        assertEquals("Notebook", response.getNome());
        verify(repository).save(any(ProdutoNaoPerecivel.class));
    }

    @Test
    @Order(4)
    @DisplayName("Deve exportar produtos em CSV com cabecalho seguro")
    void deveExportarProdutosEmCsv() {
        CategoriaEntity categoria = new CategoriaEntity("Eletronicos", null);
        FornecedorEntity fornecedor = new FornecedorEntity("Fornecedor", "11.111.111/0001-11");
        ProdutoNaoPerecivel produto = new ProdutoNaoPerecivel(
                "Notebook",
                "Computador, portátil",
                2500.0,
                5,
                categoria,
                fornecedor,
                12
        );
        produto.setId(1L);
        when(repository.findAllByOrderByNomeAsc()).thenReturn(List.of(produto));

        String csv = service.exportarCsv();

        assertTrue(csv.startsWith(
                "id,nome,descricao,tipo,preco,quantidade_estoque,categoria,fornecedor"));
        assertTrue(csv.contains("\"Notebook\""));
        assertTrue(csv.contains("\"Computador, portátil\""));
        assertTrue(csv.contains("\"12\""));
    }
}
