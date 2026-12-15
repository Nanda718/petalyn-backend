package petalyn_backend.controller;

import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import petalyn_backend.dto.ProdutoRequestDTO;
import petalyn_backend.dto.ProdutoResponseDTO;
import petalyn_backend.model.Categoria;
import petalyn_backend.model.CategoriaLoja;
import petalyn_backend.service.CatalogoService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = { "http://127.0.0.1:5500", "http://localhost:5500" })
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/categorias")
    public ResponseEntity<List<Categoria>> listarCategorias() {
        return ResponseEntity.ok(catalogoService.listarCategorias());
    }

    @GetMapping("/produtos")
    public ResponseEntity<List<ProdutoResponseDTO>> listarProdutos(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false, defaultValue = "false") boolean destaque
    ) {
        if (categoria != null && !categoria.isBlank()) {
            CategoriaLoja codigoEnum = parseCategoria(categoria);
            return ResponseEntity.ok(catalogoService.listarProdutosPorCategoria(codigoEnum));
        }
        if (destaque) {
            return ResponseEntity.ok(catalogoService.listarProdutosEmDestaque());
        }
        return ResponseEntity.ok(catalogoService.listarProdutosDisponiveis());
    }

    @GetMapping("/produtos/{slug}")
    public ResponseEntity<ProdutoResponseDTO> buscarProdutoPorSlug(@PathVariable String slug) {
        return ResponseEntity.ok(catalogoService.buscarProdutoPorSlug(slug));
    }

    @PostMapping("/produtos")
    public ResponseEntity<ProdutoResponseDTO> criarProduto(@RequestBody ProdutoRequestDTO request) {
        ProdutoResponseDTO criado = catalogoService.criarProduto(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    private CategoriaLoja parseCategoria(String valor) {
        try {
            return CategoriaLoja.valueOf(valor.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Categoria inválida: " + valor);
        }
    }
}