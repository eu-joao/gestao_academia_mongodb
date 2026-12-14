---
okf_version: "0.3"
title: "LLM Wiki — Sistema de Gestão de Academia"
description: "Conhecimento estruturado do projeto, derivado de documentos e código-fonte."
---

## Visão geral

Wiki mantida por agentes e revisável pela equipe. As fontes originais permanecem nos documentos e no código do repositório; esta pasta reúne sínteses relacionadas e rastreáveis. As nove páginas de conceitos foram revisadas contra o código, os documentos e os scripts em 14/12/2026 e estão com o status `reviewed`.

## Conceitos

- [Visão geral do sistema](concepts/visao-geral.md) — objetivo, escopo e principais capacidades.
- [Modelo de domínio](concepts/modelo-de-dominio.md) — entidades e relações centrais descritas no minimundo.
- [Arquitetura técnica](concepts/arquitetura-tecnica.md) — tecnologias e responsabilidades identificadas na implementação.
- [Cache-aside de planos](concepts/cache-aside-planos.md) — uso do Redis no endpoint de consulta de planos.
- [Armazenamento de fotos](concepts/armazenamento-fotos.md) — integração S3 com Supabase Storage.
- [Bloqueio otimista de cobranças](concepts/bloqueio-otimista-cobrancas.md) — controle de concorrência e tratamento de conflitos na API.
- [Row Level Security no Supabase](concepts/rls-supabase.md) — políticas de acesso por linha na Data API.
- [Modelagem documental em MongoDB](concepts/modelagem-mongodb.md) — coleções, validação e índices da proposta documental.
- [Escalabilidade de banco de dados](concepts/escalabilidade.md) — escala vertical, horizontal, replicação e sharding.

## Operação da wiki

- [Instruções para agentes](AGENTS.md) — regras de ingestão, consulta e verificação.
- [Histórico](log.md) — registro cronológico das alterações da wiki.
