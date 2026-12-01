# Laboratório Restaurante SOA

Projeto final da disciplina de SOA (Sistemas para Internet) implementando um sistema de restaurante com **Java 17** e **Maven**, expondo as mesmas regras de negócio via **SOAP (Tomcat + Metro)** e **REST/OpenAPI (Spring Boot)**.

## Estrutura do projeto

- `source/restaurante-soap/dominio`: entidades e enums (`Mesa`, `Categoria`, `Produto`, `Pedido`, `ItemPedido`, `SituacaoMesa`, `SituacaoPedido`).
- `source/restaurante-soap/aplicacao`: regras de negócio na classe `Restaurante`, exceção `Falha` e interface `Repositorio`.
- `source/restaurante-soap/infraestrutura`: persistência JDBC (`JdbcRepositorio`), migração Flyway (`V1__restaurante.sql`), autenticação (`Credenciais`) e geração de `QrCode`.
- `source/restaurante-soap/contrato`: esquema XSD e WSDLs de `Mesa`, `Categoria`, `Produto` e `Pedido`.
- `source/restaurante-soap/servidor`: WAR SOAP (`restaurante.war`) com endpoints JAX-WS, filtro HTTP Basic e servlet público do cardápio.
- `source/restaurante-soap/desktop`: telas Java Swing (`TelaProdutos` e `TelaPedidos`) consumindo os serviços SOAP.
- `cardapio-web`: página estática do cardápio digital (`index.html`, `style.css`, `app.js`).
- `source/restaurante-rest-openapi`: API REST com Spring Boot, Spring Security e documentação Swagger/OpenAPI.
- `banco/`, `diagramas/`, `docs/`, `scripts/`, `testes/`: scripts SQL, diagramas Mermaid, anotações e exemplos de requisições.

## Como rodar os testes

Com JDK 17 e Maven instalados:

```powershell
.\scripts\maven.ps1 clean verify
```

Os testes automatizados usam H2 em modo MySQL e Tomcat embarcado. Para testar contra o MySQL local de testes, configure `MYSQL_TEST_URL`, `MYSQL_TEST_USER` e `MYSQL_TEST_PASSWORD` antes de rodar o Maven.

## Execução local

1. Criar os bancos `restaurante_soap` e `restaurante_rest` usando `banco/criar-bancos-mysql.sql`.
2. Configurar as variáveis de ambiente (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `RESTAURANTE_ADMIN_PASSWORD`, `RESTAURANTE_GARCOM_PASSWORD`, `PUBLIC_BASE_URL`) com `.\scripts\configurar-sessao.ps1`.
3. Subir o WAR `source/restaurante-soap/servidor/target/restaurante.war` no Tomcat 10.1 (porta `8080`) e/ou iniciar `RestauranteApplication` em `source/restaurante-rest-openapi` (porta `8081`).
4. Acessar o Swagger em `http://localhost:8081/swagger-ui.html` ou o cardápio em `/cardapio/index.html`.
