package com.fluxi.service;

import com.fluxi.domain.entity.Categoria;
import com.fluxi.domain.entity.Empresa;
import com.fluxi.dto.CategoriaDTO;
import com.fluxi.exception.RegraNegocioException;
import com.fluxi.exception.ResourceNotFoundException;
import com.fluxi.repository.CategoriaRepository;
import com.fluxi.repository.EmpresaRepository;
import com.fluxi.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final EmpresaRepository empresaRepository;
    private final ProdutoRepository produtoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository,
                            EmpresaRepository empresaRepository,
                            ProdutoRepository produtoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.empresaRepository = empresaRepository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaDTO> listarTodas(UUID empresaId) {
        return categoriaRepository.findAllByEmpresaIdOrderByNomeAsc(empresaId).stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional
    public CategoriaDTO criar(CategoriaDTO dto, UUID empresaId) {
        String nome = validarNome(dto);
        if (categoriaRepository.existsByEmpresaIdAndNomeIgnoreCase(empresaId, nome)) {
            throw new RegraNegocioException("Já existe uma categoria com esse nome.");
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada."));

        Categoria categoria = Categoria.builder()
                .empresa(empresa)
                .nome(nome)
                .build();

        return converterParaDTO(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaDTO atualizar(Long id, CategoriaDTO dto, UUID empresaId) {
        Categoria categoria = categoriaRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada."));

        String nome = validarNome(dto);
        if (categoriaRepository.existsByEmpresaIdAndNomeIgnoreCaseAndIdNot(empresaId, nome, id)) {
            throw new RegraNegocioException("Já existe uma categoria com esse nome.");
        }

        categoria.setNome(nome);
        return converterParaDTO(categoriaRepository.save(categoria));
    }

    @Transactional
    public void excluir(Long id, UUID empresaId) {
        Categoria categoria = categoriaRepository.findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada."));

        if (produtoRepository.existsByCategoriaIdAndEmpresaId(id, empresaId)) {
            throw new RegraNegocioException(
                    "Existem produtos nesta categoria. Altere a categoria desses produtos antes de excluí-la.");
        }

        categoriaRepository.delete(categoria);
    }

    private String validarNome(CategoriaDTO dto) {
        String nome = dto == null || dto.nome() == null ? "" : dto.nome().trim();
        if (nome.isEmpty()) {
            throw new RegraNegocioException("Informe o nome da categoria.");
        }
        if (nome.length() > 50) {
            throw new RegraNegocioException("O nome da categoria deve ter no máximo 50 caracteres.");
        }
        return nome;
    }

    private CategoriaDTO converterParaDTO(Categoria categoria) {
        return new CategoriaDTO(categoria.getId(), categoria.getNome());
    }
}
