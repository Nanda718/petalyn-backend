package petalyn_backend.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import petalyn_backend.model.Categoria;
import petalyn_backend.model.CategoriaLoja;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByCodigo(CategoriaLoja codigo);

    boolean existsByCodigo(CategoriaLoja codigo);
}