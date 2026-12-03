---
type: Implementation
title: "Cache-aside na consulta de planos"
description: "Uso do Redis para armazenar temporariamente resultados de GET /planos/{id}."
status: draft
sources:
  - id: plano-service
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/main/java/br/edu/ifpb/academia/service/PlanoService.java"
    title: "PlanoService"
---

# Cache-aside na consulta de planos


## Caso de uso

O método de consulta de um plano por identificador utiliza `@Cacheable` no cache `planos`, com a chave baseada no identificador do plano.

## Invalidação

As operações de atualização e exclusão utilizam `@CacheEvict` para invalidar a entrada correspondente e evitar que consultas posteriores dependam de um valor antigo.

## Fluxo resumido

1. A API recebe uma consulta de plano por ID.
2. O Spring verifica a entrada no Redis.
3. Em caso de acerto, o resultado armazenado é reutilizado.
4. Em caso de falta, o método consulta o banco e o resultado é armazenado.
5. Atualizações e exclusões invalidam a entrada relacionada.

## Fonte

- [PlanoService.java](../../src/main/java/br/edu/ifpb/academia/service/PlanoService.java)
