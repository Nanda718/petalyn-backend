package petalyn_backend.dto;

import java.math.BigDecimal;
import petalyn_backend.model.Produto;

public record ProdutoResponseDTO(
        Long id,
        String slug,
        String nome,
        String descricao,
        String tipoFlor,
        String cor,
        String ocasiao,
        BigDecimal preco,
        Integer estoqueDisponivel,
        Boolean disponivel,
        Boolean emDestaque,
        Integer ordemExibicao,
        String urlImagem,
        Long categoriaId,
        String categoriaCodigo,
        String categoriaNome
) {
    public static ProdutoResponseDTO fromEntity(Produto produto) {
        return new ProdutoResponseDTO(
                produto.getId(),
                produto.getSlug(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getTipoFlor(),
                produto.getCor(),
                produto.getOcasiao(),
                produto.getPreco(),
                produto.getEstoqueDisponivel(),
                produto.getDisponivel(),
                produto.getEmDestaque(),
                produto.getOrdemExibicao(),
                produto.getUrlImagem(),
                produto.getCategoria().getId(),
                produto.getCategoria().getCodigo(),
                produto.getCategoria().getNome()
        );
    }
}
