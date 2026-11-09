package com.fluxi.dto;

import com.fluxi.domain.enums.PerfilUsuario;
import java.time.LocalDateTime;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        PerfilUsuario perfil,
        LocalDateTime dataCriacao
) {}
