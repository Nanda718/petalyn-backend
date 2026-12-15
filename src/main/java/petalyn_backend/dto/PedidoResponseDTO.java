package petalyn_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import petalyn_backend.model.ItemPedido;
import petalyn_backend.model.Pedido;
import petalyn_backend.model.StatusPedido;

public record PedidoResponseDTO(
        Long id,
        LocalDateTime dataCriacao,
        StatusPedido status,
        BigDecimal valorSubtotal,
        BigDecimal valorFrete,
        BigDecimal valorTotal,
        String clienteNome,
        String clienteEmail,
        List<ItemResumoDTO> itens
) {
    public record ItemResumoDTO(
            Long produtoId,
            String produtoNome,
            Integer quantidade,
            BigDecimal precoUnitarioRegistrado
    ) {
        public static ItemResumoDTO fromEntity(ItemPedido item) {
            return new ItemResumoDTO(
                    item.getProduto().getId(),
                    item.getProduto().getNome(),
                    item.getQuantidade(),
                    item.getPrecoUnitarioRegistrado()
            );
        }
    }

    public static PedidoResponseDTO fromEntity(Pedido pedido) {
        List<ItemResumoDTO> itensDTO = pedido.getItens().stream()
                .map(ItemResumoDTO::fromEntity)
                .toList();

        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getDataCriacao(),
                pedido.getStatus(),
                pedido.getValorSubtotal(),
                pedido.getValorFrete(),
                pedido.getValorTotal(),
                pedido.getCliente().getNomeCompleto(),
                pedido.getCliente().getEmail(),
                itensDTO
        );
    }
}