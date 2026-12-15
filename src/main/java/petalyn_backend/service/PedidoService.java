package petalyn_backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import petalyn_backend.dto.CriarPedidoRequestDTO;
import petalyn_backend.dto.ItemPedidoRequestDTO;
import petalyn_backend.dto.ProdutoRequestDTO;
import petalyn_backend.dto.PedidoResponseDTO;
import petalyn_backend.exception.EstoqueInsuficienteException;
import petalyn_backend.exception.RecursoNaoEncontradoException;
import petalyn_backend.model.Cliente;
import petalyn_backend.model.EnderecoEntrega;
import petalyn_backend.model.ItemPedido;
import petalyn_backend.model.Pedido;
import petalyn_backend.model.Produto;
import petalyn_backend.model.StatusPedido;
import petalyn_backend.repository.ClienteRepository;
import petalyn_backend.repository.EnderecoEntregaRepository;
import petalyn_backend.repository.PedidoRepository;
import petalyn_backend.repository.ProdutoRepository;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final EnderecoEntregaRepository enderecoEntregaRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ClienteRepository clienteRepository,
            EnderecoEntregaRepository enderecoEntregaRepository,
            ProdutoRepository produtoRepository
    ) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.enderecoEntregaRepository = enderecoEntregaRepository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public PedidoResponseDTO criarPedido(CriarPedidoRequestDTO request) {
        Cliente cliente = clienteRepository.findByEmail(request.email())
                .orElseGet(Cliente::new);
        cliente.setNomeCompleto(request.nomeCompleto());
        cliente.setEmail(request.email());
        cliente.setTelefone(request.telefone());
        cliente = clienteRepository.save(cliente);

        EnderecoEntrega endereco = new EnderecoEntrega();
        endereco.setLogradouro(request.logradouro());
        endereco.setNumero(request.numero());
        endereco.setComplemento(request.complemento());
        endereco.setBairro(request.bairro());
        endereco.setCidade(request.cidade());
        endereco.setEstado(request.estado().trim().toUpperCase());
        endereco.setCep(request.cep());
        endereco.setCliente(cliente);
        endereco = enderecoEntregaRepository.save(endereco);

        Pedido pedido = new Pedido();
        pedido.setDataCriacao(LocalDateTime.now());
        pedido.setStatus(StatusPedido.PENDENTE);
        pedido.setCliente(cliente);
        pedido.setEnderecoEntrega(endereco);

        BigDecimal subtotal = BigDecimal.ZERO;

        for (ItemPedidoRequestDTO itemReq : request.itens()) {
            Produto produto = produtoRepository.findById(itemReq.produtoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Produto não encontrado com ID: " + itemReq.produtoId()));

            if (Boolean.FALSE.equals(produto.getDisponivel())
                    || produto.getEstoqueDisponivel() < itemReq.quantidade()) {
                throw new EstoqueInsuficienteException(
                        "Estoque insuficiente ou produto indisponível: " + produto.getNome());
            }

            produto.setEstoqueDisponivel(produto.getEstoqueDisponivel() - itemReq.quantidade());
            if (produto.getEstoqueDisponivel() == 0) {
                produto.setDisponivel(false);
            }
            produtoRepository.save(produto);

            BigDecimal precoUnitario = produto.getPreco();
            BigDecimal subtotalItem = precoUnitario.multiply(BigDecimal.valueOf(itemReq.quantidade()));
            subtotal = subtotal.add(subtotalItem);

            ItemPedido itemPedido = new ItemPedido();
            itemPedido.setPedido(pedido);
            itemPedido.setProduto(produto);
            itemPedido.setQuantidade(itemReq.quantidade());
            itemPedido.setPrecoUnitarioRegistrado(precoUnitario);

            pedido.getItens().add(itemPedido);
        }

        BigDecimal frete = request.valorFrete() != null ? request.valorFrete() : BigDecimal.ZERO;
        pedido.setValorSubtotal(subtotal);
        pedido.setValorFrete(frete);
        pedido.setValorTotal(subtotal.add(frete));

        Pedido pedidoSalvo = pedidoRepository.save(pedido);
        return PedidoResponseDTO.fromEntity(pedidoSalvo);
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO buscarPorId(Long id) {
        Pedido pedido = pedidoRepository.findWithDetalhesById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado com ID: " + id));
        return PedidoResponseDTO.fromEntity(pedido);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarPorClienteId(Long clienteId) {
        return pedidoRepository.findByCliente_IdOrderByDataCriacaoDesc(clienteId)
                .stream()
                .map(PedidoResponseDTO::fromEntity)
                .toList();
    }
}