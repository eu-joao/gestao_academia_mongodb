---
type: Implementation
title: "Bloqueio otimista de cobranças"
description: "Controle de concorrência na atualização de cobranças por meio de @Version."
status: draft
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
---

## Objetivo

Evitar que uma atualização de cobrança sobrescreva silenciosamente uma alteração mais recente feita por outra operação.

## Implementação

A entidade `Cobranca` declara o campo `version` do tipo `Long`, anotado com `@Version` e mapeado como não nulo. O provedor JPA utiliza esse campo para identificar atualizações concorrentes: uma operação baseada em uma versão desatualizada pode resultar em uma exceção de bloqueio otimista, em vez de substituir a alteração mais recente.

## Resposta da API

O `GlobalExceptionHandler` trata `jakarta.persistence.OptimisticLockException` e `OptimisticLockingFailureException` do Spring. Quando uma dessas exceções chega ao tratamento global, a API responde com HTTP 409 (Conflict) e orienta o cliente a atualizar os dados e tentar novamente.

## Evidências e limites dos testes

O teste `CobrancaOptimisticLockingTest` verifica:

- a existência do campo `version`, seu tipo `Long` e a anotação `@Version`;
- o mapeamento das duas exceções para HTTP 409;
- a mensagem retornada pelo método de tratamento.

Esses testes verificam a configuração da entidade e o tratamento da exceção. **Não simulam duas transações concorrentes nem comprovam, por si só, o conflito durante uma atualização real no banco de dados.**

## Fontes

- [Cobranca.java](../../src/main/java/br/edu/ifpb/academia/entity/Cobranca.java)
- [GlobalExceptionHandler.java](../../src/main/java/br/edu/ifpb/academia/exception/GlobalExceptionHandler.java)
- [CobrancaOptimisticLockingTest.java](../../src/test/java/br/edu/ifpb/academia/exception/CobrancaOptimisticLockingTest.java)
