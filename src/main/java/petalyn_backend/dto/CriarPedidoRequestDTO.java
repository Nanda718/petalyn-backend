package petalyn_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record CriarPedidoRequestDTO(
        @NotBlank(message = "Nome completo é obrigatório")
        @Size(max = 150, message = "Nome completo deve ter no máximo 150 caracteres")
        String nomeCompleto,

        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 150, message = "E-mail deve ter no máximo 150 caracteres")
        String email,

        @Size(max = 30, message = "Telefone deve ter no máximo 30 caracteres")
        String telefone,

        @NotBlank(message = "Logradouro é obrigatório")
        @Size(max = 180, message = "Logradouro deve ter no máximo 180 caracteres")
        String logradouro,

        @NotBlank(message = "Número é obrigatório")
        @Size(max = 30, message = "Número deve ter no máximo 30 caracteres")
        String numero,

        @Size(max = 100, message = "Complemento deve ter no máximo 100 caracteres")
        String complemento,

        @NotBlank(message = "Bairro é obrigatório")
        @Size(max = 100, message = "Bairro deve ter no máximo 100 caracteres")
        String bairro,

        @NotBlank(message = "Cidade é obrigatória")
        @Size(max = 100, message = "Cidade deve ter no máximo 100 caracteres")
        String cidade,

        @NotBlank(message = "Estado é obrigatório")
        @Size(min = 2, max = 2, message = "Estado deve ser a sigla UF com 2 letras")
        String estado,

        @NotBlank(message = "CEP é obrigatório")
        @Size(max = 15, message = "CEP deve ter no máximo 15 caracteres")
        String cep,

        @NotNull(message = "Valor do frete é obrigatório")
        @PositiveOrZero(message = "Valor do frete não pode ser negativo")
        BigDecimal valorFrete,

        @NotEmpty(message = "O pedido deve conter ao menos um item")
        List<@Valid ItemPedidoRequestDTO> itens
) {
}
