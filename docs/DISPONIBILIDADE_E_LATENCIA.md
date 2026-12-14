# Disponibilidade e baixa latência em `GET /planos/{id}`

Data: 14/12/2026

O endpoint `GET /planos/{id}` precisa responder rápido e continuar funcionando quando parte da infraestrutura falha. Este documento registra a estratégia adotada, o que já existe no projeto, os riscos observados e o que ainda precisa ser validado.

## Por que este endpoint

- É uma leitura pequena, por chave primária, sem efeito colateral.
- Já usa cache-aside, então a latência pode ser reduzida sem mudar o contrato da API.
- É uma leitura de catálogo, com resposta previsível e sem dado pessoal.
- O mesmo padrão serve de modelo para outras leituras de catálogo, como programas de treino e exercícios.

## O que existe hoje

| Camada | Situação | Referência |
|---|---|---|
| Aplicação | Spring Boot 3.5, Java 17, sem configuração de múltiplas instâncias | `pom.xml` |
| Cache | Redis com TTL de 10 minutos, prefixo `academia:` e tempo limite de 2 segundos | `src/main/resources/application.properties` |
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

O que ainda não foi medido: a latência real com Redis e PostgreSQL remotos. Sem essa medição, este documento não afirma ganho percentual.

## Disponibilidade

O que já ajuda:

- O PostgreSQL é gerenciado pelo Supabase. A existência de backup e alta disponibilidade depende do plano contratado.
- O cache reduz a carga no banco e permite atender leituras repetidas por até 10 minutos se o banco ficar indisponível, desde que a chave esteja no cache.
- A invalidação nas escritas evita que uma queda do cache deixe dados antigos visíveis por tempo indeterminado.
- Uma falha do Redis não interrompe o endpoint: o erro é registrado e a leitura segue para o banco.
- As operações de cache têm tempo limite de 2 segundos, para não segurar a requisição quando o Redis não responde.

Riscos observados:

- Em 14/12/2026 o projeto Supabase estava pausado e respondeu HTTP 540. Banco e Storage ficaram indisponíveis até a restauração. Isso não atende ao RNF06, que pede funcionamento 24/7 para o controle de catraca.
- Com o Redis fora, todas as leituras vão para o banco. O endpoint responde, mas perde a proteção de carga.
- Não há endpoint de saúde para um balanceador ou serviço de monitoramento consultar.
- Não há nova tentativa configurada para o Redis. Uma falha momentânea vira leitura no banco.
- O repositório não define múltiplas instâncias, balanceador nem réplica de leitura.

## Estratégias propostas

As propostas estão separadas por custo. Nenhuma delas foi implementada ainda.

### Custo baixo

- Adicionar o Actuator e expor `/actuator/health` com verificações de banco e Redis.
- Registrar métricas de acerto e erro do cache para acompanhar a taxa de uso.

### Custo médio

- Medir latência com teste de carga e registrar o p95 com cache quente e frio.
- Usar réplica de leitura do Supabase para o catálogo, se o plano permitir.
- Criar alerta para projeto pausado e para falha de conexão com o banco.

### Custo estrutural

- Contratar um plano do Supabase sem pausa automática, com backup e alta disponibilidade.
- Executar mais de uma instância da API atrás de um balanceador.
- Definir janela de manutenção e procedimento de recuperação.

## Como validar

O roteiro abaixo precisa de Redis e da API em execução. Ele ainda não foi executado.

1. Subir a API com Redis e banco disponíveis.
2. Fazer duas chamadas seguidas a `GET /planos/{id}` e medir cada uma. A primeira tende a ser mais lenta; a segunda deve vir do cache.
3. Limpar a chave no Redis e medir de novo para comparar cache quente e frio.
4. Parar o Redis e repetir a chamada. O esperado é a resposta vir do banco, com um aviso no log.
5. Com uma entrada no cache, simular indisponibilidade do banco e confirmar que a leitura continua sendo atendida dentro do TTL.
6. Registrar os números e o comportamento em `docs/relatorio/auditoria-evidencias.md`.

## Situação

- Estratégia definida e registrada: sim.
- Baixa latência comprovada por teste automatizado: sim, no nível do cache.
- Latência medida com serviços reais: não.
- Falha do Redis tratada: sim, coberta por teste automatizado.
- Endpoint de saúde: não.
- RNF06 atendido: não, enquanto o projeto puder ser pausado e não houver redundância da aplicação.

As pendências estão na issue #48.
