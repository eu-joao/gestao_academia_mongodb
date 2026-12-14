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
| MongoDB | `database/mongodb/modelagem.js` cria 8 coleções com validadores, índices e dados de demonstração; decisões em `docs/MODELO_DOCUMENTAL_MONGODB.md` | PR #30 registra execução no contêiner `mongo:8` e no Atlas | Verificada no repositório; execução não reproduzida nesta auditoria |
| Escalabilidade | Nenhum artefato no repositório | Apresentação no Canva indicada na checklist | Declarada; depende do link externo |
| Cache-aside | `PlanoService` usa `@Cacheable` e `@CacheEvict`; Redis com TTL de 10 minutos e tempo limite de 2 s; `CacheConfig` segue para o banco quando o cache falha; `PlanoCacheTest` e `PlanoCacheDegradacaoTest` cobrem leitura, invalidação e falha | Nenhuma execução registrada com Redis real | Verificada no repositório; testes usam cache em memória |
| Object Store | `S3Config`, `StorageService` e `POST /alunos/{id}/foto`; `foto_url` recebe a chave do objeto; `StorageServiceTest` cobre envio e falhas | Bucket `meus-arquivos` privado e testado pelo protocolo S3 em 14/12/2026 | Verificada no repositório e no serviço externo |
| ACID/CAP | `Cobranca` tem `@Version`; conflito retorna HTTP 409; testes de anotação, concorrência e HTTP 409; estratégia em `docs/DISPONIBILIDADE_E_LATENCIA.md` | `./mvnw test` executado em 14/12/2026 com 15 testes aprovados | Bloqueio otimista e falha do Redis comprovados; latência real ainda não medida (issue #48) |
| LLM Wiki | 9 arquivos, nenhum link relativo quebrado, fontes existentes e registro de verificação em `wiki/log.md` | Nenhuma | Parcial; faltam páginas de RLS, MongoDB e escalabilidade e as páginas seguem em `draft` (issue #50) |
| Relatório | Primeira versão em `RELATORIO.md`, com quadro-síntese e os oito laboratórios; papéis confirmados em `papeis-e-fontes.md` | Template recebido de outra equipe | Parcial; falta revisar e publicar (issue #49) |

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

## Testes automatizados em 14/12/2026

- `CobrancaConcorrenciaTest` (2 testes): duas transações concorrentes, versão obsoleta rejeitada e versão atual aceita.
- `CobrancaConflitoHttpTest` (1 teste): conflito retorna HTTP 409.
- `PlanoCacheTest` (2 testes): segunda busca usa cache e atualização invalida a entrada.
- `PlanoCacheDegradacaoTest` (2 testes): com Redis fora, a leitura vem do banco e a escrita continua confirmada.
- `StorageServiceTest` (4 testes): envio com pasta, UUID e extensão, nome sem extensão, arquivo vazio e falha do S3.
- `CobrancaOptimisticLockingTest` (2 testes) e `DataSourceConfigTest` (2 testes) já existiam.
- `./mvnw test` passou com 15 testes.
- Checagem de mutação do cache: sem `@Cacheable`, o teste da segunda busca falhou; sem o `CacheConfig`, o teste de falha do Redis falhou. As duas configurações foram restauradas.

## Achados

- O projeto Supabase foi restaurado em 14/12/2026 e respondeu aos testes de RLS pelo MCP e ao teste de S3 pelo cliente do projeto.
- O `.env` local ainda aponta para `localhost:5432/gestao_academia`. O banco remoto foi auditado pelo MCP, mas rodar a API localmente exige atualizar essa URI.
- O campo `foto_url` guarda a chave do objeto (`fotos-alunos/<UUID>.<ext>`), não uma URL. O nome do campo sugere outro conteúdo e vale registro na análise de decisões.
- O bloqueio otimista foi comprovado por teste de concorrência. A estratégia de disponibilidade e baixa latência está documentada em `docs/DISPONIBILIDADE_E_LATENCIA.md`, mas a medição com serviços reais e o tratamento de falha do Redis seguem pendentes.
- O cache-aside tem testes com cache em memória, inclusive para falha do Redis. O Redis real não é exercitado pelos testes.
- Os testes de concorrência e de S3 usam H2 e mocks; eles não substituem a validação já feita no Supabase.
- `./mvnw test` passou com 13 testes.
- A execução do script MongoDB está registrada no PR #30, mas não foi repetida nesta auditoria.

## Próximas verificações

1. Medir a latência com Redis e banco reais (issue #48).
2. Completar a cobertura da LLM Wiki e revisar as páginas em `draft` (issue #50).
3. Confirmar o papel de cada integrante em cada laboratório antes de redigir o relatório (issue #49).
