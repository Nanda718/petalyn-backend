package petalyn_backend.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import petalyn_backend.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByEmail(String email);

    boolean existsByEmail(String email);
}