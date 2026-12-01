# Diagrama de Componentes — Restaurante SOA

```mermaid
flowchart LR
    subgraph SOAP["Versão SOAP - localhost:8080/restaurante"]
        A["Administração / Swing"] -->|SOAP/XML| S["Serviços SOAP / Tomcat 10.1 + Metro"]
        G["Garçom / Swing: registra pedidos"] -->|SOAP/XML| S
        WS["Celular: cardápio SOAP"] -->|HTTP/JSON público| B["BFF Servlet no Tomcat"]
        S --> US["Casos de uso / aplicação SOAP"]
        B --> US
        US --> DS["Domínio puro Java 17"]
        US --> PS["Porta Repositório / Sessão"]
        JS["JDBC + Flyway da versão SOAP"] -. implementa .-> PS
        JS --> DBS[("MySQL: restaurante_soap")]
    end

    subgraph REST["Versão REST - localhost:8081"]
        T["Swagger UI / cliente HTTP: testes de pedidos"] -->|HTTP/JSON autenticado| R["Spring Boot REST"]
        WR["Celular: cardápio REST"] -->|HTTP/JSON público| R
        R --> UR["Casos de uso / aplicação REST"]
        UR --> DR["Domínio puro Java 17"]
        UR --> PR["Porta Repositório / Sessão"]
        JR["JDBC + Flyway da versão REST"] -. implementa .-> PR
        JR --> DBR[("MySQL: restaurante_rest")]
    end
```
