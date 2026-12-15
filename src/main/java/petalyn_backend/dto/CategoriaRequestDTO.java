package petalyn_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequestDTO(
        @Size(max = 60, message = "O código da categoria deve ter no máximo 60 caracteres.")
        String codigo,

        @NotBlank(message = "O nome da categoria é obrigatório.")
        @Size(max = 100, message = "O nome da categoria deve ter no máximo 100 caracteres.")
        String nome,

        @Size(max = 255, message = "A descrição da categoria deve ter no máximo 255 caracteres.")
        String descricao
) {
}
