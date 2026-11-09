package com.fluxi.service;

import com.fluxi.config.JwtService;
import com.fluxi.domain.entity.Usuario;
import com.fluxi.dto.LoginRequestDTO;
import com.fluxi.dto.LoginResponseDTO;
import com.fluxi.exception.RegraNegocioException;
import com.fluxi.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class AuthService {

    /** Senhas públicas (do usuário inicial e de exemplos). Quem entra com elas recebe um aviso para trocar. */
    private static final Set<String> SENHAS_PADRAO = Set.of("admin123", "123456");

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO autenticar(LoginRequestDTO dto) {
        if (dto == null || dto.email() == null || dto.email().isBlank()
                || dto.senha() == null || dto.senha().isEmpty()) {
            throw new RegraNegocioException("Informe e-mail e senha.");
        }

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(dto.email().trim())
                .orElseThrow(() -> new RegraNegocioException("Credenciais inválidas."));

        if (!passwordEncoder.matches(dto.senha(), usuario.getSenha())) {
            throw new RegraNegocioException("Credenciais inválidas.");
        }

        String token = jwtService.gerarToken(
                usuario.getEmail(),
                usuario.getEmpresa().getId(),
                usuario.getId(),
                usuario.getPerfil().name()
        );

        boolean senhaPadrao = SENHAS_PADRAO.contains(dto.senha());

        return new LoginResponseDTO(
                token,
                "Bearer",
                usuario.getId(),
                usuario.getEmpresa().getId(),
                usuario.getNome(),
                usuario.getPerfil().name(),
                senhaPadrao
        );
    }
}