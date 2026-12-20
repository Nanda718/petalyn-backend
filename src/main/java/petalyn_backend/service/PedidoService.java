package petalyn_backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import petalyn_backend.dto.CriarPedidoRequestDTO;
import petalyn_backend.dto.ItemPedidoRequestDTO;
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
        if (request == null) {
            throw new IllegalArgumentException("Dados do pedido são obrigatórios.");
        }

        BigDecimal frete = request.valorFrete() != null ? request.valorFrete() : BigDecimal.ZERO;
        if (frete.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor do frete não pode ser negativo.");
        }

        String emailNormalizado = request.email().trim().toLowerCase(Locale.ROOT);
        Cliente cliente = clienteRepository.findByEmailIgnoreCase(emailNormalizado)
                .orElseGet(Cliente::new);
        cliente.setNomeCompleto(request.nomeCompleto().trim());
        cliente.setEmail(emailNormalizado);
        cliente.setTelefone(normalizarOpcional(request.telefone()));
        cliente = clienteRepository.save(cliente);

        EnderecoEntrega endereco = new EnderecoEntrega();
        endereco.setLogradouro(request.logradouro().trim());
        endereco.setNumero(request.numero().trim());
        endereco.setComplemento(normalizarOpcional(request.complemento()));
        endereco.setBairro(request.bairro().trim());
        endereco.setCidade(request.cidade().trim());
        endereco.setEstado(request.estado().trim().toUpperCase(Locale.ROOT));
        endereco.setCep(request.cep().trim());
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

            int estoqueAtual = produto.getEstoqueDisponivel() != null ? produto.getEstoqueDisponivel() : 0;
            if (!Boolean.TRUE.equals(produto.getDisponivel()) || estoqueAtual < itemReq.quantidade()) {
                throw new EstoqueInsuficienteException(
                        "Estoque insuficiente ou produto indisponível: " + produto.getNome());
            }

            produto.setEstoqueDisponivel(estoqueAtual - itemReq.quantidade());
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
    public List<PedidoResponseDTO> listarTodos() {
        return pedidoRepository.findAllByOrderByDataCriacaoDesc()
                .stream()
                .map(PedidoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarPorClienteId(Long clienteId) {
        return pedidoRepository.findByCliente_IdOrderByDataCriacaoDesc(clienteId)
                .stream()
                .map(PedidoResponseDTO::fromEntity)
                .toList();
    }

    private String normalizarOpcional(String valor) {
        if (valor == null) {
            return null;
        }
        String limpo = valor.trim();
        return limpo.isEmpty() ? null : limpo;
    }
}
