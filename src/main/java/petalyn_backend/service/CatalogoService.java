package petalyn_backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import petalyn_backend.dto.ProdutoResponseDTO;
import petalyn_backend.exception.RecursoNaoEncontradoException;
import petalyn_backend.model.Categoria;
import petalyn_backend.model.CategoriaLoja;
import petalyn_backend.model.Produto;
import petalyn_backend.repository.CategoriaRepository;
import petalyn_backend.repository.ProdutoRepository;

@Service
@Transactional(readOnly = true)
public class CatalogoService {

    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;

    public CatalogoService(CategoriaRepository categoriaRepository, ProdutoRepository produtoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.produtoRepository = produtoRepository;
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    public List<ProdutoResponseDTO> listarProdutosDisponiveis() {
        return produtoRepository.findByDisponivelTrueOrderByOrdemExibicaoAscIdAsc()
                .stream()
                .map(ProdutoResponseDTO::fromEntity)
                .toList();
    }

    public List<ProdutoResponseDTO> listarProdutosPorCategoria(CategoriaLoja codigo) {
        if (!categoriaRepository.existsByCodigo(codigo)) {
            throw new RecursoNaoEncontradoException("Categoria não encontrada: " + codigo);
        }
        return produtoRepository.findByCategoria_CodigoAndDisponivelTrueOrderByOrdemExibicaoAscIdAsc(codigo)
                .stream()
                .map(ProdutoResponseDTO::fromEntity)
                .toList();
    }

    public List<ProdutoResponseDTO> listarProdutosEmDestaque() {
        return produtoRepository.findByEmDestaqueTrueAndDisponivelTrueOrderByOrdemExibicaoAscIdAsc()
                .stream()
                .map(ProdutoResponseDTO::fromEntity)
                .toList();
    }

    public ProdutoResponseDTO buscarProdutoPorSlug(String slug) {
        Produto produto = produtoRepository.findBySlug(slug)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado para o slug: " + slug));
        return ProdutoResponseDTO.fromEntity(produto);
    }
}