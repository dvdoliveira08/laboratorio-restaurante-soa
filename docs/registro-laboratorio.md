# Registro do Laboratório - Restaurante SOA

## 1. Build e testes (`clean verify`)

Rodando `.\scripts\maven.ps1 clean verify` (JDK 17.0.18 + Maven 3.10.0), todos os 9 módulos compilaram com `BUILD SUCCESS`:

- `aplicacao` (`RestauranteTest`): 3 testes passaram (validação de quantidade, preço e URL de imagem com Mockito).
- `infraestrutura`:
  - `RestauranteBancoTest`: 18 testes passaram (H2 em modo MySQL com Flyway, testando cálculo no servidor, conta 149.00, preço histórico do item, concorrência na abertura de pedido e rollback).
  - `ErrosMySqlTest`: 2 testes passaram (mapeamento de códigos 1062, 1451, 1452, 1205 e 1213).
  - `QrCodeTest`: 2 testes passaram (geração e leitura do QR Code PNG e validação da URL base).
  - `MySqlLocalTest`: 1 teste ignorado (`SKIPPED`) porque depende da variável `MYSQL_TEST_URL` apontando para o MySQL local.
- `servidor` (`SoapHttpTest`): 4 testes passaram no Tomcat embarcado (proteção dos 4 WSDLs com 401/200, fluxo completo de pedido com SOAP Fault de `PEDIDO_FECHADO` e `ACESSO_NEGADO`, BFF `/api/public/cardapio` e cliente `ConexaoSoap`).
- `restaurante-rest-openapi`:
  - `RestauranteApplicationTests`: 1 teste passou.
  - `RestHttpTest`: 3 testes passaram (fluxo REST completo, códigos 400/401/403/404/405/409/415, permissões de `admin` e `garcom` e exportação do contrato para `target/openapi.json`).

Resumo: 34 testes executados no total, 33 aprovados e 1 ignorado (`MySqlLocalTest`).
Ficou pendente subir manualmente no Tomcat 10.1 externo com MySQL Server 8.4 e abrir as telas Swing (`TelaProdutos` e `TelaPedidos`) interativamente.

## 2. Comparativo SOAP vs REST (Aula 83)

Escolhi comparar o fluxo de **adicionar item ao pedido**:

- **SOAP:** usa o contrato `PedidoService.wsdl` + `restaurante.xsd` com envelope XML (`<r:adicionarItem>`) enviado para `/soap/pedidos`. A autenticação é Basic tratada no `AutenticacaoFilter` e as recusas de negócio voltam como SOAP Fault com `<r:ErroNegocio>` (`codigo` e `mensagem`).
- **REST:** usa rota `POST /api/pedidos/{id}/itens` com JSON `{"produtoId": ..., "quantidade": ...}`, documentado no OpenAPI (`DocumentacaoOpenApi`). A segurança é feita pelo Spring Security (`Seguranca.java`) e os erros passam pelo `@RestControllerAdvice` (`Erros.java`), retornando status HTTP apropriado (`400`, `404`, `409`) e JSON `{codigo, mensagem}`.
- **O que não muda:** nos dois casos o controlador/endpoint só adapta a entrada e chama `Restaurante.adicionarItem(...)` no módulo `aplicacao`, usando `JdbcRepositorio` para gravar nome e preço histórico do produto.

## 3. Diagnóstico de problema (Aula 84)

- **Sintoma:** na primeira tentativa de rodar sem cache local em `.m2/repository`, o Maven acusou erro de resolução do parent POM `spring-boot-starter-parent:4.1.2` e `spring-boot-dependencies:3.5.16`. Também conferi nos testes o comportamento de autenticação (`401` sem credenciais e `403` / `ACESSO_NEGADO` quando `garcom` tenta criar mesa).
- **Camada:** configuração/dependências no Maven e camada de autorização nos adaptadores.
- **Solução:** após baixar as dependências pelo `scripts/maven.ps1 clean verify` conectado, os builds seguintes funcionam até offline (`-o`), e os testes confirmam que apenas `ADMIN` cria cadastros enquanto `GARCOM` opera pedidos.

## 4. Plano de extensão (Aula 85)

- **Proposta:** levar a paginação (`offset` e `limite`) dos controllers REST para o banco de dados.
- **Motivo:** hoje `MesaController`, `CategoriaController`, `ProdutoController` e `PedidoController` buscam toda a lista do banco e aplicam `.skip(offset).limit(limite)` em memória.
- **Onde alterar:** adicionar método paginado em `Repositorio.Sessao` e `Restaurante` (`aplicacao`), implementar `LIMIT ? OFFSET ?` com `PreparedStatement` no `JdbcRepositorio` (`infraestrutura`) e atualizar os controllers REST.
- **Como validar:** criar testes em `RestauranteBancoTest` e `RestHttpTest` cadastrando vários itens e conferindo páginas diferentes sem repetição ou perda de ordem.
