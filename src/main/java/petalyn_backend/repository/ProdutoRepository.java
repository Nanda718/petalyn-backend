package petalyn_backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import petalyn_backend.model.CategoriaLoja;
import petalyn_backend.model.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    Optional<Produto> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Produto> findByDisponivelTrueOrderByOrdemExibicaoAscIdAsc();

    List<Produto> findByCategoria_CodigoAndDisponivelTrueOrderByOrdemExibicaoAscIdAsc(CategoriaLoja codigo);

    List<Produto> findByEmDestaqueTrueAndDisponivelTrueOrderByOrdemExibicaoAscIdAsc();
}