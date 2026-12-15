package petalyn_backend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import petalyn_backend.dto.ProdutoRequestDTO;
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

    @Transactional
    public ProdutoResponseDTO criarProduto(ProdutoRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Dados do produto são obrigatórios.");
        }

        String slug = normalizarTexto(request.slug());
        String nome = normalizarTexto(request.nome());
        String descricao = normalizarTexto(request.descricao());
        String categoriaCodigo = normalizarTexto(request.categoriaCodigo());

        if (slug.isEmpty()) {
            throw new IllegalArgumentException("O slug do produto é obrigatório.");
        }
        if (nome.isEmpty()) {
            throw new IllegalArgumentException("O nome do produto é obrigatório.");
        }
        if (descricao.isEmpty()) {
            throw new IllegalArgumentException("A descrição do produto é obrigatória.");
        }
        if (categoriaCodigo.isEmpty()) {
            throw new IllegalArgumentException("A categoria do produto é obrigatória.");
        }

        if (produtoRepository.existsBySlug(slug)) {
            throw new IllegalArgumentException("Já existe um produto cadastrado com o slug: " + slug);
        }

        BigDecimal preco = request.preco();
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O preço deve ser maior que zero.");
        }

        int estoque = request.estoqueDisponivel() != null ? request.estoqueDisponivel() : 0;
        if (estoque < 0) {
            throw new IllegalArgumentException("O estoque disponível não pode ser negativo.");
        }

        int ordem = request.ordemExibicao() != null ? request.ordemExibicao() : 1;
        boolean disponivel = request.disponivel() != null ? request.disponivel() : Boolean.TRUE;
        boolean destaque = request.emDestaque() != null ? request.emDestaque() : Boolean.FALSE;
        String urlImagem = normalizarCaminhoImagem(request.urlImagem());

        CategoriaLoja codigoEnum;
        try {
            codigoEnum = CategoriaLoja.valueOf(categoriaCodigo.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Categoria inválida: " + categoriaCodigo);
        }

        Categoria categoria = categoriaRepository.findByCodigo(codigoEnum)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada no banco: " + codigoEnum.name()));

        Produto produto = new Produto();
        produto.setSlug(slug);
        produto.setNome(nome);
        produto.setDescricao(descricao);
        produto.setTipoFlor(normalizarOpcional(request.tipoFlor()));
        produto.setCor(normalizarOpcional(request.cor()));
        produto.setOcasiao(normalizarOpcional(request.ocasiao()));
        produto.setPreco(preco);
        produto.setEstoqueDisponivel(estoque);
        produto.setOrdemExibicao(ordem);
        produto.setUrlImagem(urlImagem);
        produto.setDisponivel(disponivel);
        produto.setEmDestaque(destaque);
        produto.setCategoria(categoria);

        Produto salvo = produtoRepository.save(produto);
        return ProdutoResponseDTO.fromEntity(salvo);
    }

    private String normalizarTexto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String normalizarOpcional(String valor) {
        if (valor == null) return null;
        String limpo = valor.trim();
        return limpo.isEmpty() ? null : limpo;
    }

    private String normalizarCaminhoImagem(String caminho) {
        String limpo = normalizarTexto(caminho).replace('\\', '/');
        if (limpo.isEmpty()) {
            throw new IllegalArgumentException("O caminho da imagem é obrigatório.");
        }
        return limpo;
    }
}