// Finalidade: Definir os DTOs de entrada da API e suas restrições de formato.
package br.edu.soa.restaurante.rest;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

public final class Entradas {
    private Entradas() {}
    public record Mesa(@Min(1) @Max(9999) @Schema(example="2") int numero) {}
    public record Categoria(@NotBlank @Size(max=120) @Schema(example="Massas") String nome,
        @Size(max=2000) @Schema(example="Massas artesanais") String descricao, @NotNull Boolean ativo) {}
    public record Produto(@Positive long categoriaId, @NotBlank @Size(max=160) @Schema(example="Espaguete à carbonara") String nome,
        @Size(max=2000) String descricao, @Size(max=1000) String imagem,
        @NotNull @DecimalMin("0.00") @Digits(integer=7,fraction=2) @Schema(example="55.00") BigDecimal preco,
        @NotBlank @Size(max=160) @Schema(example="Serve 1 pessoa") String porcao, @NotNull Boolean disponivel) {}
    public record Abrir(@Positive @Schema(example="1") long mesaId) {}
    public record Item(@Positive long produtoId, @Min(1) @Max(10000) @Schema(example="2") int quantidade) {}
    public record Quantidade(@Min(1) @Max(10000) @Schema(example="3") int quantidade) {}
}
