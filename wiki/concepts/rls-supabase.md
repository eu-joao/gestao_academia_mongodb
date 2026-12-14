---
type: Security
title: "Row Level Security no Supabase"
description: "Políticas de acesso por linha para a Data API do Supabase, com papéis de administrador, aluno e anônimo."
status: reviewed
sources:
  - id: rls-script
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/database/rls.sql"
    title: "Script de RLS"
  - id: requisitos
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/docs/REQUISITOS.md"
    title: "Requisitos do sistema"
---

## Objetivo

O script `database/rls.sql` ativa Row Level Security nas dez tabelas do schema `public` e define o que cada papel da Data API pode ler ou escrever. Ele protege a porta lateral do Supabase (PostgREST), que expõe as tabelas aos papéis `anon` e `authenticated`.

A API Spring não é afetada: ela conecta como `postgres`, que ignora RLS por padrão. Por isso o script não usa `FORCE ROW LEVEL SECURITY`, que quebraria a aplicação.

## Papéis

| Papel | Acesso |
|---|---|
| `anon` | Nenhum. Não há política para ele, e os privilégios foram revogados |
| `authenticated` com `app_metadata.role = admin` | Lê e escreve nas tabelas administrativas |
| `authenticated` sem o papel de admin | Lê apenas os próprios dados e o catálogo de treino; nunca escreve |
| `service_role` | Ignora RLS por padrão no Supabase |

O papel de administrador vem de `app_metadata`, que só o servidor altera. `user_metadata` não é usado porque o próprio usuário pode editá-lo.

## Regras refletidas

- Planos e programas de treino são catálogo fixo: pela Data API, nem o administrador altera.
- Aluno nunca é apagado, apenas inativado.
- Contratos e cobranças são histórico financeiro: não têm `DELETE`, e o cancelamento é uma atualização de status.
- Exercícios e a associação com dias de treino podem ser removidos pelo administrador.
- O aluno é identificado pelo e-mail do JWT igual a `aluno.email`, o que exige confirmação de e-mail ativa no Supabase Auth.

## Estrutura do script

1. Cria a função `public.is_admin()`, que lê `app_metadata.role` do JWT e não é executável por `anon`.
2. Ativa RLS nas dez tabelas.
3. Revoga privilégios amplos de `anon`, `authenticated` e `public`, e concede apenas o necessário.
4. Cria 32 políticas, separando administrador, aluno e leitura de catálogo.
5. Ajusta privilégios padrão para que tabelas e sequências novas não recebam acesso amplo.

O script é idempotente e pode ser executado novamente.

## Validação registrada

Em 14/12/2026, o projeto Supabase ativo foi consultado em transações com rollback:

- `anon` recebeu `permission denied`;
- o aluno viu 1 aluno, 1 contrato, 1 cobrança e 1 treino;
- o administrador viu 11 alunos, 9 contratos, 9 cobranças, 11 treinos e 6 unidades;
- a atualização do próprio aluno afetou 0 linhas, e a do administrador foi aceita;
- o Security Advisor não retornou alertas.

## Divergência registrada

A tarefa de RLS no Notion está como "Não iniciado", mas o script foi integrado pela PR #25 em 03/12/2026 e validado no serviço em 14/12/2026. O status do Notion está atrasado.

## Fontes

- [rls.sql](../../database/rls.sql)
- [REQUISITOS.md](../../docs/REQUISITOS.md)
