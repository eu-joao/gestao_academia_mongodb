# Auditoria de evidências

Data: 14/12/2026

Esta auditoria compara as afirmações da [checklist](../ATIVIDADES_DA_DISCIPLINA.md) com o repositório e com os serviços externos. Cada afirmação fica em um destes níveis:

- **Verificada no repositório:** confere com código, script ou documento.
- **Verificada em serviço externo:** confere com execução registrada, link ou resposta do serviço.
- **Declarada:** existe apenas no texto, sem evidência reproduzível.
- **Pendente:** ainda precisa ser validada.

## Situação por demanda

| Demanda | Evidência no repositório | Fora do repositório | Situação |
|---|---|---|---|
| Projeto e banco relacional | Projeto e equipe em `docs/MINIMUNDO_V4.md` e `docs/REQUISITOS.md` | Banco PostgreSQL no Supabase, ativo e conferido em 14/12/2026 | Verificada no repositório e no serviço externo |
| RLS | `database/rls.sql` com 10 tabelas, 32 políticas, revogação de privilégios e script idempotente | Script aplicado, Security Advisor sem alertas e testes de acesso executados em 14/12/2026 | Verificada no repositório e no serviço externo |
| MongoDB | `database/mongodb/modelagem.js` cria 8 coleções com validadores, índices e dados de demonstração; decisões em `docs/MODELO_DOCUMENTAL_MONGODB.md` | PR #30 registra execução no contêiner `mongo:8` e no Atlas, executada por João nos dois ambientes | Verificada no repositório; execução não reproduzida nesta auditoria |
| Escalabilidade | Nenhum artefato no repositório | Apresentação no Canva indicada na checklist, feita em conjunto por Jhonata e Samuel | Declarada; depende do link externo |
| Cache-aside | `PlanoService` usa `@Cacheable` e `@CacheEvict`; Redis com TTL de 10 minutos, tempo limite de 2 s e valores em JSON; `CacheConfig` segue para o banco quando o cache falha; `PlanoCacheTest`, `PlanoCacheDegradacaoTest` e `CacheConfigTest` cobrem leitura, invalidação, falha e serialização | Medição local com Redis 7.2.5 e PostgreSQL 17.12 em 14/12/2026; chave gravada em JSON com TTL de 600 s | Verificada no repositório e em execução local; os testes de serviço usam cache em memória e mocks |
| Object Store | `S3Config`, `StorageService` e `POST /alunos/{id}/foto`; `foto_url` recebe a chave do objeto; `StorageServiceTest` cobre envio e falhas | Bucket `meus-arquivos` privado e testado pelo protocolo S3 em 14/12/2026 | Verificada no repositório e no serviço externo |
| ACID/CAP | `Cobranca` tem `@Version`; conflito retorna HTTP 409; testes de anotação, concorrência e HTTP 409; estratégia em `docs/DISPONIBILIDADE_E_LATENCIA.md` | `./mvnw test` com 15 testes aprovados; medição local de latência com Redis e PostgreSQL reais em 14/12/2026 | Bloqueio otimista, falha do Redis e latência local comprovados |
| LLM Wiki | 12 arquivos, incluindo páginas de RLS, MongoDB e escalabilidade; nenhum link relativo quebrado; fontes existentes; registro em `wiki/log.md` | Nenhuma | Cobertura completa; páginas revisadas em 14/12/2026, com status `reviewed` (issue #50) |
| Relatório | Primeira versão em `RELATORIO.md`, com quadro-síntese e os oito laboratórios; papéis confirmados em `papeis-e-fontes.md` | Template recebido de outra equipe | Revisado em 14/12/2026; publicação com a integração do PR de documentação (issue #49) |

## Validação do RLS em 14/12/2026

O projeto Supabase foi restaurado e os testes foram executados pelo MCP, em transações com rollback:

- 10 tabelas com RLS ativo e 32 políticas.
- `anon` recebeu `permission denied` ao tentar ler `aluno`.
- Aluno autenticado viu 1 registro próprio, 1 contrato, 1 cobrança e 1 treino, além do catálogo com 5 planos, 12 programas e 8 exercícios.
- Administrador viu os 11 alunos, 9 contratos, 9 cobranças, 11 treinos e 6 unidades.
- Aluno tentou atualizar o próprio registro e afetou 0 linhas; administrador atualizou 1 linha.
- Privilégios conferem com o script: `anon` sem leitura e sem `TRUNCATE`; `authenticated` com leitura, inserção e atualização conforme os grants, sem exclusão nem `TRUNCATE` em `aluno`.
- Security Advisor sem alertas.

## Validação do S3 em 14/12/2026

Com as chaves S3 atualizadas no `.env`, o cliente S3 do projeto foi executado contra o bucket `meus-arquivos`:

- Listagem funcionou e retornou dois objetos.
- Um objeto temporário em `verificacao/` foi enviado, lido e excluído.
- O conteúdo lido era igual ao enviado e o tamanho conferiu com o cabeçalho do objeto.
- O bucket é privado e tem dois objetos em `fotos-alunos`. Um deles é referenciado pelo `foto_url` de um aluno.
- As chaves anteriores tinham sido rejeitadas com HTTP 403 depois da restauração do projeto e foram substituídas pelo usuário.

## Validação do bloqueio otimista em 14/12/2026

- O `CobrancaConcorrenciaTest` usa H2 e abre duas transações em threads separadas. As duas leem a cobrança na mesma versão; a primeira confirma a atualização e a segunda, com a versão antiga, é rejeitada.
- O estado final mantém a atualização da primeira transação e a versão avança uma única vez.
- O `CobrancaConflitoHttpTest` usa MockMvc e confere que o conflito retorna HTTP 409 com a mensagem de erro esperada.
- O SQL gerado inclui a versão na condição: `where ... and version=?`.
- Como checagem de mutação, o `@Version` foi removido temporariamente e o teste de concorrência falhou, confirmando que ele detecta perda de atualização. A anotação foi restaurada.

## Validação do cache e da latência em 14/12/2026

- A API compilada foi executada com Redis 7.2.5 e PostgreSQL 17.12 reais, em execução local. O plano medido foi o `id=1`.
- Antes da correção, a gravação no cache falhava porque o padrão usava serialização JDK e `PlanoResponse` não implementa `Serializable`. O Redis terminou vazio e os cenários quente e frio ficaram semelhantes.
- O `CacheConfig` passou a serializar o cache `planos` em JSON. Depois da correção, a chave `academia:planos::1` foi gravada em JSON, com TTL de 600 segundos.
- Com 30 pedidos sem entrada, a mediana foi de 11,923 ms (p95 de 14,152 ms). Com 50 pedidos do cache quente, a mediana foi de 5,748 ms (p95 de 8,854 ms).
- Com o Redis parado, 30 pedidos receberam HTTP 200 a partir do banco, com mediana de 4.018,378 ms. O erro foi registrado e a leitura seguiu, mas os tempos limite de leitura e gravação do cache somaram cerca de 4 segundos.
- Com a entrada quente e o PostgreSQL parado, uma consulta retornou HTTP 200 em 8,861 ms.
- Os detalhes, o ambiente e os limites estão em [Disponibilidade e baixa latência](../DISPONIBILIDADE_E_LATENCIA.md). A medição foi local, sem latência de rede, concorrência ou carga.

## Testes automatizados em 14/12/2026

Os testes de concorrência, cache, degradação e Storage estão no PR #52. O teste de serialização do cache foi adicionado com a correção medida em execução local.

- `CobrancaConcorrenciaTest` (2 testes): duas transações concorrentes, versão obsoleta rejeitada e versão atual aceita.
- `CobrancaConflitoHttpTest` (1 teste): conflito retorna HTTP 409.
- `PlanoCacheTest` (2 testes): segunda busca usa cache e atualização invalida a entrada.
- `PlanoCacheDegradacaoTest` (2 testes): com Redis fora, a leitura vem do banco e a escrita continua confirmada.
- `CacheConfigTest` (1 teste): o cache `planos` serializa e lê `PlanoResponse` em JSON.
- `StorageServiceTest` (4 testes): envio com pasta, UUID e extensão, nome sem extensão, arquivo vazio e falha do S3.
- `CobrancaOptimisticLockingTest` (1 teste) e `DataSourceConfigTest` (2 testes) já existiam. O teste por reflexão do HTTP 409 foi removido no PR #52, porque o `CobrancaConflitoHttpTest` já cobre esse comportamento.
- `./mvnw test` passou com 15 testes após a correção da serialização.
- Checagem de mutação do cache: sem `@Cacheable`, o teste da segunda busca falhou; sem o `CacheConfig`, o teste de falha do Redis falhou. As duas configurações foram restauradas.

## Achados

- O projeto Supabase foi restaurado em 14/12/2026 e respondeu aos testes de RLS pelo MCP e ao teste de S3 pelo cliente do projeto.
- O `.env` local ainda aponta para `localhost:5432/gestao_academia`. O banco remoto foi auditado pelo MCP, mas rodar a API localmente exige atualizar essa URI.
- O campo `foto_url` guarda a chave do objeto (`fotos-alunos/<UUID>.<ext>`), não uma URL. O nome do campo sugere outro conteúdo e vale registro na análise de decisões.
- O bloqueio otimista foi comprovado por teste de concorrência. A estratégia de disponibilidade e baixa latência está documentada em `docs/DISPONIBILIDADE_E_LATENCIA.md`; a falha do Redis é tratada em `CacheConfig`, testada e observada na medição local.
- O cache-aside tem testes automatizados com cache em memória e mocks, inclusive para falha do Redis. Eles não sobem um servidor Redis; a medição manual local exerceu o Redis 7.2.5 e o PostgreSQL 17.12 reais.
- A primeira medição expôs uma falha de serialização: sem serializar `PlanoResponse` em JSON, nenhuma chave era gravada no Redis real.
- Os testes de concorrência e de S3 usam H2 e mocks; eles não substituem a validação já feita no Supabase.
- A execução do script MongoDB está registrada no PR #30, mas não foi repetida nesta auditoria.

## Comentários do Notion e do GitHub

O levantamento completo dos comentários está em [Papéis e fontes](papeis-e-fontes.md), que é o documento canônico desse material. Esta auditoria não repete esse levantamento.

A conclusão que vale para a auditoria é a limitação do rastreamento individual no GitHub: os comentários registrados são de uma conta só, sem aprovação de outro integrante. Fora do GitHub, as revisões dos documentos ocorreram em conjunto, presencialmente na faculdade, durante o período em que a equipe usava o Notion, sem gerar comentários dos demais integrantes nas ferramentas. Por isso, os papéis foram confirmados pela equipe e cruzados com o Notion, em vez de depender só do GitHub.

## Próximas verificações

1. Repetir a medição de latência nos serviços remotos e sob carga.
2. Repetir a execução do script MongoDB.
