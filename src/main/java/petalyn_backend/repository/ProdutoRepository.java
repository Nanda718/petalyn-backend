package petalyn_backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import petalyn_backend.model.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    @EntityGraph(attributePaths = "categoria")
    Optional<Produto> findBySlug(String slug);

    @Override
    @EntityGraph(attributePaths = "categoria")
    Optional<Produto> findById(Long id);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Long id);

    boolean existsByCategoria_Id(Long categoriaId);

    @EntityGraph(attributePaths = "categoria")
    List<Produto> findAllByOrderByOrdemExibicaoAscIdAsc();

    @EntityGraph(attributePaths = "categoria")
    List<Produto> findByDisponivelTrueOrderByOrdemExibicaoAscIdAsc();

    @EntityGraph(attributePaths = "categoria")
    List<Produto> findByCategoria_CodigoIgnoreCaseOrderByOrdemExibicaoAscIdAsc(String codigo);

    @EntityGraph(attributePaths = "categoria")
    List<Produto> findByCategoria_CodigoIgnoreCaseAndDisponivelTrueOrderByOrdemExibicaoAscIdAsc(String codigo);

    @EntityGraph(attributePaths = "categoria")
    List<Produto> findByEmDestaqueTrueAndDisponivelTrueOrderByOrdemExibicaoAscIdAsc();

    @EntityGraph(attributePaths = "categoria")
    List<Produto> findByEmDestaqueTrueOrderByOrdemExibicaoAscIdAsc();
}