package com.fluxi.dto;

import com.fluxi.domain.enums.PerfilUsuario;

public record UsuarioRequestDTO(
        String nome,
        String email,
        String senha,
        PerfilUsuario perfil
) {}
