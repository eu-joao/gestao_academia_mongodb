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
- [x] Disponibilizar o script `database/rls.sql` no [PR #25](https://github.com/eu-joao/gestao_academia_mongodb/pull/25).
- [ ] Confirmar o aceite do convite e verificar que o professor está com a função Developer.

  **Situação:** o convite para o professor já foi enviado pelo Supabase. Falta confirmar o aceite e a função atribuída. O script foi aplicado e testado no projeto Supabase. O PR #25 continua aberto e ainda não foi integrado à `main`.

## 3. Criar o banco MongoDB e realizar a modelagem documental

- [x] Elaborar o script de modelagem com coleções, validações `$jsonSchema`, índices e dados de demonstração.
- [x] Documentar as decisões de modelagem em `docs/MODELO_DOCUMENTAL_MONGODB.md`.
- [ ] Executar o script em um cluster MongoDB Atlas e validar a criação das coleções e as regras de validação.

  **Situação:** implementação e documentação estão no [PR #30](https://github.com/eu-joao/gestao_academia_mongodb/pull/30), que permanece em espera. A execução real no Atlas ainda não foi confirmada.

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

## 7. Implementar bloqueio otimista e estratégia de disponibilidade/baixa latência

- [x] Utilizar cache Redis para reduzir a latência de consultas de planos.
- [ ] Implementar bloqueio otimista nas entidades JPA aplicáveis, usando `@Version`.
- [ ] Definir e validar a estratégia de disponibilidade e baixa latência solicitada na atividade.

  **Situação:** não foi encontrada implementação de `@Version` nas entidades JPA atuais.

## 8. Criar a LLM Wiki

- [ ] Criar a LLM Wiki com base na proposta de Karpathy e no padrão OKF.
- [ ] Documentar e validar a organização e o fluxo de atualização da wiki.

---

## Critério de atualização

Marcar uma tarefa como concluída somente quando houver evidência no código, na documentação ou no serviço externo correspondente. Quando a implementação existir, mas depender de validação externa, manter essa validação como item pendente.
