// Finalidade: Compor os casos de uso e a persistência no processo REST.
package br.edu.soa.restaurante.rest;
import br.edu.soa.restaurante.aplicacao.Restaurante;
import br.edu.soa.restaurante.infraestrutura.*;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
@Configuration
public class ConfiguracaoAplicacao {
    @Bean Restaurante restaurante(Environment e) {
        return new Restaurante(new JdbcRepositorio(Banco.configurar(e.getRequiredProperty("restaurante.db-url"),e.getRequiredProperty("restaurante.db-user"),e.getRequiredProperty("restaurante.db-password"))));
    }
    @Bean Credenciais credenciais(Environment e) {
        return new Credenciais(e.getRequiredProperty("restaurante.admin-password"),e.getRequiredProperty("restaurante.garcom-password"));
    }
}
