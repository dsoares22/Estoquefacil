package com.fluxi.controller;

import com.fluxi.config.UsuarioAutenticado;
import com.fluxi.dto.CategoriaDTO;
import com.fluxi.service.CategoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public ResponseEntity<List<CategoriaDTO>> listar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(categoriaService.listarTodas(usuario.tenantId()));
    }

    @PostMapping
    public ResponseEntity<CategoriaDTO> criar(@RequestBody CategoriaDTO dto,
                                              @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.criar(dto, usuario.tenantId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaDTO> atualizar(@PathVariable Long id,
                                                  @RequestBody CategoriaDTO dto,
                                                  @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(categoriaService.atualizar(id, dto, usuario.tenantId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id,
                                        @AuthenticationPrincipal UsuarioAutenticado usuario) {
        categoriaService.excluir(id, usuario.tenantId());
        return ResponseEntity.noContent().build();
    }
}
