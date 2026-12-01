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
A execução manual no Tomcat 10.1, com banco real e telas Swing, foi feita em 30/11/2026 (seção 5).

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

## 5. Execução em localhost e evidências (30/11/2026)

Ambiente: Eclipse + JDK 17.0.10 (Microsoft) + Maven 3.10.0 + Tomcat 10.1.36 + XAMPP (MariaDB, compatível com MySQL).

### 5.1 Banco de dados
- Bancos `restaurante_soap` e `restaurante_rest` e usuário `restaurante` criados pelo phpMyAdmin com o script de `banco/criar-bancos-mysql.sql`. Os privilégios são limitados aos dois bancos, e o usuário `root` não é usado pela aplicação.
- Ao subir o WAR, o Flyway aplicou `V1__restaurante.sql` no `restaurante_soap` ("Successfully applied 1 migration ... now at version v1") e criou as tabelas `categoria`, `mesa`, `produto`, `pedido`, `item_pedido` e `flyway_schema_history`.

### 5.2 Servidor SOAP no Tomcat (`http://localhost:8080/restaurante`)
- Credenciais e conexão configuradas por variáveis de ambiente na launch configuration do Tomcat (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `RESTAURANTE_ADMIN_PASSWORD`, `RESTAURANTE_GARCOM_PASSWORD`, `PUBLIC_BASE_URL`), sem senhas no repositório.
- `GET /restaurante/soap/mesas?wsdl` pede autenticação Basic e, com `admin`, devolve o WSDL do `MesaService`.
- `GET /restaurante/cardapio/index.html?mesa=2` mostra o cardápio público da mesa 02, sem login.

### 5.3 Telas Swing contra o SOAP local
- **`TelaProdutos` (admin):** cadastro da mesa 1 (LIVRE), da categoria "Massas" (ativa) e do produto "Lasanha" a R$ 45,00 (disponível). Todos ficaram gravados no MariaDB.
- **`TelaPedidos` (garçom):**
  1. Abertura do pedido 1 na mesa 1: a mesa passou para OCUPADA e o botão "Abrir pedido" ficou desabilitado.
  2. Inclusão de 2 × Lasanha: preço R$ 45,00, subtotal e total do pedido R$ 90,00, calculados pelo servidor.
  3. Fechamento da conta: o pedido ficou FECHADO (total R$ 90,00) e a mesa voltou para LIVRE.
  4. Com o pedido fechado, os botões Adicionar, Alterar, Remover, Fechar e Cancelar ficam desabilitados. A recusa no servidor (`PEDIDO_FECHADO`) já é verificada automaticamente em `SoapHttpTest.fluxoSoapCompletoEFAULT`.
- **Credenciais inválidas:** com a senha errada, a tela mostra "Não foi possível concluir. Verifique conexão, credenciais..." e nenhum dado é exposto.

### 5.4 Problemas encontrados e correções
| Sintoma | Causa | Correção |
|---|---|---|
| Publicação no Tomcat falhou com "File not found ... target/m2e-wtp/web-resources" | O `clean verify` pela linha de comando apagou a pasta `target` que o Eclipse WTP usa | Maven > Update Project, Project > Clean e Clean no servidor antes de publicar |
| `FlywaySqlException: No suitable driver found for jdbc:mysql://...` ao iniciar o contexto | Dentro do Tomcat, o `DriverManager` não registra sozinho o driver que fica em `WEB-INF/lib` | `Banco.configurar` carrega `com.mysql.cj.jdbc.Driver` com `Class.forName` quando a URL é `jdbc:mysql:`. Os testes com H2 continuam iguais |
| Senha de admin recusada na inicialização | `Credenciais` exige 12 caracteres ou mais e senhas diferentes para admin e garçom | Senha de admin ajustada |

### 5.5 Automático × manual
- **Automático (Maven):** 34 testes, 33 aprovados e 1 ignorado, todos com H2 em memória e Tomcat ou Spring embarcados.
- **Manual (esta seção):** Tomcat externo, banco real (MariaDB/XAMPP), telas Swing e cardápio no navegador.
- **Pendente:** execução da API REST na porta 8081 com o banco `restaurante_rest` e o Swagger.
