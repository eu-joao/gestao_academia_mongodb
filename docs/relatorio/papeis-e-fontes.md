# Papéis e fontes

Data: 14/12/2026

Este documento reúne o que os registros mostram sobre a participação de cada integrante e o que a equipe confirmou depois da primeira versão.

## Fontes consultadas

- Histórico do Git no repositório local.
- Pull requests do GitHub, incluindo abertos e fechados.
- Tarefas do Notion em "Banco de Dados II / Arquivo / Controle de tarefas".
- Documentos de composição da equipe em `docs/MINIMUNDO_V4.md` e `docs/REQUISITOS.md`.
- Comentários das páginas do Notion.
- Confirmação da equipe em 14/12/2026.

## Resumo por integrante

| Integrante | GitHub | Commits | Pull requests | Tarefas no Notion |
|---|---|---|---|---|
| Jhonata Leonardo da Silva | `Jhonata-07` | 4 | 1 (PR #32) | Escalabilidade e envio do minimundo |
| João Augusto Silva de Araújo | `eu-joao` | 104 | 21 | Maioria das tarefas |
| Miguel Rodrigo da Silva Normando | Não identificada | 0 | 0 | Nenhuma |
| Samuel Cláudio Duarte Lima | `SamDuarte81` | 7 | 0 | Escalabilidade e organização da documentação |

Os números de commits incluem o histórico completo e não separam autoria de revisão.

Miguel integrou a equipe, mas faleceu antes da conclusão das atividades. Por isso não há registro de participação dele no repositório, no Notion ou no GitHub, e nenhum laboratório é atribuído a ele.

## Commits que ajudam a separar o trabalho

| Commit | Autor | Assunto | Laboratório |
|---|---|---|---|
| `fc158aa` | Jhonata | Adiciona cache-aside com Redis no `PlanoService` | 5 |
| `3c4ec7b` | Jhonata | Implementa Object Store com Supabase S3 | 6 |
| `654b1a0` | Samuel | Upload de arquivos de documentação | 1 |
| `af80b19` | Samuel | Atualiza `MINIMUNDO_V4.md` | 1 |
| `a4fbcb2` | Samuel | Cria pasta `docs` | 1 |
| `4c22766` | GhostPython297 | Migração do repositório antigo | 1 |

A conta `GhostPython297` usa o mesmo e-mail de `eu-joao` e aparece uma única vez. A equipe confirmou que a conta é de João.

## Pull requests por autor

| Autor | Quantidade | PRs |
|---|---|---|
| `eu-joao` | 21 | #13 a #47, com exceção do #32 |
| `Jhonata-07` | 1 | #32 |

Os PRs #13 a #47 incluem documentação, RLS, MongoDB, cache, bloqueio otimista e wiki. O PR #32 trata do Object Store.

A revisão era feita por quem publicava o pull request ou por um colega quando solicitado. As revisões registradas no GitHub são comentários de João (`eu-joao`), sem aprovação de outro integrante.

## Tarefas do Notion

O acervo tem 16 tarefas. As mais ligadas aos laboratórios:

| Tarefa | Status | Responsável |
|---|---|---|
| Ativar Row Level Security no Supabase | Não iniciado | Identificador sem nome acessível |
| Refazer a modelagem do banco antigo em MongoDB | Não iniciado | João |
| Cache Aside com Redis e Spring Boot | Feito | Sem responsável |
| Pesquisa sobre escalabilidade | Feito | Jhonata e Samuel |
| Migrar banco de dados do Neon para o Supabase | Feito | João |
| Enviar minimundo para o professor | Feito | Jhonata |
| Remover arquivo readme da pasta docs no GitHub | Feito | Samuel |

O status do Notion está atrasado em relação ao repositório: RLS e MongoDB aparecem como não iniciados, mas já foram entregues e testados. Por isso, o Notion serve como pista de divisão de trabalho, não como prova de conclusão.

### Como os responsáveis foram identificados

O Notion devolve identificadores de usuário sem nome para quem não é o dono do workspace. O mapeamento abaixo compara as tarefas com os commits do repositório:

- **João** é o único usuário com nome visível no workspace e aparece como responsável pela modelagem MongoDB, pela migração para o Supabase e pela organização do repositório.
- **Samuel** é responsável por "Remover arquivo readme da pasta docs", e o commit `dbf86b6`, que apaga `docs/README.md`, é dele.
- **Jhonata** fica com o identificador restante da pesquisa de escalabilidade e com o envio do minimundo. O comentário dele na tarefa de cache traz o e-mail acadêmico e confirma o mesmo identificador.

## Comentários do Notion

As páginas ligadas à disciplina têm cinco discussões abertas. Nenhuma foi resolvida, e o acervo está arquivado em modo somente leitura desde 27/10/2026.

| Página ou tarefa | Data | Autor | Conteúdo útil |
|---|---|---|---|
| Cache Aside com Redis | 14/10/2026 | Jhonata | Concluiu a tarefa e removeu a pasta `target` do versionamento, enviada por engano por ele |
| Refazer a modelagem em MongoDB | 21/09/2026 | João | Ainda ia estudar o assunto e marcou prazo para o fim de semana seguinte |
| Mover documentação para o Notion | 21/09/2026 | João | Pediu que alguém da equipe revisasse a documentação transferida; não há resposta |
| Avaliar integração GitHub e Notion | 24/08/2026 | João | A sincronização completa exige plano pago; integrou só os nomes das issues e trocou o banco de tarefas por lista markdown |
| Criar AGENTS.md do projeto | 08/09/2026 | João | A motivação era ajudar quem usa IA a manter os padrões do projeto |

O comentário de Jhonata é a prova mais direta do identificador dele no Notion. O pedido de revisão de 21/09/2026 não teve resposta registrada, o que confirma que a revisão era informal.

## Comentários do GitHub

Em 14/12/2026, foram lidos os comentários de conversa, os comentários em linhas e as revisões dos pull requests. Todos são da conta `eu-joao`: 13 comentários de conversa, 15 comentários em linhas e seis revisões com estado `COMMENTED`, sem aprovação de outro integrante.

| PR ou issue | Data | Conteúdo útil para a divisão e para as decisões |
|---|---|---|
| PR #25 | 03/12/2026 | Revisão da demanda de RLS e comentário de reteste; registrou o limite do `BYPASSRLS` e o uso de claims JWT simuladas |
| PR #26 | 03/12 e 05/12/2026 | Ajuste de escopo separou o RLS no PR #25; comentários em linhas consideraram parte da documentação fora de escopo; fechado sem merge |
| PR #28 | 27/11/2026 | Comentários mantiveram o Maven Wrapper porque o workflow central executa `./mvnw -B verify` |
| PR #30 | 03/12/2026 | Pausou a modelagem MongoDB para preservar o minimundo; integrado em 05/12/2026 |
| PR #32 e PR #36 | 05/12/2026 | Registro posterior de credenciais do Storage publicadas no arquivo versionado e correção para variáveis de ambiente |
| PRs #19 e #29 | 03/12 a 05/12/2026 | Mermaid e Codespaces fechados sem merge por serem opcionais; os diagramas do BRModelo seguiram como referência |
| PR #39 | 03/12/2026 | Questionamento sobre os templates seguirem o padrão do repositório de DevOps |
| Issue #35 | 05/12/2026 | Plano de organização encerrado por ter ficado obsoleto após a triagem |

A concentração dos comentários em João confirma a limitação do rastreamento individual no GitHub. Ela não prova ausência de participação dos demais, que foi confirmada pela equipe e cruzada com o Notion.

## Participação por laboratório

| Laboratório | Integrantes |
|---|---|
| 1. Projeto, equipe e banco relacional | Samuel e João |
| 2. Row Level Security no Supabase | João |
| 3. Modelagem MongoDB | João |
| 4. Escalabilidade | Jhonata e Samuel |
| 5. Cache-aside com Redis | Jhonata e João |
| 6. Object Store com S3 | Jhonata |
| 7. ACID, CAP e disponibilidade | João |
| 8. LLM Wiki | João |

## Observações sobre a divisão

- Quase todos os commits estão na conta `eu-joao`, o que concentra a autoria e dificulta separar a contribuição individual.
- Samuel foi um dos idealizadores do conceito de modelagem reaproveitado nesta disciplina. O repositório não registra esse trabalho anterior, então ele aparece aqui como confirmado pela equipe.
- A tarefa de RLS no Notion tem um responsável sem nome acessível. O script e o pull request são de João, e a entrega foi validada no Supabase em 14/12/2026.
- `Copilot` e `Mistral Vibe` são ferramentas, não integrantes.
