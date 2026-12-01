// Finalidade: Adaptar as operações HTTP aos casos de uso e às respostas da API.
package br.edu.soa.restaurante.rest;

import br.edu.soa.restaurante.infraestrutura.QrCode;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.core.env.Environment;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

@RestController @SecurityRequirements
public class QrController {
    private final Environment ambiente;
    public QrController(Environment ambiente) { this.ambiente=ambiente; }
    @GetMapping(value="/api/public/qr",produces="image/png") @Operation(summary="Gerar QR Code com URL pública do cardápio e número da mesa")
    // Gera o QR a partir da base pública configurada para a aplicação.
    public ResponseEntity<byte[]> qr(@RequestParam int mesa) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(QrCode.gerar(ambiente.getProperty("PUBLIC_BASE_URL"),mesa));
    }
}
