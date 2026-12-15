package petalyn_backend.dto;

import java.math.BigDecimal;

public record ProdutoRequestDTO(
        String slug,
        String nome,
        String descricao,
        String tipoFlor,
        String cor,
        String ocasiao,
        BigDecimal preco,
        Integer estoqueDisponivel,
        Integer ordemExibicao,
        String urlImagem,
        Boolean disponivel,
        Boolean emDestaque,
        String categoriaCodigo
) {}