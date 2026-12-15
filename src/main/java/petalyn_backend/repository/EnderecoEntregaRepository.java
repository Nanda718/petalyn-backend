package petalyn_backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import petalyn_backend.model.EnderecoEntrega;

public interface EnderecoEntregaRepository extends JpaRepository<EnderecoEntrega, Long> {

    List<EnderecoEntrega> findByCliente_Id(Long clienteId);
}