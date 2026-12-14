# Papéis e fontes

Data: 14/12/2026

Este documento reúne o que os registros mostram sobre a participação de cada integrante e o que a equipe confirmou depois da primeira versão.

## Fontes consultadas

- Histórico do Git no repositório local.
- Pull requests do GitHub, incluindo abertos e fechados.
- Tarefas do Notion em "Banco de Dados II / Arquivo / Controle de tarefas".
- Documentos de composição da equipe em `docs/MINIMUNDO_V4.md` e `docs/REQUISITOS.md`.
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

A revisão era feita por quem publicava o pull request ou por um colega quando solicitado. Não há revisão formal registrada.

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
- **Jhonata** fica com o identificador restante da pesquisa de escalabilidade e com o envio do minimundo, tarefa que a equipe confirmou ser dele.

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
