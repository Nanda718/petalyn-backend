package petalyn_backend.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import petalyn_backend.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByCodigoIgnoreCase(String codigo);

    Optional<Categoria> findByNomeIgnoreCase(String nome);

    boolean existsByCodigoIgnoreCase(String codigo);
}