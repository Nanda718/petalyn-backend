package petalyn_backend.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import petalyn_backend.dto.CategoriaRequestDTO;
import petalyn_backend.dto.CategoriaResponseDTO;
import petalyn_backend.dto.ProdutoRequestDTO;
import petalyn_backend.dto.ProdutoResponseDTO;
import petalyn_backend.service.CatalogoService;

@RestController
@RequestMapping("/api")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/categorias")
    public ResponseEntity<List<CategoriaResponseDTO>> listarCategorias() {
        return ResponseEntity.ok(catalogoService.listarCategorias());
    }

    @PostMapping("/categorias")
    public ResponseEntity<CategoriaResponseDTO> criarCategoria(@Valid @RequestBody CategoriaRequestDTO request) {
        CategoriaResponseDTO criada = catalogoService.criarCategoria(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @PutMapping("/categorias/{id}")
    public ResponseEntity<CategoriaResponseDTO> atualizarCategoria(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaRequestDTO request
    ) {
        return ResponseEntity.ok(catalogoService.atualizarCategoria(id, request));
    }

    @DeleteMapping("/categorias/{id}")
    public ResponseEntity<Void> excluirCategoria(@PathVariable Long id) {
        catalogoService.excluirCategoria(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/produtos")
    public ResponseEntity<List<ProdutoResponseDTO>> listarProdutos(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false, defaultValue = "false") boolean destaque,
            @RequestParam(required = false, defaultValue = "false") boolean incluirIndisponiveis
    ) {
        if (categoria != null && !categoria.isBlank()) {
            return ResponseEntity.ok(catalogoService.listarProdutosPorCategoria(categoria, incluirIndisponiveis, destaque));
        }
        if (destaque) {
            return ResponseEntity.ok(catalogoService.listarProdutosEmDestaque(incluirIndisponiveis));
        }
        return ResponseEntity.ok(catalogoService.listarProdutos(incluirIndisponiveis));
    }

    @GetMapping("/produtos/{slug}")
    public ResponseEntity<ProdutoResponseDTO> buscarProdutoPorSlug(@PathVariable String slug) {
        return ResponseEntity.ok(catalogoService.buscarProdutoPorSlug(slug));
    }

    @PostMapping("/produtos")
    public ResponseEntity<ProdutoResponseDTO> criarProduto(@Valid @RequestBody ProdutoRequestDTO request) {
        ProdutoResponseDTO criado = catalogoService.criarProduto(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/produtos/{id}")
    public ResponseEntity<ProdutoResponseDTO> atualizarProduto(
            @PathVariable Long id,
            @Valid @RequestBody ProdutoRequestDTO request
    ) {
        return ResponseEntity.ok(catalogoService.atualizarProduto(id, request));
    }

    @DeleteMapping("/produtos/{id}")
    public ResponseEntity<Void> excluirProduto(@PathVariable Long id) {
        catalogoService.excluirProduto(id);
        return ResponseEntity.noContent().build();
    }
}
