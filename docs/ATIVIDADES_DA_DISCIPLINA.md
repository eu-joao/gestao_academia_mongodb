# Checklist de Atividades da Disciplina

> Demandas do professor organizadas na ordem em que foram apresentadas. A checklist registra o que já tem evidência no projeto e o que ainda precisa ser entregue ou confirmado.
>
> - [x] Concluído ou implementado com evidência.
> - [ ] Pendente de implementação, validação ou confirmação.

## 1. Definir projeto, equipe e banco de dados relacional

- [x] Definir o Sistema de Gestão de Academia como projeto.
- [x] Confirmar a composição da equipe nos documentos: Jhonata Leonardo da Silva, João Augusto Silva de Araújo, Miguel Rodrigo da Silva Normando e Samuel Cláudio Duarte Lima.
- [x] Criar o banco PostgreSQL no Supabase.

## 2. Configurar o Supabase e entregar o script de RLS

- [x] Criar o projeto Supabase e as dez tabelas do banco relacional.
- [x] Habilitar RLS nas dez tabelas.
- [x] Criar políticas para os perfis de administrador e aluno.
- [x] Restringir os privilégios SQL de `anon`, `authenticated` e `PUBLIC`, inclusive `TRUNCATE` e privilégios padrão de objetos futuros.
- [x] Testar os cenários de acesso de administrador, aluno e `anon`, além dos privilégios de tabela.
- [x] Disponibilizar e integrar o script `database/rls.sql` pelo [PR #25](https://github.com/eu-joao/gestao_academia_mongodb/pull/25).
- [ ] Confirmar o aceite do convite e verificar que o professor está com a função Developer.

  **Situação:** o script foi aplicado e testado no projeto Supabase, e o PR #25 já foi integrado à `main`. O convite para o professor foi enviado; falta confirmar o aceite e a função atribuída.

## 3. Criar o banco MongoDB e realizar a modelagem documental

- [x] Elaborar o script de modelagem com coleções, validações `$jsonSchema`, índices e dados de demonstração.
- [x] Documentar as decisões de modelagem em `docs/MODELO_DOCUMENTAL_MONGODB.md`.
- [x] Executar o script em um contêiner `mongo:8` no GitHub Codespaces e validar a rejeição de documentos inválidos e duplicados.
- [x] Executar o script em um cluster MongoDB Atlas e validar a criação das coleções e as regras de validação.

  **Situação:** implementação e documentação estão no [PR #30](https://github.com/eu-joao/gestao_academia_mongodb/pull/30), mantido em espera conforme decisão da equipe. No teste em Codespaces, o script executou até o fim após a troca de `assert.eq` por `assert.strictEqual`; um aluno sem campos obrigatórios foi rejeitado pela validação e um aluno duplicado foi rejeitado por índice único. O script também foi executado com sucesso em um cluster MongoDB Atlas, onde as duas rejeições se repetiram.

## 4. Pesquisar escalabilidade de bancos de dados

- [x] Pesquisar o conteúdo solicitado sobre escalabilidade de bancos de dados.
- [x] Preparar e entregar a apresentação da pesquisa.

  **Apresentação:** [Escalabilidade de Banco de Dados — visualizar no Canva](https://www.canva.com/d/dwwJnNHuj0_t91t).

## 5. Implementar cache-aside em um endpoint

- [x] Implementar cache-aside em `GET /planos/{id}`, usando Redis e `@Cacheable`.
- [x] Invalidar a entrada de cache ao atualizar ou excluir um plano.

  **Evidência:** `PlanoService.java`.

## 6. Integrar um Object Store usando o protocolo S3

- [x] Implementar a configuração S3 para comunicação com o Supabase Storage.
- [x] Implementar o serviço de upload e o endpoint `POST /alunos/{id}/foto`.
- [x] Validar o envio de arquivo no bucket real pelo endpoint `POST /alunos/{id}/foto`.

  **Evidências:** `S3Config.java`, `StorageService.java` e `AlunoController.java`. O upload foi validado no bucket real: o endpoint retornou HTTP 200, os logs do Supabase registraram `uploadType: s3` e o webhook `ObjectCreated:Post` foi concluído. O campo `foto_url` também foi atualizado no PostgreSQL.

## 7. Implementar bloqueio otimista

- [x] Implementar bloqueio otimista em `Cobranca` usando `@Version`.
- [x] Tratar conflitos de versão com resposta HTTP 409.

  **Evidência:** implementação e testes integrados pelo [PR #41](https://github.com/eu-joao/gestao_academia_mongodb/pull/41), já integrado à `main`.

## 8. Criar a LLM Wiki

- [x] Criar a estrutura inicial da LLM Wiki com base na proposta de Karpathy e no padrão OKF.
- [x] Documentar a organização da wiki e as instruções de ingestão, consulta e verificação.
- [x] Validar o fluxo de atualização na prática, atualizando um conceito a partir de uma fonte do projeto e conferindo referências, índice e histórico.

  **Situação:** estrutura inicial integrada à `main` pelo [PR #42](https://github.com/eu-joao/gestao_academia_mongodb/pull/42). O fluxo de ingestão, atualização do índice e registro no histórico foi exercitado e integrado pelo [PR #43](https://github.com/eu-joao/gestao_academia_mongodb/pull/43). A consulta de verificação também foi executada; as páginas iniciais permanecem em estado `draft` para revisão.

---

## Critério de atualização

Marcar uma tarefa como concluída somente quando houver evidência no código, na documentação ou no serviço externo correspondente. Quando a implementação existir, mas depender de validação externa, manter essa validação como item pendente.
