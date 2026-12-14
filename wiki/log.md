# Histórico da LLM Wiki

## [2026-12-03] ingest | Documentação e implementação inicial

- Criada a estrutura inicial da wiki com base nos documentos de requisitos, minimundo e código-fonte.
- Registrados conceitos do sistema, domínio, arquitetura, cache-aside e armazenamento S3.
- As páginas permanecem em estado `draft` até revisão da equipe.

## [2026-12-03] lint | Ajustes de formatação

- Corrigida a hierarquia de títulos e o espaçamento das páginas para atender ao markdownlint.

## [2026-12-03] ingest | Bloqueio otimista de cobranças

- Criado o conceito de bloqueio otimista com base na entidade `Cobranca`, no tratamento global de exceções e no teste automatizado correspondente.
- Atualizado o índice para incluir o novo conceito.
- Registrado que os testes existentes não simulam concorrência real no banco de dados.

## [2026-12-14] verificação | Links, fontes e cobertura

- Conferidos os nove arquivos da wiki; nenhum link relativo quebrado.
- Conferidas as fontes citadas contra os arquivos do repositório. As páginas permanecem em `draft` até revisão humana.
- Consulta de verificação sobre cache-aside e bloqueio otimista respondida com links para as páginas e fontes; a página de bloqueio otimista registra que os testes não simulam concorrência.
- Cobertura pendente: RLS, modelagem MongoDB e escalabilidade não têm página própria.

## [2026-12-14] ingest | Cobertura de RLS, MongoDB e escalabilidade

- Criado o conceito de Row Level Security com base em `database/rls.sql` e na validação de 14/12/2026 no Supabase.
- Criado o conceito de modelagem documental com base em `docs/MODELO_DOCUMENTAL_MONGODB.md` e no script `database/mongodb/modelagem.js`.
- Criado o conceito de escalabilidade com base na pesquisa registrada no Notion; a apresentação do Canva não pôde ser conferida.
- Atualizado o índice. As três páginas permanecem em `draft` até revisão humana.
- A cobertura pendente registrada na verificação anterior foi resolvida.

## [2026-12-14] verificação | Revisão das páginas em draft

- Revisadas as nove páginas de conceitos contra código, documentos e scripts do repositório.
- Corrigida a página de cache-aside, que não registrava a falha do Redis tratada em `CacheConfig`.
- Corrigida a página de bloqueio otimista, que descrevia o teste antigo por reflexão e afirmava que nenhum teste simulava concorrência. Os testes atuais de concorrência e de HTTP foram incorporados, com o limite do uso de H2 registrado.
- Ajustada a página de fotos: `foto_url` guarda a chave do objeto, não uma URL pública.
- As nove páginas passam de `draft` para `reviewed`. A página de escalabilidade mantém a limitação registrada: a apresentação do Canva não está versionada no repositório.

## [2026-12-14] correção | Serialização do cache de planos

- A medição com Redis real mostrou que a serialização JDK padrão não gravava `PlanoResponse` no cache.
- O `CacheConfig` passou a serializar o cache `planos` em JSON, com teste correspondente.
- A página de cache-aside foi atualizada com a serialização e com os limites da medição local.
