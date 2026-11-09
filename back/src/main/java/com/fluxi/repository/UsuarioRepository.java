package com.fluxi.repository;

import com.fluxi.domain.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findByEmailIgnoreCase(String email);
    Optional<Usuario> findByIdAndEmpresaId(Long id, UUID empresaId);
    List<Usuario> findAllByEmpresaIdOrderByNomeAsc(UUID empresaId);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    long countByEmpresaIdAndPerfil(UUID empresaId, com.fluxi.domain.enums.PerfilUsuario perfil);
}
