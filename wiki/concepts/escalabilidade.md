---
type: Study
title: "Escalabilidade de banco de dados"
description: "Pesquisa sobre escala vertical e horizontal, replicação e sharding, entregue como apresentação."
status: reviewed
sources:
  - id: notion-escalonamento
    resource: "https://app.notion.com/p/3e4e9022302280968c15eb422ebd91da"
    title: "Escalonamento de banco de dados"
  - id: apresentacao
    resource: "https://www.canva.com/d/dwwJnNHuj0_t91t"
    title: "Apresentação da pesquisa"
---

## Demanda

A atividade pedia uma pesquisa sobre escalabilidade de banco de dados, entregue ao final do período como apresentação. A pesquisa foi feita por Jhonata e Samuel, conforme a tarefa do Notion e a confirmação da equipe.

## Conteúdo

- **Escalabilidade** é a capacidade de aumentar os recursos do banco para acompanhar o crescimento de dados, usuários e operações.
- **Escala vertical (scale up)** aumenta CPU, memória e disco de um único servidor. É simples, mas tem teto físico e custo crescente perto do limite.
- **Escala horizontal (scale out)** adiciona servidores para dividir a carga. É mais flexível, mas aumenta a complexidade de coordenação, consistência e roteamento.
- **Replicação** mantém cópias completas dos dados. O primário recebe as escritas e as réplicas atendem leituras.
- **Sharding** divide os dados entre servidores por uma chave de particionamento. Cada shard guarda uma parte diferente, o que permite dividir leitura e escrita.

## Comparação

| Critério | Vertical | Horizontal |
|---|---|---|
| Como cresce | Recursos da máquina | Novas máquinas |
| Complexidade | Menor | Maior |
| Limite | Hardware | Cresce por nós |
| Técnicas | Upgrade de CPU, RAM e disco | Réplicas e shards |
| Indicado para | Sistemas pequenos e médios | Sistemas grandes |

## Relação com o projeto

O projeto usa um único PostgreSQL no Supabase, sem réplica de leitura ou sharding. A estratégia de disponibilidade e baixa latência está em [Disponibilidade e latência](../../docs/DISPONIBILIDADE_E_LATENCIA.md), que registra a ausência de redundância como risco.

## Limitação da fonte

O conteúdo acima vem da página do Notion. A apresentação no Canva não está versionada no repositório e não é acessível a ferramentas automatizadas, então a wiki não confere a versão final entregue.

## Fontes

- [Escalonamento de banco de dados no Notion](https://app.notion.com/p/3e4e9022302280968c15eb422ebd91da)
- [Apresentação no Canva](https://www.canva.com/d/dwwJnNHuj0_t91t)
