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
