package petalyn_backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import petalyn_backend.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = {"itens", "itens.produto", "cliente", "enderecoEntrega"})
    Optional<Pedido> findWithDetalhesById(Long id);

    @EntityGraph(attributePaths = {"itens", "itens.produto", "cliente"})
    List<Pedido> findByCliente_IdOrderByDataCriacaoDesc(Long clienteId);

    @EntityGraph(attributePaths = {"itens", "itens.produto", "cliente"})
    List<Pedido> findAllByOrderByDataCriacaoDesc();
}