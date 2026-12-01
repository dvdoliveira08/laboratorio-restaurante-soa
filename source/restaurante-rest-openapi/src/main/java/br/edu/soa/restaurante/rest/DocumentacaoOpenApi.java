// Finalidade: Descrever a API, sua origem e o esquema de autenticação no OpenAPI.
package br.edu.soa.restaurante.rest;
import org.springframework.context.annotation.*;
import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
@Configuration
public class DocumentacaoOpenApi {
    @Bean OpenAPI contrato() {
        return new OpenAPI().info(new Info().title("Restaurante — API REST").version("2.0.0")
            .description("Mesas, categorias, produtos e pedidos. Dinheiro decimal; preço de item e total calculados pelo servidor. ADMIN administra cadastros; GARCOM lê cadastros e opera pedidos. Leitura pública em /api/public/cardapio. Listas usam offset/limite (máximo 100)."))
            .servers(java.util.List.of(new io.swagger.v3.oas.models.servers.Server().url("/").description("Mesma origem da API")))
            .components(new Components().addSecuritySchemes("basic",new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
            .addSecurityItem(new SecurityRequirement().addList("basic"));
    }
}
