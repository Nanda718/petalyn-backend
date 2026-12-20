package petalyn_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import petalyn_backend.dto.CriarPedidoRequestDTO;
import petalyn_backend.dto.ItemPedidoRequestDTO;
import petalyn_backend.dto.PedidoResponseDTO;
import petalyn_backend.exception.EstoqueInsuficienteException;
import petalyn_backend.model.Cliente;
import petalyn_backend.model.EnderecoEntrega;
import petalyn_backend.model.Pedido;
import petalyn_backend.model.Produto;
import petalyn_backend.repository.ClienteRepository;
import petalyn_backend.repository.EnderecoEntregaRepository;
import petalyn_backend.repository.PedidoRepository;
import petalyn_backend.repository.ProdutoRepository;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private EnderecoEntregaRepository enderecoEntregaRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void deveCriarPedidoNormalizandoClienteEEstoque() {
        Produto produto = new Produto();
        produto.setId(1L);
        produto.setNome("Buquê Primavera");
        produto.setPreco(new BigDecimal("80.00"));
        produto.setEstoqueDisponivel(2);
        produto.setDisponivel(true);

        CriarPedidoRequestDTO request = new CriarPedidoRequestDTO(
                "  Maria Silva  ",
                "  Maria@Email.COM ",
                " ",
                "Rua das Flores",
                "123",
                null,
                "Centro",
                "Salvador",
                "ba",
                "40000-000",
                new BigDecimal("15.00"),
                List.of(new ItemPedidoRequestDTO(1L, 2))
        );

        when(clienteRepository.findByEmailIgnoreCase("maria@email.com")).thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));
        when(enderecoEntregaRepository.save(any(EnderecoEntrega.class))).thenAnswer(inv -> inv.getArgument(0));
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            p.setId(77L);
            return p;
        });

        PedidoResponseDTO resposta = pedidoService.criarPedido(request);

        assertEquals(77L, resposta.id());
        assertEquals("maria@email.com", resposta.clienteEmail());
        assertEquals("Maria Silva", resposta.clienteNome());
        assertEquals(new BigDecimal("160.00"), resposta.valorSubtotal());
        assertEquals(new BigDecimal("175.00"), resposta.valorTotal());
        assertEquals(0, produto.getEstoqueDisponivel());
        assertFalse(produto.getDisponivel());
    }

    @Test
    void deveRejeitarFreteNegativo() {
        CriarPedidoRequestDTO request = new CriarPedidoRequestDTO(
                "Maria", "maria@email.com", null,
                "Rua A", "10", null, "Centro", "Salvador", "BA", "40000-000",
                new BigDecimal("-5.00"),
                List.of(new ItemPedidoRequestDTO(1L, 1))
        );

        assertThrows(IllegalArgumentException.class, () -> pedidoService.criarPedido(request));
    }

    @Test
    void deveRejeitarProdutoIndisponivel() {
        Produto produto = new Produto();
        produto.setId(1L);
        produto.setNome("Orquídea");
        produto.setPreco(new BigDecimal("120.00"));
        produto.setEstoqueDisponivel(5);
        produto.setDisponivel(null);

        CriarPedidoRequestDTO request = new CriarPedidoRequestDTO(
                "Maria", "maria@email.com", null,
                "Rua A", "10", null, "Centro", "Salvador", "BA", "40000-000",
                BigDecimal.ZERO,
                List.of(new ItemPedidoRequestDTO(1L, 1))
        );

        when(clienteRepository.findByEmailIgnoreCase("maria@email.com")).thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));
        when(enderecoEntregaRepository.save(any(EnderecoEntrega.class))).thenAnswer(inv -> inv.getArgument(0));
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        assertThrows(EstoqueInsuficienteException.class, () -> pedidoService.criarPedido(request));
    }
}
