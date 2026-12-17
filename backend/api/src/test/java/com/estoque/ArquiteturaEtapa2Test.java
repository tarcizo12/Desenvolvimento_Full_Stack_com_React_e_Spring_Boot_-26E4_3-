package com.estoque;

import com.produto.client.MovimentacaoClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.Order;
import org.springframework.cloud.openfeign.FeignClient;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Arquitetura - unidade")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ArquiteturaEtapa2Test {
    @Test
    @Order(1)
    void projetoDeveUsarOpenFeignParaComunicacaoExterna() {
        assertTrue(MovimentacaoClient.class.isAnnotationPresent(FeignClient.class));
    }
}
