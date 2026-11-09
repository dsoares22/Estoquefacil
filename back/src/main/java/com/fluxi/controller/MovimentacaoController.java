package com.fluxi.controller;

import com.fluxi.config.UsuarioAutenticado;
import com.fluxi.dto.MovimentacaoRequestDTO;
import com.fluxi.dto.MovimentacaoResponseDTO;
import com.fluxi.service.MovimentacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/movimentacoes")
public class MovimentacaoController {

    private final MovimentacaoService movimentacaoService;

    public MovimentacaoController(MovimentacaoService movimentacaoService) {
        this.movimentacaoService = movimentacaoService;
    }

    @PostMapping
    public ResponseEntity<MovimentacaoResponseDTO> registrar(
            @RequestBody MovimentacaoRequestDTO dto,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {

        MovimentacaoResponseDTO resposta = movimentacaoService.registrarMovimentacao(
                dto, usuario.tenantId(), usuario.usuarioId());
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping
    public ResponseEntity<List<MovimentacaoResponseDTO>> historico(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(movimentacaoService.listarHistorico(usuario.tenantId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id,
                                        @AuthenticationPrincipal UsuarioAutenticado usuario) {
        movimentacaoService.excluir(id, usuario.tenantId());
        return ResponseEntity.noContent().build();
    }
}
