# Disponibilidade e baixa latência em `GET /planos/{id}`

Data: 14/12/2026

O endpoint `GET /planos/{id}` precisa responder rápido e continuar funcionando quando parte da infraestrutura falha. Este documento registra a estratégia adotada, o que já existe no projeto, os riscos observados e a medição feita em execução local com Redis e PostgreSQL reais.

## Por que este endpoint

- É uma leitura pequena, por chave primária, sem efeito colateral.
- Já usa cache-aside, então a latência pode ser reduzida sem mudar o contrato da API.
- É uma leitura de catálogo, com resposta previsível e sem dado pessoal.
- O mesmo padrão serve de modelo para outras leituras de catálogo, como programas de treino e exercícios.

## O que existe hoje

| Camada | Situação | Referência |
|---|---|---|
| Aplicação | Spring Boot 3.5, Java 17, sem configuração de múltiplas instâncias | `pom.xml` |
| Cache | Redis com TTL de 10 minutos, prefixo `academia:`, tempo limite de 2 segundos e valores do cache `planos` serializados em JSON | `application.properties` e `CacheConfig.java` |
| Falha do cache | Erro do Redis é registrado e o fluxo segue para o banco | `src/main/java/br/edu/ifpb/academia/config/CacheConfig.java` |
| Leitura | `@Cacheable` no cache `planos`, com chave pelo `id` | `src/main/java/br/edu/ifpb/academia/service/PlanoService.java` |
| Escrita | `@CacheEvict` ao atualizar e ao excluir | `PlanoService.java` |
| Banco | PostgreSQL no Supabase, acessado por HikariCP com configuração padrão | `DataSourceConfig.java` |
| Teste | Confere acerto de cache, invalidação e leitura com Redis fora | `src/test/java/br/edu/ifpb/academia/service/PlanoCacheTest.java` e `PlanoCacheDegradacaoTest.java` |

### Fluxo de leitura

1. A requisição chega em `GET /planos/{id}`.
2. O Spring procura a chave `academia:planos::<id>` no Redis.
3. Se encontrar, devolve o valor sem consultar o banco.
4. Se não encontrar, consulta o PostgreSQL, monta a resposta e grava no cache por até 10 minutos.
5. Se o Redis falhar, o erro é registrado e a leitura segue para o banco, sem devolver erro ao cliente.
6. Atualizar ou excluir o plano remove a chave, e a próxima leitura busca o dado atual. Se a remoção falhar, a escrita continua confirmada e a entrada expira em até 10 minutos.

## Baixa latência

O que a implementação já faz:

- Evita ida ao banco nas leituras repetidas dentro do TTL.
- Usa chave primária, que é a consulta mais barata.
- Invalida o cache nas escritas, para não servir dado velho.
- Limita o tempo de vida da entrada, o que reduz o impacto de uma invalidação que falhe.
- Devolve um objeto pequeno, com seis campos.

Em 14/12/2026, a latência foi medida com Redis e PostgreSQL reais em execução local. Na mediana, o cache quente foi cerca de 52% mais rápido que o frio nesse ambiente. O resultado não vale para o Supabase remoto sem uma nova medição.

## Disponibilidade

O que já ajuda:

- O PostgreSQL é gerenciado pelo Supabase. A existência de backup e alta disponibilidade depende do plano contratado.
- O cache reduz a carga no banco e permite atender leituras repetidas por até 10 minutos se o banco ficar indisponível, desde que a chave esteja no cache.
- A invalidação nas escritas evita que uma queda do cache deixe dados antigos visíveis por tempo indeterminado.
- Uma falha do Redis não interrompe o endpoint: o erro é registrado e a leitura segue para o banco.
- As operações de cache têm tempo limite de 2 segundos, para não segurar a requisição quando o Redis não responde.

Riscos observados:

- Em 14/12/2026 o projeto Supabase estava pausado e respondeu HTTP 540. Banco e Storage ficaram indisponíveis até a restauração. Isso não atende ao RNF06, que pede funcionamento 24/7 para o controle de catraca.
- Com o Redis fora, todas as leituras vão para o banco. Na medição local, o endpoint respondeu, mas a mediana foi de 4.018,378 ms porque a leitura e a gravação do cache aguardaram os tempos limite de 2 segundos.
- Não há endpoint de saúde para um balanceador ou serviço de monitoramento consultar.
- Não há nova tentativa configurada para o Redis. Uma falha momentânea vira leitura no banco e pode adicionar os tempos limite de leitura e gravação à resposta.
- O repositório não define múltiplas instâncias, balanceador nem réplica de leitura.

