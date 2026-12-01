// Finalidade: Representar a conta de uma mesa e calcular seu total pelos itens.
package br.edu.soa.restaurante.dominio;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
public record Pedido(long id, long mesaId, Instant dataHora, SituacaoPedido situacao, List<ItemPedido> itens) {
 // Copia a lista recebida para impedir mudanças externas na coleção do pedido.
 public Pedido { itens = List.copyOf(itens); }
 // Soma os subtotais dos itens com BigDecimal, partindo de zero.
 public BigDecimal total() { return itens.stream().map(ItemPedido::subtotal).reduce(new BigDecimal("0.00"), BigDecimal::add); }
}
