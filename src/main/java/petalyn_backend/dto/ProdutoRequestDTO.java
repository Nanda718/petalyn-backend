package petalyn_backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProdutoRequestDTO(
        @Size(max = 140, message = "O slug deve ter no máximo 140 caracteres.")
        String slug,

        @NotBlank(message = "O nome do produto é obrigatório.")
        @Size(max = 140, message = "O nome deve ter no máximo 140 caracteres.")
        String nome,

        String descricao,

        @Size(max = 80, message = "O tipo de flor deve ter no máximo 80 caracteres.")
        String tipoFlor,

        @Size(max = 60, message = "A cor deve ter no máximo 60 caracteres.")
        String cor,

        @Size(max = 80, message = "A ocasião deve ter no máximo 80 caracteres.")
        String ocasiao,

        @NotNull(message = "O preço do produto é obrigatório.")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero.")
        BigDecimal preco,

        @PositiveOrZero(message = "O estoque disponível não pode ser negativo.")
        Integer estoqueDisponivel,

        @PositiveOrZero(message = "A ordem de exibição não pode ser negativa.")
        Integer ordemExibicao,

        @Size(max = 255, message = "O caminho da imagem deve ter no máximo 255 caracteres.")
        String urlImagem,

        Boolean disponivel,

        Boolean emDestaque,

        Long categoriaId,

        String categoriaCodigo,

        String categoria
) {}
