package com.api.controller;

import com.api.swagger.ProdutoControllerDocs;
import com.produto.domain.dto.ProdutoRequest;
import com.produto.domain.dto.ProdutoResponse;
import com.produto.service.ProdutoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/com/api/produtos")
public class ProdutoController implements ProdutoControllerDocs {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping("/exportacao")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportarCsv() {
        byte[] csv = produtoService.exportarCsv().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv;charset=UTF-8"));
        headers.set(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"produtos.csv\"");
        headers.setCacheControl("no-store");
        return ResponseEntity.ok()
                .headers(headers)
                .body(csv);
    }

    @Override
    public ResponseEntity<List<ProdutoResponse>> listarTodos() {
        return ResponseEntity.ok(produtoService.listarTodosOrdenadosPorNome());
    }

    @Override
    public ResponseEntity<ProdutoResponse> obterPorId(Long id) {
        return ResponseEntity.ok(produtoService.obterPorId(id));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProdutoResponse> incluir(ProdutoRequest request) {
        ProdutoResponse novo = produtoService.incluir(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(novo);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProdutoResponse> alterar(Long id, ProdutoRequest request) {
        return ResponseEntity.ok(produtoService.alterar(id, request));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(Long id) {
        produtoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}