package com.fluxi.controller;

import com.fluxi.config.UsuarioAutenticado;
import com.fluxi.dto.ProdutoDTO;
import com.fluxi.service.ProdutoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping
    public ResponseEntity<List<ProdutoDTO>> listar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(produtoService.listarTodos(usuario.tenantId()));
    }

    @PostMapping
    public ResponseEntity<ProdutoDTO> criar(@RequestBody ProdutoDTO dto,
                                            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(produtoService.criar(dto, usuario.tenantId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoDTO> atualizar(@PathVariable Long id,
                                                @RequestBody ProdutoDTO dto,
                                                @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(produtoService.atualizar(id, dto, usuario.tenantId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id,
                                        @AuthenticationPrincipal UsuarioAutenticado usuario) {
        produtoService.excluir(id, usuario.tenantId());
        return ResponseEntity.noContent().build();
    }
}
