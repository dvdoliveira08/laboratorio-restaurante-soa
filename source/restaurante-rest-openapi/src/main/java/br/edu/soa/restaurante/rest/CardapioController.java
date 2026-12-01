// Finalidade: Adaptar as operações HTTP aos casos de uso e às respostas da API.
package br.edu.soa.restaurante.rest;

import br.edu.soa.restaurante.aplicacao.Restaurante;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

@RestController @RequestMapping("/api/public") @SecurityRequirements
public class CardapioController {
    private final Restaurante api;
    public CardapioController(Restaurante api) { this.api=api; }
    @GetMapping("/cardapio") @Operation(summary="Cardápio público; categorias ativas e produtos com indicador de disponibilidade")
    // Adapta a operação HTTP e delega aos casos de uso, mantendo as regras no núcleo.
    public Saidas.CardapioDto cardapio() {
        var c=api.cardapio(); return new Saidas.CardapioDto(c.categorias().stream().map(Saidas::dto).toList(),c.produtos().stream().map(Saidas::dto).toList());
    }
}
