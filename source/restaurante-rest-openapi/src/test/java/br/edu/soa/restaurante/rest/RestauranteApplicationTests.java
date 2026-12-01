// Finalidade: Verificar os cenários desta etapa por asserções automatizadas.
package br.edu.soa.restaurante.rest;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties={"restaurante.db-url=jdbc:h2:mem:smoke;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "restaurante.db-user=sa","restaurante.db-password=",
    "restaurante.admin-password=teste-admin-123456","restaurante.garcom-password=teste-garcom-123456"})
class RestauranteApplicationTests {
    // Cenário: context loads.
    @Test void contextLoads() { }
}