## Medição local em 14/12/2026

A medição usou a API compilada, um Redis 7.2.5 real e um PostgreSQL 17.12 real, todos em execução local na mesma máquina (`loopback`). O plano medido foi o `id=1`, semeado pelo `DataInitializer`. Um cliente HTTP com conexão persistente fez cinco pedidos de aquecimento. Depois, mediu 30 pedidos no cenário frio, com a chave removida antes de cada pedido, 50 pedidos no cenário quente e 30 pedidos com o Redis parado.

Antes da correção da serialização, o Redis terminou a medição sem nenhuma chave. A gravação falhava porque o cache padrão usava serialização JDK e `PlanoResponse` não implementa `Serializable`. O `CacheConfig` passou a serializar o cache `planos` em JSON, com cobertura no `CacheConfigTest`. Depois da correção, a chave `academia:planos::1` ficou gravada em JSON, com TTL de 600 segundos.

| Cenário | Pedidos | Mediana | p95 | Média |
|---|---:|---:|---:|---:|
| Frio, sem entrada no cache | 30 | 11,923 ms | 14,152 ms | 12,114 ms |
| Quente, com entrada no cache | 50 | 5,748 ms | 8,854 ms | 6,175 ms |
| Redis parado, leitura no banco | 30 | 4.018,378 ms | 4.020,333 ms | 4.018,384 ms |

Todos os pedidos receberam HTTP 200. No ambiente local, a mediana do cache quente ficou cerca de 52% abaixo da mediana do cache frio. Com o Redis parado, o erro foi registrado e a leitura seguiu para o banco, mas cada pedido aguardou os tempos limite de leitura e gravação do cache. Por isso, a disponibilidade foi mantida com latência alta nesse cenário.

Também foi feita uma única consulta com a entrada quente e o PostgreSQL parado. A resposta foi HTTP 200 em 8,861 ms, sem ida ao banco. Essa consulta comprova o caminho do cache, mas não é uma amostra estatística.

A medição tem limites claros: os serviços estavam na mesma máquina, sem latência de rede; havia um único plano pequeno; não houve concorrência nem carga. Os percentuais não devem ser usados como previsão para o Supabase remoto.

## Estratégias propostas

As propostas estão separadas por custo. Nenhuma delas foi implementada ainda.

### Custo baixo

- Adicionar o Actuator e expor `/actuator/health` com verificações de banco e Redis.
- Registrar métricas de acerto e erro do cache para acompanhar a taxa de uso.

### Custo médio

- Repetir a medição nos serviços remotos e sob carga, registrando o p95 com cache quente e frio.
- Usar réplica de leitura do Supabase para o catálogo, se o plano permitir.
- Criar alerta para projeto pausado e para falha de conexão com o banco.

### Custo estrutural

- Contratar um plano do Supabase sem pausa automática, com backup e alta disponibilidade.
- Executar mais de uma instância da API atrás de um balanceador.
- Definir janela de manutenção e procedimento de recuperação.

## Como validar

O roteiro abaixo foi executado em 14/12/2026 com Redis e PostgreSQL reais em execução local.

1. A API foi iniciada com Redis e banco disponíveis.
2. Foram feitas chamadas repetidas a `GET /planos/{id}`. A primeira consulta gravou a chave no Redis, e as seguintes vieram do cache.
3. A chave foi removida antes de cada pedido do cenário frio e mantida no cenário quente.
4. O Redis foi parado e os pedidos seguintes vieram do banco, com aviso no log e HTTP 200.
5. Com uma entrada no cache, o PostgreSQL foi parado e uma leitura continuou a ser atendida dentro do TTL.
6. Os números e o comportamento foram registrados neste documento e na auditoria.

## Situação

- Estratégia definida e registrada: sim.
- Baixa latência comprovada por teste automatizado: sim, no nível do cache.
- Latência medida com Redis e PostgreSQL reais locais: sim.
- Latência medida nos serviços remotos do Supabase: não.
- Falha do Redis tratada: sim, coberta por teste automatizado e observada na medição.
- Endpoint de saúde: não.
- RNF06 atendido: não, enquanto o projeto puder ser pausado e não houver redundância da aplicação.

As propostas de custo baixo, médio e estrutural seguem como trabalho futuro. Elas não foram implementadas nesta etapa.
