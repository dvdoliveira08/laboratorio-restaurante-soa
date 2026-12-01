// O pacote corresponde à pasta br/edu/soa/restaurante/dominio.
package br.edu.soa.restaurante.dominio;

// Enum: define os valores possíveis para a situação de uma mesa.
public enum SituacaoMesa {
    // A mesa pode receber um novo pedido.
    LIVRE,
    // A mesa possui um pedido aberto.
    OCUPADA
}
