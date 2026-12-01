// Finalidade: Adaptar as operações HTTP aos casos de uso e às respostas da API.
package br.edu.soa.restaurante.rest;

import br.edu.soa.restaurante.aplicacao.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.*;

@RestController @RequestMapping(value="/api/pedidos",produces="application/json")
@ApiResponses({@ApiResponse(responseCode="400",description="Entrada inválida",content=@Content(mediaType="application/json",schema=@Schema(implementation=Erros.Erro.class))),@ApiResponse(responseCode="401",description="Não autenticado",content=@Content(mediaType="application/json",schema=@Schema(implementation=Erros.Erro.class))),@ApiResponse(responseCode="403",description="Sem permissão",content=@Content(mediaType="application/json",schema=@Schema(implementation=Erros.Erro.class))),@ApiResponse(responseCode="404",description="Mesa, pedido, produto ou item inexistente",content=@Content(mediaType="application/json",schema=@Schema(implementation=Erros.Erro.class))),@ApiResponse(responseCode="409",description="Mesa ocupada, produto indisponível ou pedido encerrado",content=@Content(mediaType="application/json",schema=@Schema(implementation=Erros.Erro.class))),@ApiResponse(responseCode="503",description="Falha de persistência",content=@Content(mediaType="application/json",schema=@Schema(implementation=Erros.Erro.class)))})
public class PedidoController {
    private final Restaurante api;
    public PedidoController(Restaurante api) { this.api=api; }
    @GetMapping @Operation(summary="Listar pedidos; filtrar por mesa e situação; paginar") @ApiResponse(responseCode="200",description="Operação realizada")
    public List<Saidas.PedidoDto> listar(@RequestParam(required=false) Long mesaId,@RequestParam(required=false) br.edu.soa.restaurante.dominio.SituacaoPedido situacao,@RequestParam(defaultValue="0") int offset,@RequestParam(defaultValue="50") int limite) {
        if(offset<0 || limite<1 || limite>100) throw Falha.invalido("Paginação inválida.");
        return api.listarPedidos().stream().filter(p -> mesaId==null || p.mesaId()==mesaId).filter(p -> situacao==null || p.situacao()==situacao).skip(offset).limit(limite).map(Saidas::dto).toList();
    }
    @PostMapping(consumes="application/json") @Operation(summary="Abrir pedido em mesa livre; total inicial 0,00") @ApiResponse(responseCode="201",description="Pedido aberto")
    public ResponseEntity<Saidas.PedidoDto> abrir(@Valid @RequestBody Entradas.Abrir v) {
        var p=api.abrirPedido(v.mesaId()); return ResponseEntity.created(URI.create("/api/pedidos/"+p.id())).body(Saidas.dto(p));
    }
    @GetMapping("/{id}") @Operation(summary="Consultar conta com preços históricos, subtotais e total do servidor") @ApiResponse(responseCode="200",description="Operação realizada")
    public Saidas.PedidoDto consultar(@PathVariable long id) { return Saidas.dto(api.consultarPedido(id)); }
    @PostMapping(value="/{id}/itens",consumes="application/json") @Operation(summary="Adicionar nova linha com preço atual do produto") @ApiResponse(responseCode="201",description="Item incluído; retorna conta")
    public ResponseEntity<Saidas.PedidoDto> adicionar(@PathVariable long id,@Valid @RequestBody Entradas.Item v) {
        var p=api.adicionarItem(id,v.produtoId(),v.quantidade()); var i=p.itens().get(p.itens().size()-1);
        return ResponseEntity.created(URI.create("/api/pedidos/"+id+"/itens/"+i.id())).body(Saidas.dto(p));
    }
    @PatchMapping(value="/{id}/itens/{itemId}",consumes="application/json") @Operation(summary="Alterar quantidade preservando preço histórico") @ApiResponse(responseCode="200",description="Operação realizada")
    // Adapta a operação HTTP e delega aos casos de uso, mantendo as regras no núcleo.
    public Saidas.PedidoDto quantidade(@PathVariable long id,@PathVariable long itemId,@Valid @RequestBody Entradas.Quantidade v) { return Saidas.dto(api.atualizarQuantidadeItem(id,itemId,v.quantidade())); }
    @DeleteMapping("/{id}/itens/{itemId}") @Operation(summary="Remover item; retorna conta atualizada com status 200") @ApiResponse(responseCode="200",description="Conta atualizada")
    public Saidas.PedidoDto remover(@PathVariable long id,@PathVariable long itemId) { return Saidas.dto(api.removerItem(id,itemId)); }
    @PostMapping("/{id}/fechamento") @Operation(summary="Fechar pedido com itens e liberar mesa atomicamente") @ApiResponse(responseCode="200",description="Conta atualizada")
    public Saidas.PedidoDto fechar(@PathVariable long id) { return Saidas.dto(api.fecharPedido(id)); }
    @PostMapping("/{id}/cancelamento") @Operation(summary="Cancelar pedido aberto e liberar mesa; preservar histórico") @ApiResponse(responseCode="200",description="Conta atualizada")
    public Saidas.PedidoDto cancelar(@PathVariable long id) { return Saidas.dto(api.cancelarPedido(id)); }
}
