package petalyn_backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import petalyn_backend.dto.CategoriaRequestDTO;
import petalyn_backend.dto.CategoriaResponseDTO;
import petalyn_backend.dto.ProdutoRequestDTO;
import petalyn_backend.dto.ProdutoResponseDTO;
import petalyn_backend.exception.RecursoDuplicadoException;
import petalyn_backend.service.CatalogoService;

@WebMvcTest(CatalogoController.class)
class CatalogoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CatalogoService catalogoService;

    @Test
    void deveCadastrarCategoriaViaPost() throws Exception {
        CategoriaResponseDTO resposta = new CategoriaResponseDTO(1L, "DIA_DAS_MAES", "Dia das Mães", "Especial");
        when(catalogoService.criarCategoria(any(CategoriaRequestDTO.class))).thenReturn(resposta);

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Dia das Mães",
                                  "descricao": "Especial"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.codigo").value("DIA_DAS_MAES"));
    }

    @Test
    void deveRetornar400QuandoNomeDaCategoriaForInvalido() throws Exception {
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists());
    }

    @Test
    void deveCadastrarProdutoComPayloadMinimo() throws Exception {
        ProdutoResponseDTO resposta = new ProdutoResponseDTO(
                10L,
                "buque-sol",
                "Buquê Sol",
                null,
                null,
                null,
                null,
                new BigDecimal("99.90"),
                0,
                true,
                false,
                1,
                null,
                1L,
                "POPULARES",
                "Populares"
        );
        when(catalogoService.criarProduto(any(ProdutoRequestDTO.class))).thenReturn(resposta);

        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Buquê Sol",
                                  "preco": 99.90,
                                  "categoriaId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.slug").value("buque-sol"))
                .andExpect(jsonPath("$.categoriaCodigo").value("POPULARES"));
    }

    @Test
    void deveRetornar409QuandoSlugDuplicado() throws Exception {
        when(catalogoService.criarProduto(any(ProdutoRequestDTO.class)))
                .thenThrow(new RecursoDuplicadoException("Já existe um produto cadastrado com o slug: buque-sol"));

        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "slug": "buque-sol",
                                  "nome": "Buquê Sol",
                                  "preco": 99.90,
                                  "categoriaCodigo": "POPULARES"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deveAtualizarEExcluirProdutoECategoria() throws Exception {
        ProdutoResponseDTO produtoAtualizado = new ProdutoResponseDTO(
                10L, "buque-sol", "Buquê Sol", null, null, null, null,
                new BigDecimal("110.00"), 3, true, false, 1, null,
                1L, "POPULARES", "Populares"
        );
        when(catalogoService.atualizarProduto(eq(10L), any(ProdutoRequestDTO.class))).thenReturn(produtoAtualizado);
        when(catalogoService.listarCategorias()).thenReturn(List.of());
        doNothing().when(catalogoService).excluirProduto(10L);
        doNothing().when(catalogoService).excluirCategoria(1L);

        mockMvc.perform(put("/api/produtos/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Buquê Sol",
                                  "preco": 110.00,
                                  "categoriaId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preco").value(110.00));

        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/produtos/10"))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/categorias/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornar400QuandoIdNaRotaForInvalido() throws Exception {
        mockMvc.perform(delete("/api/produtos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
