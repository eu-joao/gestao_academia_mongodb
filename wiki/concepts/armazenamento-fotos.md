---
type: Integration
title: "Armazenamento de fotos de alunos"
description: "Envio de imagens ao Supabase Storage por meio da API compatível com S3."
status: reviewed
sources:
  - id: s3-config
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/main/java/br/edu/ifpb/academia/config/S3Config.java"
    title: "Configuração S3"
  - id: storage-service
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/main/java/br/edu/ifpb/academia/service/StorageService.java"
    title: "Serviço de armazenamento"
  - id: aluno-controller
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/src/main/java/br/edu/ifpb/academia/controller/AlunoController.java"
    title: "Controlador de alunos"
  - id: checklist
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/docs/ATIVIDADES_DA_DISCIPLINA.md"
    title: "Checklist de atividades da disciplina"
---

## Fluxo

O endpoint `POST /alunos/{id}/foto` recebe a imagem e delega o armazenamento ao serviço S3. O objeto é enviado ao bucket configurado no Supabase Storage, e a chave do objeto é registrada no campo `foto_url` do aluno.

## Validação registrada

A checklist registra que o fluxo foi testado no bucket real do projeto. O endpoint respondeu HTTP 200, os logs do Supabase registraram uma operação S3 concluída e o campo `foto_url` foi atualizado no PostgreSQL.

## Segurança

As credenciais S3 devem permanecer em variáveis de ambiente e nunca devem ser incluídas nesta wiki. O bucket utilizado no teste é privado. O campo `foto_url` guarda a chave do objeto, não uma URL pública; o nome do campo não corresponde ao conteúdo.

## Fontes

- [S3Config.java](../../src/main/java/br/edu/ifpb/academia/config/S3Config.java)
- [StorageService.java](../../src/main/java/br/edu/ifpb/academia/service/StorageService.java)
- [AlunoController.java](../../src/main/java/br/edu/ifpb/academia/controller/AlunoController.java)
- [Checklist de atividades](../../docs/ATIVIDADES_DA_DISCIPLINA.md)
