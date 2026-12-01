# Laboratório Restaurante SOAP + REST: como rodar

Projeto montado com o código das 85 aulas de `sandro-sa/projeto-aula-soa`, na ordem em que cada aula cria ou atualiza os arquivos. Quando uma página publicada tinha uma versão mais nova que a do arquivo de etapas, valeu a da página: o POM do servidor, `MySqlLocalTest.java` e os arquivos `index.html` e `app.js` do cardápio.

## Estrutura

```
laboratorio-restaurante-soa/
├── pom.xml                       ← agregador (junta SOAP e REST)
├── banco/criar-bancos-mysql.sql  ← aula 07
├── cardapio-web/                 ← aulas 61–65
├── diagramas/
├── docs/registro-laboratorio.md  ← aula 85 (modelo para preencher)
├── scripts/                      ← maven.ps1 e configurar-sessao.ps1
├── source/
│   ├── restaurante-soap/         ← dominio, aplicacao, infraestrutura, contrato, servidor, desktop
│   └── restaurante-rest-openapi/ ← Spring Boot (porta 8081)
└── testes/                       ← rest.http e mensagens SOAP de exemplo
```

## Passo a passo

1. **Descompacte** em `C:\workspace\SOA\`, para ficar `C:\workspace\SOA\laboratorio-restaurante-soa`. É o caminho que as aulas usam.
2. **Instale** o JDK 17, o Eclipse, o Maven, o MySQL 8.4 e o Tomcat 10.1 (aulas 03 a 09).
3. **Banco** (aula 07): no cliente `mysql`, logado como administrador:
   - `CREATE USER 'restaurante'@'localhost' IDENTIFIED BY 'sua_senha';`
   - depois rode `banco/criar-bancos-mysql.sql`.
   - As tabelas são criadas sozinhas pelo Flyway (`V1__restaurante.sql`) quando a aplicação sobe.
4. **Eclipse:** File > Import > Maven > Existing Maven Projects, apontando para a pasta `laboratorio-restaurante-soa`. Marque todos os projetos e confira se o JDK 17 está selecionado.
5. **Build:** botão direito no `laboratorio-restaurante` > Run As > Maven build…, com Goals `clean verify`. Na primeira vez ele baixa as dependências, então precisa de internet.
6. **Variáveis de ambiente** (aula 44): `DB_URL`, `DB_USER`, `DB_PASSWORD`, `RESTAURANTE_ADMIN_PASSWORD`, `RESTAURANTE_GARCOM_PASSWORD` (mínimo de 12 caracteres, diferentes entre si) e `PUBLIC_BASE_URL`. No PowerShell, rode `scripts/configurar-sessao.ps1 -Protocolo soap` (ou `rest`). No Eclipse, cadastre essas variáveis na aba Environment da configuração de execução e do Tomcat.
7. **SOAP:** publique o módulo `servidor` no Tomcat. Ele fica em `http://localhost:8080/restaurante` e o cardápio em `/restaurante/cardapio/index.html?mesa=2`.
8. **Swing:** execute `Janela` (módulo `desktop`).
9. **REST:** execute `RestauranteApplication` (módulo `restaurante-rest-openapi`). Ele fica em `http://localhost:8081` e o Swagger em `/swagger-ui.html`.
10. **Aula 85:** preencha `docs/registro-laboratorio.md` com os seus resultados e prints.

## O que já foi conferido

- Os 86 arquivos batem com o hash de conferência (SHA-256) de cada aula.
- Os módulos `dominio` e `aplicacao` compilam com Java 17.
- Todos os XML, WSDL, XSD e POMs são XML válido, e os módulos declarados nos POMs existem.
- O build Maven completo e os testes **não** foram executados fora da sua máquina, porque precisam baixar dependências. Se aparecer erro no `clean verify`, copie a mensagem da Console.

## Testes que precisam do MySQL

`MySqlLocalTest` só roda se `MYSQL_TEST_URL` apontar para um banco chamado `restaurante_teste` (por exemplo, `jdbc:mysql://localhost:3306/restaurante_teste`), com `MYSQL_TEST_USER` e `MYSQL_TEST_PASSWORD` definidos. Sem isso, ele aparece como **ignorado** (skipped), e a aula 85 pede justamente que você registre isso.
