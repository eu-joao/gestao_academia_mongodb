# Checklist de Atividades da Disciplina

> Demandas do professor organizadas em ordem cronológica, da mais antiga para a mais recente. A checklist registra o que já tem evidência no projeto e o que ainda precisa ser entregue ou confirmado.
>
> - [x] Concluído ou implementado com evidência.
> - [ ] Pendente de implementação, validação ou confirmação.
>
> A transcrição original das demandas, na ordem em que foi recebida, está em [Demandas do professor](DEMANDAS_DO_PROFESSOR.md).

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
- [x] Enviar o convite para o professor como developer no projeto Supabase.

  **Situação:** o script foi aplicado no projeto Supabase, e o PR #25 já foi integrado à `main`. Em 14/12/2026, os acessos foram testados no projeto ativo: `anon` sem permissão de leitura, aluno vendo apenas o próprio registro e o catálogo, administrador vendo todos os registros, aluno sem permissão de atualização e administrador com permissão. Os privilégios de tabela conferem com o script e o Security Advisor não retornou alertas. O convite para o professor como developer foi enviado; o aceite depende dele e não é uma pendência sob responsabilidade da equipe.

## 3. Criar o banco MongoDB e realizar a modelagem documental

- [x] Elaborar o script de modelagem com coleções, validações `$jsonSchema`, índices e dados de demonstração.
- [x] Documentar as decisões de modelagem em `docs/MODELO_DOCUMENTAL_MONGODB.md`.
- [x] Executar o script em um contêiner `mongo:8`, via Docker no terminal do GitHub Codespaces, e validar a rejeição de documentos inválidos e duplicados.
- [x] Executar o script em um cluster MongoDB Atlas e validar a criação das coleções e as regras de validação.

  **Situação:** implementação e documentação integradas à `main` pelo [PR #30](https://github.com/eu-joao/gestao_academia_mongodb/pull/30). O script foi executado com sucesso no Codespaces e no MongoDB Atlas. Nos dois ambientes, um aluno sem campos obrigatórios foi rejeitado pela validação e uma tentativa de duplicar CPF/e-mail foi rejeitada por índice único.

## 4. Pesquisar escalabilidade de bancos de dados

- [x] Pesquisar o conteúdo solicitado sobre escalabilidade de bancos de dados.
- [x] Preparar e entregar a apresentação da pesquisa.

  **Apresentação:** [Escalabilidade de Banco de Dados — visualizar no Canva](https://www.canva.com/d/dwwJnNHuj0_t91t).

## 5. Implementar cache-aside em um endpoint

- [x] Implementar cache-aside em `GET /planos/{id}`, usando Redis e `@Cacheable`.
- [x] Invalidar a entrada de cache ao atualizar ou excluir um plano.
- [x] Cobrir a leitura e a invalidação do cache com teste automatizado.

  **Evidência:** `PlanoService.java`. O `PlanoCacheTest` confere que a segunda busca usa o cache e que atualizar o plano invalida a entrada.

## 6. Integrar um Object Store usando o protocolo S3

- [x] Implementar a configuração S3 para comunicação com o Supabase Storage.
- [x] Implementar o serviço de upload e o endpoint `POST /alunos/{id}/foto`.
- [x] Validar o envio de arquivo no bucket real pelo endpoint `POST /alunos/{id}/foto`.

  **Evidências:** `S3Config.java`, `StorageService.java` e `AlunoController.java`. O `StorageServiceTest` cobre o envio, o arquivo vazio, o nome sem extensão e a falha do S3. O upload foi validado no bucket real: o endpoint retornou HTTP 200, os logs do Supabase registraram `uploadType: s3` e o webhook `ObjectCreated:Post` foi concluído. O campo `foto_url` também foi atualizado no PostgreSQL. Em 14/12/2026, a validação foi repetida pelo cliente S3 do projeto com as chaves atualizadas: listagem, envio, leitura e exclusão de um objeto temporário funcionaram. O bucket privado `meus-arquivos` tem dois objetos em `fotos-alunos`, e um deles corresponde ao `foto_url` de um aluno.

## 7. Implementar bloqueio otimista e estratégia de disponibilidade/baixa latência

- [x] Implementar bloqueio otimista em `Cobranca` usando `@Version`.
- [x] Tratar conflitos de versão com resposta HTTP 409.
- [x] Comprovar o bloqueio otimista com um teste de atualizações concorrentes.
- [x] Definir a estratégia de disponibilidade e baixa latência para `GET /planos/{id}`.
- [x] Tratar a falha do Redis sem derrubar a leitura do plano.
- [x] Medir a latência com Redis e banco reais.

  **Evidência:** implementação integrada à `main` pelo [PR #41](https://github.com/eu-joao/gestao_academia_mongodb/pull/41). O teste `CobrancaOptimisticLockingTest` verifica a anotação `@Version`. Em 14/12/2026, o `CobrancaConcorrenciaTest` simulou duas transações que leem a mesma versão da cobrança: a primeira confirma o pagamento e a segunda, com versão obsoleta, é rejeitada sem sobrescrever a primeira. O `CobrancaConflitoHttpTest` confirma a resposta HTTP 409 para o conflito. Esses testes estão no PR #52, separado do PR de documentação. A estratégia de disponibilidade e baixa latência do `GET /planos/{id}` está em [Disponibilidade e baixa latência](DISPONIBILIDADE_E_LATENCIA.md). A falha do Redis é tratada em `CacheConfig` e coberta pelo `PlanoCacheDegradacaoTest`. A medição com Redis 7.2.5 e PostgreSQL 17.12 reais, em execução local, encontrou medianas de 5,748 ms com cache quente e 11,923 ms sem entrada. Com o Redis parado, os pedidos seguiram para o banco com mediana de 4.018,378 ms. A medição também expôs uma falha de serialização do cache, corrigida com JSON e coberta pelo `CacheConfigTest`.

## 8. Criar a LLM Wiki

- [x] Criar a estrutura inicial da LLM Wiki com base na proposta de Karpathy e no padrão OKF.
- [x] Documentar a organização da wiki e as instruções de ingestão, consulta e verificação.
- [x] Validar o fluxo de atualização na prática, atualizando um conceito a partir de uma fonte do projeto e conferindo referências, índice e histórico.
- [x] Confirmar a cobertura da wiki para todos os laboratórios.
- [x] Revisar as páginas em `draft`.

  **Situação:** estrutura inicial integrada à `main` pelo [PR #42](https://github.com/eu-joao/gestao_academia_mongodb/pull/42). O fluxo de ingestão, atualização do índice e registro no histórico foi exercitado e integrado pelo [PR #43](https://github.com/eu-joao/gestao_academia_mongodb/pull/43). A consulta de verificação também foi executada. Em 14/12/2026, foram criadas as páginas de RLS, modelagem MongoDB e escalabilidade, e o índice e o histórico foram atualizados. Ainda em 14/12/2026, as nove páginas de conceitos foram revisadas contra o código, os documentos e os scripts, e passaram de `draft` para `reviewed`. A apresentação da pesquisa de escalabilidade não está versionada no repositório; essa limitação segue registrada na página correspondente.

## 9. Entregar o relatório dos laboratórios

- [x] Reunir as fontes do GitHub e do acervo do Notion.
- [x] Definir a estrutura e a formatação do relatório.
- [x] Redigir a primeira versão de cada laboratório com links, evidências e análise das decisões.
- [x] Confirmar o papel de cada integrante em cada laboratório.
- [x] Revisar links e afirmações e publicar a entrega.

  **Situação:** a entrega do relatório é uma demanda própria, descrita na instrução do Classroom em [Demandas do professor](DEMANDAS_DO_PROFESSOR.md). A primeira versão está em [Relatório](relatorio/RELATORIO.md), com o quadro-síntese e os oito laboratórios. Os papéis foram confirmados pela equipe e estão em [Papéis e fontes](relatorio/papeis-e-fontes.md). Em 14/12/2026, os links relativos em 24 arquivos de `docs/`, `wiki/` e do `README.md` foram conferidos (44 links, nenhum quebrado) e as afirmações sobre contagens e testes foram conferidas com o código. A entrega é publicada com a integração deste PR.

---

## Critério de atualização

Marcar uma tarefa como concluída somente quando houver evidência no código, na documentação ou no serviço externo correspondente. Quando a implementação existir, mas depender de validação externa, manter essa validação como item pendente.
