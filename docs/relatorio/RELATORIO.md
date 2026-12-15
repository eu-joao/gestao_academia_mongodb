# Relatório dos laboratórios de Banco de Dados II

**Projeto:** Sistema de Gestão de Academia
**Disciplina:** Banco de Dados II
**Equipe:** Jhonata Leonardo da Silva, João Augusto Silva de Araújo, Miguel Rodrigo da Silva Normando e Samuel Cláudio Duarte Lima
**Data:** 14/12/2026

## Sumário

1. [Introdução](#1-introdução)
2. [Quadro-síntese](#2-quadro-síntese)
3. [Papéis e método de trabalho](#3-papéis-e-método-de-trabalho)
4. [Laboratórios](#4-laboratórios)
5. [Considerações finais](#5-considerações-finais)
6. [Referências](#6-referências)

## 1. Introdução

Este relatório descreve as oito atividades pedidas pelo professor ao longo da disciplina e as decisões tomadas em cada uma. Para cada laboratório, o texto apresenta o que foi entregue, onde estão os artefatos, por que as escolhas foram feitas e qual foi a participação de cada integrante.

O projeto é uma API de gestão de academia em Java 17 e Spring Boot. Ela usa PostgreSQL no Supabase, Redis para cache e Supabase Storage pelo protocolo S3. A modelagem documental foi feita em MongoDB.

As afirmações abaixo seguem três níveis de evidência:

- **Verificada no repositório:** confere com código, script ou documento versionado.
- **Verificada em serviço externo:** confere com execução registrada ou consulta ao serviço.
- **Declarada:** existe apenas em texto, sem evidência reproduzível.

A auditoria completa está em [Auditoria de evidências](auditoria-evidencias.md).

## 2. Quadro-síntese

| # | Laboratório | Entrega principal | Evidência | Situação |
|---|---|---|---|---|
| 1 | Projeto, equipe e banco relacional | Sistema definido e modelado em PostgreSQL | `docs/MINIMUNDO_V4.md`, `docs/REQUISITOS.md`, `docs/DIAGRAMAS.md` | Concluído |
| 2 | RLS no Supabase | 10 tabelas com RLS, 32 políticas e privilégios restritos | `database/rls.sql`, PR #25 | Concluído e testado em 14/12/2026 |
| 3 | Modelagem MongoDB | 8 coleções com validadores, índices e dados de demonstração | `database/mongodb/modelagem.js`, `docs/MODELO_DOCUMENTAL_MONGODB.md`, PR #30 | Concluído; execução não repetida nesta auditoria |
| 4 | Escalabilidade | Pesquisa e apresentação | Apresentação no Canva | Concluído; artefato fora do repositório |
| 5 | Cache-aside com Redis | Cache em `GET /planos/{id}` com invalidação | `PlanoService.java`, `PlanoCacheTest`, `PlanoCacheDegradacaoTest` | Concluído |
| 6 | Object Store com S3 | Upload de foto para bucket privado | `S3Config.java`, `StorageService.java`, PR #32 | Concluído e validado em 14/12/2026 |
| 7 | ACID e CAP | Bloqueio otimista e estratégia de disponibilidade | PR #41, testes de concorrência, `docs/DISPONIBILIDADE_E_LATENCIA.md` | Concluído; latência medida localmente |
| 8 | LLM Wiki | Wiki com nove conceitos do projeto | `wiki/`, PRs #42 e #43 | Concluído; páginas revisadas |

## 3. Papéis e método de trabalho

A divisão abaixo combina os registros do Git, dos pull requests e do Notion com a confirmação da equipe.

| Integrante | Conta no GitHub | Rastreamento | Laboratórios | Situação |
|---|---|---|---|---|
| João Augusto Silva de Araújo | `eu-joao` | Tarefas no Notion e PRs das entregas | 1, 2, 3, 5, 6, 7, 8 e organização geral | Confirmado |
| Jhonata Leonardo da Silva | `Jhonata-07` | PR #32 e tarefas no Notion | 4, 5 e 6 | Confirmado |
| Samuel Cláudio Duarte Lima | `SamDuarte81` | Commits de documentação e tarefas no Notion | 1 e 4 | Confirmado |
| Miguel Rodrigo da Silva Normando | Não identificada | Reuniões presenciais desde o DAW II e tarefa de RLS no Notion | Nenhum | Integrou a equipe, mas faleceu antes da entrega |

Miguel integrou a equipe e participou das reuniões presenciais nos dias de aula, desde o projeto na disciplina de Desenvolvimento de Aplicações Web II. Ele faleceu antes da conclusão das atividades. Não há artefato dele no repositório, e nenhum laboratório é atribuído a ele neste relatório. A tarefa de RLS no Notion era originalmente dele; depois que ele saiu do projeto, João assumiu a tarefa e executou a entrega.

As revisões do período em que a equipe usava o Notion também ocorreram em conjunto, presencialmente na faculdade, com discussão dos documentos. Por isso, parte da revisão não ficou registrada no GitHub, onde os comentários são só de João.

Os detalhes de fontes, comentários e limitações do rastreamento estão em [Papéis e fontes](papeis-e-fontes.md). Este relatório mantém aqui só o quadro-síntese acima, porque ele responde ao papel de cada integrante em cada laboratório.

### 3.1 Linha do tempo

| Data | Marco | Referência |
|---|---|---|
| 23/10/2026 | Diretrizes de contribuição | PR #13 |
| 05/11/2026 | RLS e modelagem MongoDB propostos | PRs #25 e #30 |
| 25/11/2026 | Object Store com S3 integrado | PR #32 |
| 28/11/2026 | Validação Maven centralizada no CI | PR #28 |
| 03/12/2026 | RLS integrado, bloqueio otimista e wiki criada | PRs #25, #41 e #42 |
| 03/12/2026 | Modelagem MongoDB pausada para preservar o minimundo | Comentário no PR #30 |
| 04/12/2026 | Validação da atualização da wiki | PR #43 |
| 05/12/2026 | Checklist da disciplina e MongoDB integrado | PRs #37 e #30 |
| 14/12/2026 | Auditoria de evidências, testes novos e relatório | PRs #51, #52, #53 e #54 |

As datas indicam a abertura do pull request ou a integração na `main`, conforme o caso. Os PRs #19, #20, #26 e #29 foram fechados sem integração e não entram na linha do tempo.

## 4. Laboratórios

### 4.1 Projeto, equipe e banco de dados relacional

**O que foi entregue.** O minimundo, os requisitos e os diagramas definem o sistema de gestão de academia, com alunos, planos, contratos, cobranças, treinos e controle de acesso. O banco relacional roda no PostgreSQL do Supabase.

**Decisões e justificativa.** A base é centralizada para todas as unidades, como pede o RNF03. O modelo separa catálogo, vínculos e registros financeiros. O controle de acesso usa contrato ativo e cobrança em atraso, com carência de dois dias, conforme o minimundo. A conversão dos diagramas para Mermaid e a configuração do Codespaces foram avaliadas nos PRs #19 e #29, mas foram fechadas sem integração por serem opcionais e não exigidas pela disciplina. Os diagramas originais do BRModelo seguiram como referência.

**Evidências.** `docs/MINIMUNDO_V4.md`, `docs/REQUISITOS.md`, `docs/DIAGRAMAS.md`, `docs/DIAGRAMA_CONCEITUAL.png` e `docs/MODELO_LOGICO.png`.

**Papel da equipe.** O projeto vem da disciplina de Desenvolvimento de Aplicações Web II, feita com Samuel. Nela, Samuel ajudou na modelagem do banco de dados e na estruturação dos treinos, e João fazia os diagramas com ele. Nesta disciplina, Samuel participou da documentação, e João organizou o repositório e os documentos.

**Situação.** Concluído.

### 4.2 Row Level Security no Supabase

**O que foi entregue.** O script `database/rls.sql` ativa RLS em 10 tabelas, cria 32 políticas e remove privilégios amplos de `anon`, `authenticated` e `public`.

**Decisões e justificativa.** As políticas separam administrador, aluno e acesso anônimo. O aluno vê apenas os próprios dados e o catálogo. O administrador vê todos os registros. O script é idempotente para poder ser reaplicado. As políticas valem para a Data API/PostgREST. A API Spring conecta como `postgres`, que ignora o RLS, então essa proteção não se aplica às consultas feitas pela aplicação.

**Evidências.** `database/rls.sql` e PR #25. Em 14/12/2026, os acessos foram testados no projeto ativo: `anon` recebeu `permission denied`; o aluno viu 1 aluno, 1 contrato, 1 cobrança e 1 treino; o administrador viu 11 alunos, 9 contratos, 9 cobranças, 11 treinos e 6 unidades. O aluno não conseguiu atualizar o próprio registro e o administrador conseguiu. O Security Advisor não retornou alertas. O comentário de reteste no PR #25 registrou ainda a revogação do `TRUNCATE` para a Data API, a reexecução do script sem erro e a manutenção das contagens de registros. Os testes de autorização usaram claims JWT simuladas no PostgreSQL, não sessões reais pela Data API.

**Papel da equipe.** A tarefa era originalmente de Miguel. Depois que ele saiu do projeto, João assumiu: script e PR por João.

**Situação.** Concluído e validado no serviço externo.

### 4.3 Modelagem documental em MongoDB

**O que foi entregue.** O script `database/mongodb/modelagem.js` cria 8 coleções com validação `$jsonSchema`, índices únicos e dados de demonstração. As decisões estão em `docs/MODELO_DOCUMENTAL_MONGODB.md`.

**Decisões e justificativa.** A modelagem agrupa os dados conforme a leitura predominante, usa validação no banco para impedir documento incompleto e índices únicos para CPF e e-mail. Essa escolha reduz junções e mantém regras perto do dado.

**Evidências.** `database/mongodb/modelagem.js`, `docs/MODELO_DOCUMENTAL_MONGODB.md` e PR #30. O PR registra execução em contêiner `mongo:8` no Codespaces e no MongoDB Atlas, com rejeição de documento inválido e de duplicidade. Um comentário de 03/12/2026 pausou a proposta para preservar o minimundo; o PR foi integrado em 05/12/2026.

**Papel da equipe.** Modelagem e PR por João. João executou o script nos dois ambientes: no contêiner `mongo:8` do Codespaces e no MongoDB Atlas.

**Situação.** Concluído no repositório. A execução não foi repetida nesta auditoria.

### 4.4 Escalabilidade de banco de dados

**O que foi entregue.** Pesquisa sobre escalabilidade, entregue como apresentação.

**Decisões e justificativa.** O conteúdo relaciona o crescimento de dados e de acessos com as estratégias de réplica, particionamento e distribuição. A apresentação está fora do repositório.

**Evidências.** [Apresentação no Canva](https://www.canva.com/d/dwwJnNHuj0_t91t).

**Papel da equipe.** Pesquisa e apresentação feitas em conjunto por Samuel e Jhonata, conforme confirmado pela equipe e registrado na tarefa do Notion.

**Situação.** Concluído. O artefato não está versionado, então a auditoria não consegue conferir o conteúdo.

### 4.5 Cache-aside com Redis e Spring Boot

**O que foi entregue.** `GET /planos/{id}` usa `@Cacheable` no cache `planos`, com TTL de 10 minutos. Atualizar ou excluir remove a entrada com `@CacheEvict`.

**Decisões e justificativa.** A leitura por chave primária é pequena e repetida, então o cache reduz ida ao banco sem mudar o contrato da API. O TTL limita dados desatualizados. Desde 14/12/2026, uma falha do Redis é registrada e a leitura segue para o banco, com tempo limite de 2 segundos, para não derrubar o endpoint. A medição local mostrou ainda que a resposta precisa ser serializada em JSON: a serialização JDK padrão falhava porque `PlanoResponse` não é serializável pelo Java.

**Evidências.** `PlanoService.java`, `CacheConfig.java`, `application.properties`, `PlanoCacheTest`, `PlanoCacheDegradacaoTest` e `CacheConfigTest`. Na tarefa do Notion, Jhonata registrou a conclusão e a remoção da pasta `target` do versionamento. Em 14/12/2026, a medição com Redis 7.2.5 e PostgreSQL 17.12 reais, em execução local, encontrou mediana de 5,748 ms no cache quente e 11,923 ms sem entrada.

**Papel da equipe.** Implementação inicial por Jhonata no commit `fc158aa`. João fez correções na estrutura do que foi implementado e ajustes posteriores, como a serialização do cache em JSON e a leitura pelo banco quando o Redis falha, em 14/12/2026.

**Situação.** Concluído. A latência foi medida em execução local; a medição remota e sob carga segue como trabalho futuro.

### 4.6 Object Store com protocolo S3

**O que foi entregue.** `POST /alunos/{id}/foto` envia a imagem para o bucket privado `meus-arquivos` e grava a chave do objeto em `aluno.foto_url`.

**Decisões e justificativa.** O cliente S3 usa `forcePathStyle`, necessário no Supabase. A chave mistura pasta, UUID e extensão, o que evita colisão e não expõe o nome original. O bucket é privado. O nome do campo `foto_url` não corresponde ao conteúdo, que é uma chave, e isso vale como ponto de atenção. Depois do merge do PR #32, identificou-se que credenciais do Storage haviam sido publicadas em `application.properties`. O PR #36 removeu os valores do arquivo versionado e passou a usar variáveis de ambiente. Como os valores ficaram no histórico do Git, a remoção não substitui a rotação das chaves; na auditoria de 14/12/2026, as chaves antigas já não eram aceitas e haviam sido substituídas.

**Evidências.** `S3Config.java`, `StorageService.java`, `AlunoController.java`, PR #32, PR #36 e `StorageServiceTest`. Em 14/12/2026, o cliente S3 do projeto listou, enviou, leu e excluiu um objeto temporário. O bucket tem dois objetos em `fotos-alunos`, e um deles corresponde ao `foto_url` de um aluno.

**Papel da equipe.** Implementação por Jhonata no PR #32. Correção das credenciais expostas e migração para variáveis de ambiente por João no PR #36.

**Situação.** Concluído e validado no serviço externo.

### 4.7 ACID, CAP e disponibilidade

**O que foi entregue.** `Cobranca` usa bloqueio otimista com `@Version`. Um conflito de versão retorna HTTP 409. A estratégia de disponibilidade e baixa latência está em `docs/DISPONIBILIDADE_E_LATENCIA.md`.

**Decisões e justificativa.** O bloqueio otimista evita perda de atualização sem manter lock no banco. A resposta 409 orienta o cliente a recarregar o registro. Para disponibilidade, a leitura de planos usa cache e continua no banco quando o Redis falha. O documento também registra os riscos: projeto Supabase que pode ser pausado, ausência de endpoint de saúde e falta de redundância.

**Evidências.** PR #41, `CobrancaConcorrenciaTest`, `CobrancaConflitoHttpTest` e `docs/DISPONIBILIDADE_E_LATENCIA.md`. O teste de concorrência abre duas transações, confirma a primeira atualização e rejeita a segunda com versão obsoleta. `./mvnw test` passou com 15 testes após a correção da serialização do cache. Em 14/12/2026, o endpoint foi medido com Redis e PostgreSQL reais em execução local: cache quente com mediana de 5,748 ms, cache frio com mediana de 11,923 ms e Redis parado com mediana de 4.018,378 ms a partir do banco.

**Papel da equipe.** Implementação por João. Testes e documento produzidos nesta auditoria.

**Situação.** Bloqueio otimista comprovado e latência local medida. O RNF06 segue não atendido pela ausência de redundância e pela possibilidade de pausa do projeto Supabase.

### 4.8 LLM Wiki

**O que foi entregue.** A wiki em `wiki/` segue o padrão OKF, com índice, conceitos, fontes e histórico de operações. As operações de consulta, verificação e ingestão estão descritas em `wiki/AGENTS.md`.

**Decisões e justificativa.** Cada conceito cita as fontes do repositório e registra data. O histórico permite auditar quando uma página foi criada ou verificada. As páginas ficaram em `draft` até a revisão de 14/12/2026, quando passaram a `reviewed`.

**Evidências.** `wiki/index.md`, `wiki/log.md`, os nove conceitos em `wiki/concepts/` e os PRs #42 e #43. Em 14/12/2026, a verificação conferiu os arquivos existentes, sem link relativo quebrado e com todas as fontes presentes. As páginas de RLS, MongoDB e escalabilidade foram criadas depois dessa verificação. Ainda em 14/12/2026, as nove páginas foram revisadas contra o código, os documentos e os scripts, com as correções registradas no histórico da wiki.

**Papel da equipe.** Estrutura e PRs por João.

**Situação.** Concluído quanto à cobertura e à revisão. As páginas estão com status `reviewed`.

## 5. Considerações finais

O projeto tem evidência para as oito demandas. As lacunas estão registradas em vez de escondidas:

- a latência do cache foi medida em execução local, sem rede, concorrência ou carga;
- a execução do script MongoDB não foi repetida nesta auditoria;
- o projeto Supabase pode ser pausado, o que não atende ao RNF06;
- Miguel faleceu antes da entrega e não tem laboratório atribuído.

Os testes automatizados somam 15 e cobrem bloqueio otimista, resposta 409, cache, serialização, falha do Redis e envio ao Storage. RLS e S3 também foram verificados nos serviços reais em 14/12/2026.

## 6. Referências

- [Demandas do professor](../DEMANDAS_DO_PROFESSOR.md)
- [Checklist de atividades](../ATIVIDADES_DA_DISCIPLINA.md)
- [Auditoria de evidências](auditoria-evidencias.md)
- [Papéis e fontes](papeis-e-fontes.md)
- [Disponibilidade e latência](../DISPONIBILIDADE_E_LATENCIA.md)
- [Modelo documental MongoDB](../MODELO_DOCUMENTAL_MONGODB.md)
- PRs [#25](https://github.com/eu-joao/gestao_academia_mongodb/pull/25), [#30](https://github.com/eu-joao/gestao_academia_mongodb/pull/30), [#32](https://github.com/eu-joao/gestao_academia_mongodb/pull/32), [#41](https://github.com/eu-joao/gestao_academia_mongodb/pull/41), [#42](https://github.com/eu-joao/gestao_academia_mongodb/pull/42) e [#43](https://github.com/eu-joao/gestao_academia_mongodb/pull/43)
