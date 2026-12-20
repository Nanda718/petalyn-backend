package petalyn_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import petalyn_backend.dto.CategoriaRequestDTO;
import petalyn_backend.dto.CategoriaResponseDTO;
import petalyn_backend.dto.ProdutoRequestDTO;
import petalyn_backend.dto.ProdutoResponseDTO;
import petalyn_backend.exception.RecursoDuplicadoException;
import petalyn_backend.model.Categoria;
import petalyn_backend.model.Produto;
import petalyn_backend.repository.CategoriaRepository;
import petalyn_backend.repository.ProdutoRepository;

@ExtendWith(MockitoExtension.class)
class CatalogoServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private CatalogoService catalogoService;

    @Test
    void deveCriarCategoriaGerandoCodigoAutomaticamente() {
        CategoriaRequestDTO request = new CategoriaRequestDTO(null, "Dia das Mães", "Arranjos especiais");
        when(categoriaRepository.existsByCodigoIgnoreCase("DIA_DAS_MAES")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> {
            Categoria c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        CategoriaResponseDTO resposta = catalogoService.criarCategoria(request);

        assertEquals(10L, resposta.id());
        assertEquals("DIA_DAS_MAES", resposta.codigo());
        assertEquals("Dia das Mães", resposta.nome());
    }

    @Test
    void deveRejeitarCategoriaDuplicadaComConflito() {
        CategoriaRequestDTO request = new CategoriaRequestDTO("ROMANTICOS", "Românticos", null);
        when(categoriaRepository.existsByCodigoIgnoreCase("ROMANTICOS")).thenReturn(true);

        assertThrows(RecursoDuplicadoException.class, () -> catalogoService.criarCategoria(request));
    }

    @Test
    void deveCriarProdutoComCamposOpcionaisAusentesEPorCategoriaId() {
        Categoria categoria = new Categoria(2L, "ROMANTICOS", "Românticos", null);
        ProdutoRequestDTO request = new ProdutoRequestDTO(
                null,
                "Buquê Encanto",
                null,
                null,
                null,
                null,
                new BigDecimal("129.90"),
                null,
                null,
                null,
                null,
                null,
                2L,
                null,
                null
        );

        when(produtoRepository.existsBySlug("buque-encanto")).thenReturn(false);
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoria));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> {
            Produto p = inv.getArgument(0);
            p.setId(55L);
            return p;
        });

        ProdutoResponseDTO resposta = catalogoService.criarProduto(request);

        assertEquals(55L, resposta.id());
        assertEquals("buque-encanto", resposta.slug());
        assertNull(resposta.descricao());
        assertNull(resposta.urlImagem());
        assertEquals(0, resposta.estoqueDisponivel());
        assertEquals(1, resposta.ordemExibicao());
        assertEquals(true, resposta.disponivel());
        assertEquals(false, resposta.emDestaque());
        assertEquals(2L, resposta.categoriaId());
        assertEquals("ROMANTICOS", resposta.categoriaCodigo());
    }

    @Test
    void deveCriarProdutoAceitandoCategoriaPorCodigoPersonalizado() {
        Categoria categoria = new Categoria(8L, "DIA_DAS_MAES", "Dia das Mães", null);
        ProdutoRequestDTO request = new ProdutoRequestDTO(
                "cesta-aurora",
                "Cesta Aurora",
                "Com rosas e chocolates",
                "Rosas",
                "Rosa",
                "Dia das Mães",
                new BigDecimal("189.00"),
                5,
                2,
                "imagens\\cesta.jpg",
                true,
                true,
                null,
                "Dia das Mães",
                null
        );

        when(produtoRepository.existsBySlug("cesta-aurora")).thenReturn(false);
        when(categoriaRepository.findByCodigoIgnoreCase("DIA_DAS_MAES")).thenReturn(Optional.of(categoria));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> {
            Produto p = inv.getArgument(0);
            p.setId(56L);
            return p;
        });

        ProdutoResponseDTO resposta = catalogoService.criarProduto(request);

        assertEquals("imagens/cesta.jpg", resposta.urlImagem());
        assertEquals("DIA_DAS_MAES", resposta.categoriaCodigo());
    }

    @Test
    void deveImpedirExclusaoDeCategoriaComProdutosVinculados() {
        Categoria categoria = new Categoria(1L, "POPULARES", "Populares", null);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(produtoRepository.existsByCategoria_Id(1L)).thenReturn(true);

        assertThrows(RecursoDuplicadoException.class, () -> catalogoService.excluirCategoria(1L));
    }

    @Test
    void deveExcluirCategoriaSemProdutosVinculados() {
        Categoria categoria = new Categoria(9L, "SAZONAIS", "Sazonais", null);
        when(categoriaRepository.findById(9L)).thenReturn(Optional.of(categoria));
        when(produtoRepository.existsByCategoria_Id(9L)).thenReturn(false);

        catalogoService.excluirCategoria(9L);

        verify(categoriaRepository).delete(categoria);
    }

    @Test
    void deveListarProdutosPorCategoriaComDestaqueEIndisponiveis() {
        Categoria categoria = new Categoria(2L, "ROMANTICOS", "Românticos", null);
        Produto p1 = new Produto();
        p1.setId(1L);
        p1.setSlug("rosa-1");
        p1.setNome("Rosa 1");
        p1.setPreco(new BigDecimal("50.00"));
        p1.setEstoqueDisponivel(0);
        p1.setDisponivel(false);
        p1.setEmDestaque(true);
        p1.setCategoria(categoria);

        Produto p2 = new Produto();
        p2.setId(2L);
        p2.setSlug("rosa-2");
        p2.setNome("Rosa 2");
        p2.setPreco(new BigDecimal("60.00"));
        p2.setEstoqueDisponivel(3);
        p2.setDisponivel(true);
        p2.setEmDestaque(false);
        p2.setCategoria(categoria);

        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoria));
        when(produtoRepository.findByCategoria_CodigoIgnoreCaseOrderByOrdemExibicaoAscIdAsc("ROMANTICOS"))
                .thenReturn(List.of(p1, p2));

        List<ProdutoResponseDTO> resultado = catalogoService.listarProdutosPorCategoria("2", true, true);

        assertEquals(1, resultado.size());
        assertEquals("rosa-1", resultado.get(0).slug());
    }

    @Test
    void deveGerarSlugComSufixoRespeitandoLimiteDe140Caracteres() {
        Categoria categoria = new Categoria(1L, "POPULARES", "Populares", null);
        String nomeLongo = "a".repeat(150);
        String base140 = "a".repeat(140);
        String esperado = "a".repeat(138) + "-2";

        ProdutoRequestDTO request = new ProdutoRequestDTO(
                null, nomeLongo, null, null, null, null,
                new BigDecimal("70.00"), 1, 1, null, true, false,
                1L, null, null
        );

        when(produtoRepository.existsBySlug(base140)).thenReturn(true);
        when(produtoRepository.existsBySlug(esperado)).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProdutoResponseDTO resposta = catalogoService.criarProduto(request);

        assertEquals(140, resposta.slug().length());
        assertEquals(esperado, resposta.slug());
    }
}
