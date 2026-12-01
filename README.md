# Laboratório Restaurante SOA

Trabalho final da disciplina de SOA do curso de Sistemas para Internet (Fatec São Roque).

O projeto é um sistema de restaurante feito seguindo as 85 aulas do laboratório do professor. A ideia é ter as mesmas regras de negócio (mesas, categorias, produtos e pedidos) disponíveis de dois jeitos: como serviço **SOAP**, rodando no Tomcat, e como API **REST**, feita com Spring Boot. Também tem telas em Swing para o administrador e o garçom, e um cardápio web que o cliente abre pelo QR code da mesa.

## O que tem no projeto

- `source/restaurante-soap`: parte SOAP, dividida em módulos (domínio, aplicação, infraestrutura, contrato, servidor e desktop)
- `source/restaurante-rest-openapi`: parte REST com Spring Boot e Swagger
- `cardapio-web`: página do cardápio (HTML, CSS e JavaScript)
- `banco`: script para criar os bancos no MySQL
- `docs/registro-laboratorio.md`: registro do que eu executei, dos testes e dos problemas que encontrei
- `testes`: exemplos de requisições REST e SOAP

## Como eu rodei

Usei o Eclipse com JDK 17, Maven, o XAMPP para o banco de dados e o Tomcat 10.1.

1. Criei os bancos `restaurante_soap` e `restaurante_rest` e o usuário `restaurante` pelo phpMyAdmin, usando o script da pasta `banco`.
2. Importei o projeto no Eclipse (Import > Existing Maven Projects).
3. Rodei o Maven com `clean verify`. Os 9 módulos compilaram e, dos 34 testes, 33 passaram e 1 ficou ignorado (o que depende de um banco de teste separado).
4. Configurei no Tomcat as variáveis de ambiente com a conexão do banco e as senhas do admin e do garçom. As senhas não ficam no código.
5. Subi o servidor SOAP no Tomcat. As tabelas foram criadas sozinhas pelo Flyway.
6. Pelas telas Swing, cadastrei uma mesa, uma categoria e um produto, abri um pedido, adicionei itens e fechei a conta.

Endereços com o sistema rodando:
- SOAP: http://localhost:8080/restaurante/soap/mesas?wsdl
- Cardápio: http://localhost:8080/restaurante/cardapio/index.html?mesa=1
- REST (Swagger): http://localhost:8081/swagger-ui.html

## Problemas que tive

- **Erro "No suitable driver found" ao subir no Tomcat:** o Tomcat não estava achando o driver do MySQL. Resolvi carregando o driver manualmente na classe `Banco.java`.
- **Falha ao publicar no Tomcat depois de rodar o Maven:** o `clean` apagava arquivos que o Eclipse usa. Resolvi com Maven > Update Project e Clean no servidor.
- **Senha recusada:** o sistema exige senhas com pelo menos 12 caracteres e diferentes para admin e garçom.

Os detalhes estão no `docs/registro-laboratorio.md`.

## Autor

Deivide Oliveira
