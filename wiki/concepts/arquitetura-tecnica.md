---
type: Architecture
title: "Arquitetura técnica"
description: "Tecnologias e componentes identificados na implementação do projeto."
status: draft
sources:
  - id: datasource
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/main/java/br/edu/ifpb/academia/config/DataSourceConfig.java"
    title: "Configuração da conexão com o banco"
  - id: cache
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/main/java/br/edu/ifpb/academia/service/PlanoService.java"
    title: "Serviço de planos"
  - id: storage
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/main/java/br/edu/ifpb/academia/service/StorageService.java"
    title: "Serviço de armazenamento"
---

# Arquitetura técnica


## Componentes identificados

- **Aplicação:** API desenvolvida em Java 17 com Spring Boot.
- **Banco relacional:** PostgreSQL hospedado no Supabase.
- **Cache:** Redis, utilizado no caso de uso de consulta de planos.
- **Armazenamento de objetos:** Supabase Storage acessado pelo protocolo S3.

## Configuração

A conexão com PostgreSQL utiliza a variável `SUPABASE_DATABASE_URL`. A configuração de armazenamento S3 e as credenciais são fornecidas por variáveis de ambiente; valores secretos não devem ser registrados na wiki.

## Limites da evidência

Esta página descreve componentes encontrados no projeto. Não afirma que a aplicação esteja implantada em ambiente de produção nem que exista garantia de disponibilidade contínua.
