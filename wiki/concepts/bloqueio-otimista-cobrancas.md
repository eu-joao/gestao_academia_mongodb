---
type: Implementation
title: "Bloqueio otimista de cobranças"
description: "Controle de concorrência na atualização de cobranças por meio de @Version."
status: reviewed
sources:
  - id: cobranca-entity
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/main/java/br/edu/ifpb/academia/entity/Cobranca.java"
    title: "Entidade Cobranca"
  - id: exception-handler
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/main/java/br/edu/ifpb/academia/exception/GlobalExceptionHandler.java"
    title: "Tratamento global de exceções"
  - id: optimistic-locking-test
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/test/java/br/edu/ifpb/academia/exception/CobrancaOptimisticLockingTest.java"
    title: "Testes do bloqueio otimista"
  - id: concorrencia-test
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/test/java/br/edu/ifpb/academia/service/CobrancaConcorrenciaTest.java"
    title: "Teste de atualizações concorrentes"
  - id: conflito-http-test
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/test/java/br/edu/ifpb/academia/controller/CobrancaConflitoHttpTest.java"
    title: "Teste HTTP do conflito de versão"
---

## Objetivo

Evitar que uma atualização de cobrança sobrescreva silenciosamente uma alteração mais recente feita por outra operação.

## Implementação

A entidade `Cobranca` declara o campo `version` do tipo `Long`, anotado com `@Version` e mapeado como não nulo. O provedor JPA utiliza esse campo para identificar atualizações concorrentes: uma operação baseada em uma versão desatualizada pode resultar em uma exceção de bloqueio otimista, em vez de substituir a alteração mais recente.

## Resposta da API

O `GlobalExceptionHandler` trata `jakarta.persistence.OptimisticLockException` e `OptimisticLockingFailureException` do Spring. Quando uma dessas exceções chega ao tratamento global, a API responde com HTTP 409 (Conflict) e orienta o cliente a atualizar os dados e tentar novamente.

## Evidências e limites dos testes

Os testes verificam três partes:

- `CobrancaOptimisticLockingTest`: a existência do campo `version`, seu tipo `Long` e a anotação `@Version`;
- `CobrancaConflitoHttpTest`: pelo caminho HTTP (MockMvc), que um conflito de versão retorna HTTP 409 com a mensagem de erro esperada;
- `CobrancaConcorrenciaTest`: duas transações leem a cobrança na mesma versão; a primeira confirma a atualização e a segunda, com a versão obsoleta, é rejeitada sem sobrescrever a primeira. O estado final mantém a atualização da primeira transação, e a versão avança uma única vez. Há também um teste sequencial com a versão atual, que é confirmada.

**Limite:** o teste de concorrência usa H2, e o teste HTTP usa um serviço mockado. Eles comprovam o comportamento no ambiente de teste, mas não substituem uma validação com o PostgreSQL do Supabase em execução.

## Fontes

- [Cobranca.java](../../src/main/java/br/edu/ifpb/academia/entity/Cobranca.java)
- [GlobalExceptionHandler.java](../../src/main/java/br/edu/ifpb/academia/exception/GlobalExceptionHandler.java)
- [CobrancaOptimisticLockingTest.java](../../src/test/java/br/edu/ifpb/academia/exception/CobrancaOptimisticLockingTest.java)
- [CobrancaConcorrenciaTest.java](../../src/test/java/br/edu/ifpb/academia/service/CobrancaConcorrenciaTest.java)
- [CobrancaConflitoHttpTest.java](../../src/test/java/br/edu/ifpb/academia/controller/CobrancaConflitoHttpTest.java)
