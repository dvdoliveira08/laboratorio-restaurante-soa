// Finalidade: Adaptar as operações HTTP aos casos de uso e às respostas da API.
package br.edu.soa.restaurante.rest;

import java.util.Map;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

@RestController
@SecurityRequirements
public class PingController {
    @GetMapping("/api/public/ping")
    // Responde à verificação inicial de disponibilidade HTTP.
    public Map<String,String> ping() { return Map.of("aplicacao","restaurante","situacao","ativo"); }
}
