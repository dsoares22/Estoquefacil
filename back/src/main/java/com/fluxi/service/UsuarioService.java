package com.fluxi.service;

import com.fluxi.domain.entity.Empresa;
import com.fluxi.domain.entity.Usuario;
import com.fluxi.domain.enums.PerfilUsuario;
import com.fluxi.dto.UsuarioRequestDTO;
import com.fluxi.dto.UsuarioResponseDTO;
import com.fluxi.exception.RegraNegocioException;
import com.fluxi.exception.ResourceNotFoundException;
import com.fluxi.repository.EmpresaRepository;
import com.fluxi.repository.MovimentacaoRepository;
import com.fluxi.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class UsuarioService {

    private static final Pattern EMAIL_VALIDO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int SENHA_MINIMA = 6;

    private final UsuarioRepository usuarioRepository;
    private final EmpresaRepository empresaRepository;
    private final MovimentacaoRepository movimentacaoRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          EmpresaRepository empresaRepository,
                          MovimentacaoRepository movimentacaoRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.empresaRepository = empresaRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos(UUID empresaId) {
        return usuarioRepository.findAllByEmpresaIdOrderByNomeAsc(empresaId).stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional
    public UsuarioResponseDTO criar(UsuarioRequestDTO dto, UUID empresaId) {
        String nome = validarNome(dto);
        String email = validarEmail(dto);
        PerfilUsuario perfil = validarPerfil(dto);
        String senha = dto.senha();
        validarSenha(senha);

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new RegraNegocioException("Já existe um usuário com esse e-mail.");
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada."));

        Usuario usuario = Usuario.builder()
                .empresa(empresa)
                .nome(nome)
                .email(email)
                .senha(passwordEncoder.encode(senha))
                .perfil(perfil)
                .build();

        return converterParaDTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponseDTO atualizar(Long id, UsuarioRequestDTO dto, UUID empresaId) {
        Usuario usuario = usuarioRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));

        String nome = validarNome(dto);
        String email = validarEmail(dto);
        PerfilUsuario perfil = validarPerfil(dto);

        if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new RegraNegocioException("Já existe um usuário com esse e-mail.");
        }

        if (usuario.getPerfil() == PerfilUsuario.ADMIN && perfil != PerfilUsuario.ADMIN
                && usuarioRepository.countByEmpresaIdAndPerfil(empresaId, PerfilUsuario.ADMIN) <= 1) {
            throw new RegraNegocioException("A empresa precisa ter pelo menos um administrador.");
        }

        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setPerfil(perfil);

        if (dto.senha() != null && !dto.senha().isEmpty()) {
            validarSenha(dto.senha());
            usuario.setSenha(passwordEncoder.encode(dto.senha()));
        }

        return converterParaDTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public void excluir(Long id, UUID empresaId, Long usuarioLogadoId) {
        if (id.equals(usuarioLogadoId)) {
            throw new RegraNegocioException("Você não pode excluir o próprio usuário.");
        }

        Usuario usuario = usuarioRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));

        if (usuario.getPerfil() == PerfilUsuario.ADMIN
                && usuarioRepository.countByEmpresaIdAndPerfil(empresaId, PerfilUsuario.ADMIN) <= 1) {
            throw new RegraNegocioException("A empresa precisa ter pelo menos um administrador.");
        }

        if (movimentacaoRepository.existsByUsuarioIdAndEmpresaId(id, empresaId)) {
            throw new RegraNegocioException(
                    "Este usuário registrou movimentações e não pode ser excluído, para preservar o histórico.");
        }

        usuarioRepository.delete(usuario);
    }

    private String validarNome(UsuarioRequestDTO dto) {
        String nome = dto == null || dto.nome() == null ? "" : dto.nome().trim();
        if (nome.isEmpty()) {
            throw new RegraNegocioException("Informe o nome do usuário.");
        }
        if (nome.length() > 100) {
            throw new RegraNegocioException("O nome deve ter no máximo 100 caracteres.");
        }
        return nome;
    }

    private String validarEmail(UsuarioRequestDTO dto) {
        String email = dto.email() == null ? "" : dto.email().trim().toLowerCase(Locale.ROOT);
        if (!EMAIL_VALIDO.matcher(email).matches()) {
            throw new RegraNegocioException("Informe um e-mail válido.");
        }
        if (email.length() > 100) {
            throw new RegraNegocioException("O e-mail deve ter no máximo 100 caracteres.");
        }
        return email;
    }

    private PerfilUsuario validarPerfil(UsuarioRequestDTO dto) {
        if (dto.perfil() == null) {
            throw new RegraNegocioException("Informe o perfil do usuário (ADMIN ou OPERADOR).");
        }
        return dto.perfil();
    }

    private void validarSenha(String senha) {
        if (senha == null || senha.length() < SENHA_MINIMA) {
            throw new RegraNegocioException("A senha deve ter pelo menos " + SENHA_MINIMA + " caracteres.");
        }
        if (senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new RegraNegocioException("A senha deve ter no máximo 72 caracteres.");
        }
    }

    private UsuarioResponseDTO converterParaDTO(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil(),
                usuario.getDataCriacao()
        );
    }
}
