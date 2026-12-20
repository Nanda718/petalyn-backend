package petalyn_backend.service;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import petalyn_backend.dto.CategoriaRequestDTO;
import petalyn_backend.dto.CategoriaResponseDTO;
import petalyn_backend.dto.ProdutoRequestDTO;
import petalyn_backend.dto.ProdutoResponseDTO;
import petalyn_backend.exception.RecursoDuplicadoException;
import petalyn_backend.exception.RecursoNaoEncontradoException;
import petalyn_backend.model.Categoria;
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

    public List<CategoriaResponseDTO> listarCategorias() {
        return categoriaRepository.findAll()
                .stream()
                .map(CategoriaResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public CategoriaResponseDTO criarCategoria(CategoriaRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Dados da categoria são obrigatórios.");
        }

        String nome = normalizarObrigatorio(request.nome(), "O nome da categoria é obrigatório.");
        String codigo = resolverCodigoCategoria(request.codigo(), nome);

        if (categoriaRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new RecursoDuplicadoException("Já existe uma categoria cadastrada com o código: " + codigo);
        }

        Categoria categoria = new Categoria();
        categoria.setCodigo(codigo);
        categoria.setNome(nome);
        categoria.setDescricao(normalizarOpcional(request.descricao()));

        Categoria salva = categoriaRepository.save(categoria);
        return CategoriaResponseDTO.fromEntity(salva);
    }

    @Transactional
    public CategoriaResponseDTO atualizarCategoria(Long id, CategoriaRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Dados da categoria são obrigatórios.");
        }

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada com ID: " + id));

        String nome = normalizarObrigatorio(request.nome(), "O nome da categoria é obrigatório.");
        String codigo = normalizarOpcional(request.codigo()) != null
                ? normalizarCodigoCategoria(request.codigo())
                : categoria.getCodigo();

        if (!codigo.equalsIgnoreCase(categoria.getCodigo()) && categoriaRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new RecursoDuplicadoException("Já existe uma categoria cadastrada com o código: " + codigo);
        }

        categoria.setCodigo(codigo);
        categoria.setNome(nome);
        categoria.setDescricao(normalizarOpcional(request.descricao()));

        Categoria salva = categoriaRepository.save(categoria);
        return CategoriaResponseDTO.fromEntity(salva);
    }

    @Transactional
    public void excluirCategoria(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada com ID: " + id));

        if (produtoRepository.existsByCategoria_Id(id)) {
            throw new RecursoDuplicadoException(
                    "Não é possível excluir a categoria pois existem produtos vinculados a ela."
            );
        }

        categoriaRepository.delete(categoria);
    }

    public List<ProdutoResponseDTO> listarProdutos(boolean incluirIndisponiveis) {
        List<Produto> produtos = incluirIndisponiveis
                ? produtoRepository.findAllByOrderByOrdemExibicaoAscIdAsc()
                : produtoRepository.findByDisponivelTrueOrderByOrdemExibicaoAscIdAsc();
        return produtos.stream()
                .map(ProdutoResponseDTO::fromEntity)
                .toList();
    }

    public List<ProdutoResponseDTO> listarProdutosDisponiveis() {
        return listarProdutos(false);
    }

    public List<ProdutoResponseDTO> listarProdutosPorCategoria(String codigo) {
        return listarProdutosPorCategoria(codigo, false, false);
    }

    public List<ProdutoResponseDTO> listarProdutosPorCategoria(String codigo, boolean incluirIndisponiveis) {
        return listarProdutosPorCategoria(codigo, incluirIndisponiveis, false);
    }

    public List<ProdutoResponseDTO> listarProdutosPorCategoria(
            String codigoOuNome,
            boolean incluirIndisponiveis,
            boolean apenasDestaque
    ) {
        Categoria categoria = buscarCategoriaPorIdentificador(
                codigoOuNome,
                "Categoria não encontrada: " + codigoOuNome
        );
        List<Produto> produtos = incluirIndisponiveis
                ? produtoRepository.findByCategoria_CodigoIgnoreCaseOrderByOrdemExibicaoAscIdAsc(categoria.getCodigo())
                : produtoRepository.findByCategoria_CodigoIgnoreCaseAndDisponivelTrueOrderByOrdemExibicaoAscIdAsc(
                        categoria.getCodigo()
                );
        return produtos.stream()
                .filter(p -> !apenasDestaque || Boolean.TRUE.equals(p.getEmDestaque()))
                .map(ProdutoResponseDTO::fromEntity)
                .toList();
    }

    public List<ProdutoResponseDTO> listarProdutosEmDestaque() {
        return listarProdutosEmDestaque(false);
    }

    public List<ProdutoResponseDTO> listarProdutosEmDestaque(boolean incluirIndisponiveis) {
        List<Produto> produtos = incluirIndisponiveis
                ? produtoRepository.findByEmDestaqueTrueOrderByOrdemExibicaoAscIdAsc()
                : produtoRepository.findByEmDestaqueTrueAndDisponivelTrueOrderByOrdemExibicaoAscIdAsc();
        return produtos.stream()
                .map(ProdutoResponseDTO::fromEntity)
                .toList();
    }

    public ProdutoResponseDTO buscarProdutoPorSlug(String slugOuId) {
        Produto produto = produtoRepository.findBySlug(slugOuId)
                .or(() -> tentarBuscarPorIdNumerico(slugOuId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado: " + slugOuId));
        return ProdutoResponseDTO.fromEntity(produto);
    }

    @Transactional
    public ProdutoResponseDTO criarProduto(ProdutoRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Dados do produto são obrigatórios.");
        }

        String nome = normalizarObrigatorio(request.nome(), "O nome do produto é obrigatório.");
        String slug = resolverSlugCriacao(request.slug(), nome);

        Produto produto = new Produto();
        aplicarDadosProduto(produto, request, nome, slug, true);

        Produto salvo = produtoRepository.save(produto);
        return ProdutoResponseDTO.fromEntity(salvo);
    }

    @Transactional
    public ProdutoResponseDTO atualizarProduto(Long id, ProdutoRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Dados do produto são obrigatórios.");
        }

        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado com ID: " + id));

        String nome = normalizarObrigatorio(request.nome(), "O nome do produto é obrigatório.");
        String slug = resolverSlugAtualizacao(request.slug(), produto.getSlug(), id);

        aplicarDadosProduto(produto, request, nome, slug, false);

        Produto salvo = produtoRepository.save(produto);
        return ProdutoResponseDTO.fromEntity(salvo);
    }

    @Transactional
    public void excluirProduto(Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado com ID: " + id));
        produtoRepository.delete(produto);
    }

    private void aplicarDadosProduto(
            Produto produto,
            ProdutoRequestDTO request,
            String nome,
            String slug,
            boolean criacao
    ) {
        BigDecimal preco = request.preco();
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O preço deve ser maior que zero.");
        }

        Integer estoqueReq = request.estoqueDisponivel();
        int estoque = estoqueReq != null
                ? estoqueReq
                : (criacao ? 0 : produto.getEstoqueDisponivel());
        if (estoque < 0) {
            throw new IllegalArgumentException("O estoque disponível não pode ser negativo.");
        }

        Integer ordem = request.ordemExibicao() != null
                ? request.ordemExibicao()
                : (criacao ? 1 : produto.getOrdemExibicao());
        Boolean disponivel = request.disponivel() != null
                ? request.disponivel()
                : (criacao ? Boolean.TRUE : produto.getDisponivel());
        Boolean destaque = request.emDestaque() != null
                ? request.emDestaque()
                : (criacao ? Boolean.FALSE : produto.getEmDestaque());

        Categoria categoria = resolverCategoria(request);

        produto.setSlug(slug);
        produto.setNome(nome);
        produto.setDescricao(normalizarOpcional(request.descricao()));
        produto.setTipoFlor(normalizarOpcional(request.tipoFlor()));
        produto.setCor(normalizarOpcional(request.cor()));
        produto.setOcasiao(normalizarOpcional(request.ocasiao()));
        produto.setPreco(preco);
        produto.setEstoqueDisponivel(estoque);
        produto.setOrdemExibicao(ordem);
        produto.setUrlImagem(normalizarCaminhoImagem(request.urlImagem()));
        produto.setDisponivel(disponivel);
        produto.setEmDestaque(destaque);
        produto.setCategoria(categoria);
    }

    private Categoria resolverCategoria(ProdutoRequestDTO request) {
        if (request.categoriaId() != null) {
            return categoriaRepository.findById(request.categoriaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Categoria não encontrada com ID: " + request.categoriaId()
                    ));
        }

        String valorBruto = normalizarOpcional(request.categoriaCodigo());
        if (valorBruto == null) {
            valorBruto = normalizarOpcional(request.categoria());
        }
        if (valorBruto == null) {
            throw new IllegalArgumentException("A categoria do produto é obrigatória.");
        }

        return buscarCategoriaPorIdentificador(
                valorBruto,
                "Categoria não encontrada no banco: " + valorBruto
        );
    }

    private Categoria buscarCategoriaPorIdentificador(String identificador, String mensagemNaoEncontrada) {
        String textoLimpo = normalizarObrigatorio(identificador, "A categoria do produto é obrigatória.");
        if (textoLimpo.matches("\\d+")) {
            Long idNumerico = Long.parseLong(textoLimpo);
            return categoriaRepository.findById(idNumerico)
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Categoria não encontrada com ID: " + idNumerico
                    ));
        }

        String codigoNormalizado = normalizarCodigoCategoria(textoLimpo);
        return categoriaRepository.findByCodigoIgnoreCase(codigoNormalizado)
                .or(() -> categoriaRepository.findByNomeIgnoreCase(textoLimpo))
                .orElseThrow(() -> new RecursoNaoEncontradoException(mensagemNaoEncontrada));
    }

    private String resolverSlugCriacao(String slugInformado, String nome) {
        String limpo = normalizarOpcional(slugInformado);
        if (limpo != null) {
            String slug = gerarSlug(limpo);
            if (produtoRepository.existsBySlug(slug)) {
                throw new RecursoDuplicadoException("Já existe um produto cadastrado com o slug: " + slug);
            }
            return slug;
        }

        String base = gerarSlug(nome);
        String candidato = base;
        int sufixo = 2;
        while (produtoRepository.existsBySlug(candidato)) {
            String sufixoTexto = "-" + sufixo;
            int limiteBase = Math.max(1, 140 - sufixoTexto.length());
            String baseTruncada = base.length() > limiteBase ? base.substring(0, limiteBase) : base;
            candidato = baseTruncada + sufixoTexto;
            sufixo++;
        }
        return candidato;
    }

    private String resolverSlugAtualizacao(String slugInformado, String slugAtual, Long id) {
        String limpo = normalizarOpcional(slugInformado);
        if (limpo == null) {
            return slugAtual;
        }
        String slug = gerarSlug(limpo);
        if (produtoRepository.existsBySlugAndIdNot(slug, id)) {
            throw new RecursoDuplicadoException("Já existe um produto cadastrado com o slug: " + slug);
        }
        return slug;
    }

    private String resolverCodigoCategoria(String codigoInformado, String nome) {
        String fonte = normalizarOpcional(codigoInformado) != null ? codigoInformado : nome;
        return normalizarCodigoCategoria(fonte);
    }

    private String gerarSlug(String texto) {
        String semAcento = removerAcentos(texto).toLowerCase(Locale.ROOT);
        String slug = semAcento.replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        if (slug.isEmpty()) {
            throw new IllegalArgumentException("Não foi possível gerar um slug válido para o produto.");
        }
        return slug.length() > 140 ? slug.substring(0, 140) : slug;
    }

    private String normalizarCodigoCategoria(String texto) {
        String limpo = normalizarOpcional(texto);
        if (limpo == null) {
            throw new IllegalArgumentException("O código da categoria é obrigatório.");
        }
        String semAcento = removerAcentos(limpo).toUpperCase(Locale.ROOT);
        String codigo = semAcento.replaceAll("[^A-Z0-9]+", "_").replaceAll("^_+|_+$", "");
        if (codigo.isEmpty()) {
            throw new IllegalArgumentException("Código da categoria inválido: " + texto);
        }
        return codigo.length() > 60 ? codigo.substring(0, 60) : codigo;
    }

    private String removerAcentos(String valor) {
        return Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
    }

    private Optional<Produto> tentarBuscarPorIdNumerico(String valor) {
        if (valor != null && valor.matches("\\d+")) {
            return produtoRepository.findById(Long.parseLong(valor));
        }
        return Optional.empty();
    }

    private String normalizarObrigatorio(String valor, String mensagemErro) {
        String limpo = normalizarOpcional(valor);
        if (limpo == null) {
            throw new IllegalArgumentException(mensagemErro);
        }
        return limpo;
    }

    private String normalizarOpcional(String valor) {
        if (valor == null) {
            return null;
        }
        String limpo = valor.trim();
        return limpo.isEmpty() ? null : limpo;
    }

    private String normalizarCaminhoImagem(String caminho) {
        String limpo = normalizarOpcional(caminho);
        return limpo == null ? null : limpo.replace('\\', '/');
    }
}
