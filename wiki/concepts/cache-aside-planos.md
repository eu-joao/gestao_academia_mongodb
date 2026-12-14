---
type: Implementation
title: "Cache-aside na consulta de planos"
description: "Uso do Redis para armazenar temporariamente resultados de GET /planos/{id}."
status: reviewed
sources:
  - id: plano-service
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/main/java/br/edu/ifpb/academia/service/PlanoService.java"
    title: "PlanoService"
  - id: cache-config
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/main/java/br/edu/ifpb/academia/config/CacheConfig.java"
    title: "Configuração do cache de planos"
  - id: disponibilidade
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/docs/DISPONIBILIDADE_E_LATENCIA.md"
    title: "Disponibilidade e baixa latência"
---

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

## Serialização

A serialização JDK padrão do Redis falhava ao gravar `PlanoResponse`, porque esse registro não implementa `Serializable`. O `CacheConfig` passou a serializar os valores do cache `planos` em JSON, e o `CacheConfigTest` cobre a ida e a volta do objeto. Em 14/12/2026, a medição local com Redis e PostgreSQL reais encontrou medianas de 5,748 ms com cache quente e 11,923 ms sem entrada. Com o Redis parado, a mediana foi de 4.018,378 ms a partir do banco. O ambiente era local, sem latência de rede, concorrência ou carga; os detalhes estão no documento de disponibilidade.

## Falha do Redis

`CacheConfig` trata os erros de leitura, gravação, invalidação e limpeza do cache. Cada falha é registrada com a exceção completa e o fluxo segue: a leitura consulta o banco, e a escrita continua confirmada mesmo se a invalidação falhar. As operações de Redis têm tempo limite de 2 segundos em `application.properties`.

## Fontes

- [PlanoService.java](../../src/main/java/br/edu/ifpb/academia/service/PlanoService.java)
- [CacheConfig.java](../../src/main/java/br/edu/ifpb/academia/config/CacheConfig.java)
- [Disponibilidade e baixa latência](../../docs/DISPONIBILIDADE_E_LATENCIA.md)
