---
type: System
title: "Sistema de Gestão de Academia"
description: "Sistema centralizado para gestão de unidades, alunos, planos, contratos, cobranças, treinos e controle de acesso."
status: draft
sources:
  - id: requisitos
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/docs/REQUISITOS.md"
    title: "Documento de Requisitos"
  - id: minimundo
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/docs/MINIMUNDO_V4.md"
    title: "Minimundo V4"
---

# Sistema de Gestão de Academia


## Objetivo

O projeto propõe um sistema centralizado para uma rede de academias. O escopo documentado abrange gestão financeira, controle de acesso físico e geração de fichas de treino personalizadas.

## Capacidades previstas

- Gerenciar unidades e alunos.
- Manter planos e contratos.
- Gerar e acompanhar cobranças.
- Selecionar programas de treino conforme nível de experiência e frequência semanal.
- Controlar acesso às catracas conforme contrato e situação das cobranças.
- Enviar notificações de vencimento e atraso.

## Limites conhecidos

O minimundo exclui agendamentos, gestão de funcionários e modalidades online. Os requisitos documentam integrações com WhatsApp e catracas; a existência desses requisitos não comprova, por si só, que as integrações estejam implementadas.

## Fontes

- [Documento de Requisitos](../../docs/REQUISITOS.md)
- [Minimundo V4](../../docs/MINIMUNDO_V4.md)
