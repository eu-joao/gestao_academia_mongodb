---
type: Data Model
title: "Modelagem documental em MongoDB"
description: "Tradução do domínio da academia para oito coleções com validação, índices e dados de demonstração."
status: reviewed
sources:
  - id: modelo-documental
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/docs/MODELO_DOCUMENTAL_MONGODB.md"
    title: "Modelo documental"
  - id: modelagem-script
    resource: "https://github.com/eu-joao/gestao_academia_mongodb/blob/main/database/mongodb/modelagem.js"
    title: "Script de modelagem"
---

## Escopo

A modelagem é uma proposta de persistência independente da API, que continua usando PostgreSQL. Ela cobre oito coleções: `unidades`, `alunos`, `planos`, `exercicios`, `programasTreino`, `contratos`, `cobrancas` e `treinosAtivos`.

## Decisões de modelagem

- **Embutir o que é lido junto e tem tamanho conhecido:** cada programa de treino contém seus dias e as prescrições de cada exercício. Séries, repetições e ordem pertencem à prescrição, não ao exercício global.
- **Referenciar o que é compartilhado:** programas apontam para exercícios; contratos apontam para alunos, unidades e planos. Isso evita duplicar o catálogo.
- **Separar históricos sem limite:** contratos, cobranças e treinos ativos são coleções próprias, não arrays dentro de aluno ou contrato.
- **Preservar o valor contratado:** `contratos.planoSnapshot` guarda tipo, valor, duração e desconto vigentes na contratação, para que uma mudança no catálogo não reescreva o histórico financeiro.
- **Tipos precisos:** datas são `Date` e valores monetários são `Decimal128`.

## Validação e índices

Os validadores `$jsonSchema` exigem os campos e tipos de cada coleção. Os índices únicos protegem CNPJ, CPF, e-mail, tipo de plano, nome de exercício e combinação de nível com frequência semanal. Há índices de consulta para contratos e cobranças, além de um índice parcial que permite apenas um treino ativo por aluno.

## Execução

O script cria o banco `gestao_academia`, as coleções, os validadores, os índices e documentos sintéticos. Ele pode ser executado novamente sem apagar dados: atualiza validadores e índices e cria exemplos apenas quando faltam.

A PR #30 registra execução em contêiner `mongo:8` no Codespaces e no MongoDB Atlas, com rejeição de documento inválido e de CPF ou e-mail duplicado. A execução não foi repetida na auditoria de 14/12/2026.

## Cuidado com credenciais

A URI do cluster deve vir de variável de ambiente. Nenhuma credencial deve ser gravada no repositório ou nesta wiki.

## Fontes

- [MODELO_DOCUMENTAL_MONGODB.md](../../docs/MODELO_DOCUMENTAL_MONGODB.md)
- [modelagem.js](../../database/mongodb/modelagem.js)
