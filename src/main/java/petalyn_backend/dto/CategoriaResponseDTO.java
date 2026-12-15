package petalyn_backend.dto;

import petalyn_backend.model.Categoria;

public record CategoriaResponseDTO(
        Long id,
        String codigo,
        String nome,
        String descricao
) {
    public static CategoriaResponseDTO fromEntity(Categoria categoria) {
        return new CategoriaResponseDTO(
                categoria.getId(),
                categoria.getCodigo(),
                categoria.getNome(),
                categoria.getDescricao()
        );
    }
}
