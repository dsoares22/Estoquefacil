package com.fluxi.repository;

import com.fluxi.domain.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findAllByEmpresaId(UUID empresaId);
    Optional<Categoria> findByIdAndEmpresaId(Long id, UUID empresaId);
    List<Categoria> findAllByEmpresaIdOrderByNomeAsc(UUID empresaId);
    boolean existsByEmpresaIdAndNomeIgnoreCase(UUID empresaId, String nome);
    boolean existsByEmpresaIdAndNomeIgnoreCaseAndIdNot(UUID empresaId, String nome, Long id);
}