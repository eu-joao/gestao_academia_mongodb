# Contribuindo

## Organização do projeto

- Código Java fica em `src/main/java/br/edu/ifpb/academia`.
- Testes ficam em `src/test/java`, seguindo a mesma estrutura de pacotes.
- Documentação e materiais acadêmicos ficam em `docs/`.
- Scripts e artefatos de banco ficam em seus diretórios específicos, como `database/`.
- Instruções para agentes ficam em `AGENTS.md` e skills em `.agents/skills/`.

## Escopo das alterações

- Cada issue e PR deve tratar de um objetivo delimitado.
- Altere somente os arquivos necessários para atender ao escopo aprovado.
- Não inclua refatorações, melhorias adjacentes ou mudanças de documentação não solicitadas.
- Se identificar uma necessidade fora do escopo, registre-a separadamente e aguarde autorização antes de implementá-la.
- Preserve o minimundo e os requisitos existentes; mudanças de domínio exigem solicitação ou decisão explícita da equipe.
- Não inclua credenciais, tokens, senhas, dados pessoais reais ou arquivos locais com segredos no repositório.

## Branches

Adote Trunk-Based Development:

- `main` é a única branch permanente.
- Crie branches curtas e descritivas a partir de `main`.
- Use prefixos como `feat/`, `fix/`, `docs/`, `test/` e `chore/`.
- Abra PRs diretamente para `main`.
- Não crie branches de integração ou desenvolvimento de longa duração.

## Commits

- Escreva mensagens curtas, em português e no imperativo.
- Descreva a alteração principal, sem misturar objetivos independentes.
- Mantenha cada commit focado.

Exemplos:

- `docs: atualiza checklist da disciplina`
- `fix: corrige validação de contrato`
- `test: adiciona testes para PlanoService`

## Pull requests

- Abra um PR por objetivo, direcionado a `main`.
- Explique o que mudou e por quê, mantendo a descrição proporcional ao escopo.
- Informe a issue relacionada quando existir.
- Liste as validações realizadas e identifique claramente o que não foi possível validar.
- Não declare testes ou verificações como aprovados sem evidência.
- Não faça merge, feche PRs ou exclua branches sem autorização explícita.

## Validação

Use o Maven Wrapper:

```bash
./mvnw test
```

Para alterações que afetem compilação e empacotamento, use:

```bash
./mvnw clean package
```

Consulte `AGENTS.md` e as skills de validação antes de escolher verificações adicionais. Não execute testes que dependam de serviços externos sem confirmar a disponibilidade e o impacto.

## Triagem de issues

Use a matriz de Eisenhower para avaliar a importância e a urgência de cada issue. Atribua um único label de prioridade:

- `P1` (`#DC4C3E`) — Q1: importante e urgente; fazer agora.
- `P2` (`#C77100`) — Q2: importante, mas não urgente; planejar.
- `P3` (`#4180FF`) — Q3: urgente, mas não importante; delegar.
- `P4` (`#999999`) — Q4: nem importante nem urgente; reconsiderar ou eliminar.

Combine o label de prioridade com os labels de tipo pertinentes, como `bug`, `enhancement` ou `documentation`. A prioridade organiza a fila de trabalho, mas não autoriza implementação automática nem amplia o escopo da issue.

## Skills para automação do fluxo

As skills em `.agents/skills/` descrevem os procedimentos para criação de issues, contribuição, commits e PRs, revisão e acompanhamento da CI. Consulte a skill correspondente antes de executar essas atividades.
