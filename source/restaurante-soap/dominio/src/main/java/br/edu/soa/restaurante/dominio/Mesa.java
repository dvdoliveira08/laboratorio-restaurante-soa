package br.edu.soa.restaurante.dominio;

// Record: reúne os dados de uma mesa e gera construtor e acessores.
public record Mesa(
    // Identificação técnica do registro.
    long id,
    // Número da mesa mostrado aos funcionários.
    int numero,
    // Usa o enum LIVRE/OCUPADA criado na aula 13.
    SituacaoMesa situacao
) {}
