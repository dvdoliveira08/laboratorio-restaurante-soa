package br.edu.soa.restaurante.dominio;

// Enum: define os valores possíveis para a situação de um pedido.
public enum SituacaoPedido {
    // O pedido ainda pode receber alterações.
    ABERTO,
    // A conta foi encerrada.
    FECHADO,
    // O pedido foi cancelado.
    CANCELADO
}
