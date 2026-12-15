package petalyn_backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import petalyn_backend.model.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    Optional<Produto> findBySlug(String slug);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Long id);

    boolean existsByCategoria_Id(Long categoriaId);

    List<Produto> findAllByOrderByOrdemExibicaoAscIdAsc();

    List<Produto> findByDisponivelTrueOrderByOrdemExibicaoAscIdAsc();

    List<Produto> findByCategoria_CodigoIgnoreCaseOrderByOrdemExibicaoAscIdAsc(String codigo);

    List<Produto> findByCategoria_CodigoIgnoreCaseAndDisponivelTrueOrderByOrdemExibicaoAscIdAsc(String codigo);

    List<Produto> findByEmDestaqueTrueAndDisponivelTrueOrderByOrdemExibicaoAscIdAsc();
}