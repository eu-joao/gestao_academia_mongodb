# Instruções da LLM Wiki

Esta wiki segue a proposta de LLM Wiki de Andrej Karpathy e o Open Knowledge Format (OKF) v0.3.

## Fontes

- Use os documentos em `docs/`, o código-fonte e os scripts do projeto como fontes primárias.
- Não altere os arquivos-fonte durante a ingestão. A wiki é uma camada derivada; não substitui os documentos, o código ou os registros originais.
- Não invente requisitos, regras de negócio, decisões, implementações ou evidências.
- Diferencie claramente o que está especificado, implementado, testado e ainda pendente.
- Ao encontrar divergências entre documentos e código, registre a divergência e suas fontes. Não escolha silenciosamente uma versão.

## Estrutura

- `index.md`: catálogo da wiki; leia-o antes de consultar páginas.
- `log.md`: histórico cronológico, somente acrescentar entradas.
- `concepts/`: conceitos de domínio, arquitetura e implementação.
- Cada conceito deve ser um arquivo Markdown com frontmatter YAML compatível com OKF v0.3 e campo `type` obrigatório.
- Use links Markdown relativos entre conceitos e fontes verificáveis no repositório.

## Operações

### Ingestão

1. Leia a fonte original e identifique seu escopo e sua data/versão, quando disponíveis.
2. Extraia apenas informações relevantes e sustentadas pela fonte.
3. Crie ou atualize os conceitos afetados, preservando informações que não foram contraditas.
4. Registre contradições e incertezas explicitamente; não sobrescreva decisões sem evidência.
5. Atualize `index.md` e acrescente uma entrada em `log.md`.
6. Informe os arquivos alterados e as fontes utilizadas para revisão humana.

### Consulta

1. Leia `index.md` e depois os conceitos pertinentes.
2. Responda com links para as páginas e fontes que sustentam cada conclusão.
3. Indique quando a informação estiver ausente, desatualizada ou em conflito.
4. Só transforme uma análise em novo conceito quando ela tiver valor duradouro para o projeto.

### Verificação

Revise periodicamente:

- afirmações sem fonte;
- links quebrados e conceitos sem referências;
- contradições entre documentos, código e wiki;
- conceitos desatualizados ou que precisam de revisão;
- diferenças entre comportamento especificado e comportamento implementado.

Não marque conceitos como verificados sem uma conferência efetiva. Registre a verificação apenas após revisão humana ou validação reproduzível.
