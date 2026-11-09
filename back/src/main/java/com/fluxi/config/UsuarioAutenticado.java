package com.fluxi.config;

import java.util.UUID;

public record UsuarioAutenticado(
        String email,
        UUID tenantId,
        Long usuarioId,
        String perfil
) {
    public boolean isAdmin() {
        return "ADMIN".equals(perfil);
    }
}
