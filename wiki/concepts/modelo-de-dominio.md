---
type: Domain Model
title: "Modelo de domínio"
description: "Entidades e regras centrais do Sistema de Gestão de Academia."
status: draft
sources:
  - id: minimundo
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/docs/MINIMUNDO_V4.md"
    title: "Minimundo V4"
  - id: requisitos
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/docs/REQUISITOS.md"
    title: "Documento de Requisitos"
---

# Modelo de domínio


## Entidades principais

- **Unidade:** unidade física pertencente à rede.
- **Aluno:** pessoa cadastrada, com dados pessoais, físicos e perfil de treino.
- **Plano:** modalidade predefinida com valor e duração.
- **Contrato:** vínculo entre aluno, plano e unidade de origem.
- **Cobrança:** obrigação financeira gerada a partir do contrato.
- **Programa de treino:** combinação de nível de experiência e frequência semanal.
- **Dia de treino:** sessão ordenada pertencente a um programa.
- **Exercício:** exercício reutilizável em diferentes programas.
- **DiaTreinoExercicio:** associação contextual que registra séries, repetições e ordem.
- **Treino ativo:** vínculo vigente entre aluno e programa de treino.

## Regras documentadas

- Um aluno pode ter apenas um contrato ativo por vez.
- O cancelamento do contrato inativa o aluno.
- As cobranças são geradas na criação do contrato.
- O programa de treino é selecionado pelo nível de experiência e pela frequência semanal.
- Um aluno pode ter apenas um treino ativo.
- Séries, repetições e ordem pertencem à associação entre exercício e dia de treino, não ao exercício global.

## Relações

O contrato relaciona aluno, plano e unidade. As cobranças pertencem ao contrato. O programa contém dias de treino, e cada dia associa exercícios por meio de `DiaTreinoExercicio`. O treino ativo relaciona aluno e programa.

## Fonte

- [Minimundo V4](../../docs/MINIMUNDO_V4.md)
