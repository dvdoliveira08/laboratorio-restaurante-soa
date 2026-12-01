package br.edu.soa.restaurante.dominio;

import java.math.BigDecimal;

// Dados de uma inclusão de produto em um pedido.
public record ItemPedido(
    long id,
    long produtoId,
    // Nome recebido no momento da inclusão, para preservar o histórico.
    String nomeProduto,
    int quantidade,
    // Preço recebido na inclusão, independente de mudanças no catálogo.
    BigDecimal precoUnitario
) {
    // Construtor compacto: valida os argumentos antes de guardar os campos.
    public ItemPedido {
        // Aceita quantidades de 1 até 10000, inclusive.
        if (quantidade <= 0 || quantidade > 10000)
            throw new IllegalArgumentException("Quantidade entre 1 e 10000.");
    }

    // Calcula o valor desse item: preço unitário multiplicado pela quantidade.
    public BigDecimal subtotal() {
        // Converte a quantidade inteira para BigDecimal antes de multiplicar.
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
