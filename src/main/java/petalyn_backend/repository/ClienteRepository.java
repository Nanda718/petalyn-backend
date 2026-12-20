package petalyn_backend.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import petalyn_backend.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}