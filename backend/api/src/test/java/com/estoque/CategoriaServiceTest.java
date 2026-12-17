package com.estoque;

import com.categoria.domain.entity.CategoriaEntity;
import com.categoria.repository.CategoriaRepository;
import com.categoria.service.CategoriaService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("CategoriaService - unidade")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CategoriaServiceTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(CategoriaServiceTest.class);

    @Test
    @Order(1)
    @DisplayName("Deve localizar categoria pelo ID")
    void deveLocalizarCategoria() {
        LOGGER.info("[TESTE] Validando consulta de categoria");
        CategoriaRepository repository = mock(CategoriaRepository.class);
        CategoriaEntity categoria = new CategoriaEntity("Perifericos", "Teste");
        when(repository.findById(1L)).thenReturn(Optional.of(categoria));

        CategoriaEntity resultado = new CategoriaService(repository).getCategoriaById(1L);

        assertEquals("Perifericos", resultado.getNome());
    }

    @Test
    @Order(2)
    @DisplayName("Deve informar quando categoria nao existe")
    void deveInformarCategoriaInexistente() {
        LOGGER.info("[TESTE] Validando excecao de categoria inexistente");
        CategoriaRepository repository = mock(CategoriaRepository.class);
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> new CategoriaService(repository).getCategoriaById(99L));
    }
}
